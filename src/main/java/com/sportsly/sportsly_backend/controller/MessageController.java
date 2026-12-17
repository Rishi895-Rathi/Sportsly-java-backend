package com.sportsly.sportsly_backend.controller;

import com.sportsly.sportsly_backend.dto.ConversationSummaryDTO;
import com.sportsly.sportsly_backend.dto.SendMessageDTO;
import com.sportsly.sportsly_backend.entity.Conversation;
import com.sportsly.sportsly_backend.entity.ConversationParticipant;
import com.sportsly.sportsly_backend.entity.Message;
import com.sportsly.sportsly_backend.entity.User;
import com.sportsly.sportsly_backend.repository.ConversationParticipantRepository;
import com.sportsly.sportsly_backend.repository.ConversationRepository;
import com.sportsly.sportsly_backend.repository.MessageRepository;
import com.sportsly.sportsly_backend.repository.UserRepository;
import com.sportsly.sportsly_backend.security.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/messages")
@CrossOrigin(origins = "*")
public class MessageController {

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ConversationRepository conversationRepository;

    @Autowired
    private ConversationParticipantRepository participantRepository;

    // Resolves a user's avatar URL with a generated fallback avatar when missing
    private String resolveAvatar(User user) {
        if (user != null && user.getAvatarUrl() != null && !user.getAvatarUrl().isBlank()) {
            return user.getAvatarUrl();
        }
        String name = user != null && user.getFullName() != null ? user.getFullName() : "U";
        return "https://ui-avatars.com/api/?name=" + URLEncoder.encode(name, StandardCharsets.UTF_8) + "&background=random";
    }

    // Builds conversation summary DTOs for all conversations a user participates in
    private List<ConversationSummaryDTO> buildConversationSummaries(User user) {
        List<ConversationParticipant> memberships = participantRepository.findByUser(user);
        return memberships.stream().map(membership -> {
            Conversation conv = membership.getConversation();
            List<ConversationParticipant> participants = participantRepository.findByConversation(conv);
            User other = participants.stream()
                    .map(ConversationParticipant::getUser)
                    .filter(u -> !u.getId().equals(user.getId()))
                    .findFirst()
                    .orElse(null);

            Optional<Message> lastMsgOpt = messageRepository.findFirstByConversationOrderByTimestampDesc(conv);
            String displayName = conv.isGroup() ? conv.getName() : (other != null && other.getFullName() != null ? other.getFullName() : "Unknown User");
            String avatar = conv.isGroup() ? conv.getAvatar() : resolveAvatar(other);

            return ConversationSummaryDTO.builder()
                    .id(conv.getId())
                    .name(displayName)
                    .avatar(avatar)
                    .lastMessage(lastMsgOpt.map(Message::getContent).orElse(""))
                    .time(lastMsgOpt.map(Message::getTimestamp).orElse(null))
                    .unread(membership.getUnreadCount())
                    .isGroup(conv.isGroup())
                    .build();
        }).collect(Collectors.toList());
    }

    // Retrieves all conversation summaries for the currently authenticated user
    @GetMapping("/conversations")
    public ResponseEntity<List<ConversationSummaryDTO>> getMyConversations() {
        User user = userRepository.findById(SecurityUtils.requireCurrentUserId()).orElseThrow();
        return ResponseEntity.ok(buildConversationSummaries(user));
    }

    // Retrieves conversation summaries for a user after verifying ownership by the authenticated caller
    @GetMapping("/conversations/{userId}")
    public ResponseEntity<List<ConversationSummaryDTO>> getConversations(@PathVariable Long userId) {
        SecurityUtils.assertOwner(userId);
        User user = userRepository.findById(userId).orElseThrow();
        return ResponseEntity.ok(buildConversationSummaries(user));
    }

    // Retrieves messages in a conversation after verifying the authenticated user is a participant
    @GetMapping("/conversations/{conversationId}/messages")
    public ResponseEntity<List<Message>> getMessages(@PathVariable Long conversationId) {
        User currentUser = userRepository.findById(SecurityUtils.requireCurrentUserId()).orElseThrow();
        Conversation conversation = conversationRepository.findById(conversationId).orElseThrow();
        if (participantRepository.findByConversationAndUser(conversation, currentUser).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not a participant in this conversation");
        }
        return ResponseEntity.ok(messageRepository.findByConversationOrderByTimestampAsc(conversation));
    }

    // Finds or creates a direct conversation between the authenticated user and the target user
    @PostMapping("/conversations/direct")
    public ResponseEntity<Conversation> getOrCreateConversation(@RequestParam Long otherUserId) {
        Long currentUserId = SecurityUtils.requireCurrentUserId();
        if (currentUserId.equals(otherUserId)) {
            return ResponseEntity.badRequest().build();
        }
        User user1 = userRepository.findById(currentUserId).orElseThrow();
        User user2 = userRepository.findById(otherUserId).orElseThrow();

        List<ConversationParticipant> user1Convs = participantRepository.findByUser(user1);
        for (ConversationParticipant cp : user1Convs) {
            Conversation conv = cp.getConversation();
            if (!conv.isGroup() && participantRepository.findByConversationAndUser(conv, user2).isPresent()) {
                return ResponseEntity.ok(conv);
            }
        }

        Conversation newConv = conversationRepository.save(Conversation.builder().isGroup(false).build());
        participantRepository.save(ConversationParticipant.builder().conversation(newConv).user(user1).build());
        participantRepository.save(ConversationParticipant.builder().conversation(newConv).user(user2).build());
        return ResponseEntity.ok(newConv);
    }

    // Retrieves the direct chat history between the authenticated user and another user
    @GetMapping("/conversation")
    public ResponseEntity<List<Message>> getConversation(@RequestParam Long otherUserId) {
        User currentUser = userRepository.findById(SecurityUtils.requireCurrentUserId()).orElseThrow();
        User otherUser = userRepository.findById(otherUserId).orElseThrow();

        List<Message> messages = messageRepository.findBySenderAndReceiverOrReceiverAndSenderOrderByTimestampAsc(
                currentUser, otherUser, currentUser, otherUser);
        return ResponseEntity.ok(messages);
    }

    // Sends a message as the authenticated user after verifying conversation membership when applicable
    @PostMapping
    public ResponseEntity<Message> sendMessage(@RequestBody SendMessageDTO request) {
        User sender = userRepository.findById(SecurityUtils.requireCurrentUserId()).orElseThrow();
        User receiver = request.getReceiverId() != null ? userRepository.findById(request.getReceiverId()).orElse(null) : null;
        Conversation conversation = null;
        if (request.getConversationId() != null) {
            conversation = conversationRepository.findById(request.getConversationId()).orElseThrow();
            if (participantRepository.findByConversationAndUser(conversation, sender).isEmpty()) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not a participant in this conversation");
            }
        }

        Message message = Message.builder()
                .conversation(conversation)
                .sender(sender)
                .receiver(receiver)
                .content(request.getContent())
                .build();

        return ResponseEntity.ok(messageRepository.save(message));
    }
}
