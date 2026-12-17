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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

    // Retrieves all conversation summaries for a given user
    @GetMapping("/conversations/{userId}")
    public ResponseEntity<List<ConversationSummaryDTO>> getConversations(@PathVariable Long userId) {
        User user = userRepository.findById(userId).orElseThrow();
        List<ConversationParticipant> memberships = participantRepository.findByUser(user);

        List<ConversationSummaryDTO> summaries = memberships.stream().map(membership -> {
            Conversation conv = membership.getConversation();
            List<ConversationParticipant> participants = participantRepository.findByConversation(conv);
            User other = participants.stream()
                    .map(ConversationParticipant::getUser)
                    .filter(u -> !u.getId().equals(userId))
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

        return ResponseEntity.ok(summaries);
    }

    // Retrieves all messages belonging to a specific conversation ordered chronologically
    @GetMapping("/conversations/{conversationId}/messages")
    public ResponseEntity<List<Message>> getMessages(@PathVariable Long conversationId) {
        Conversation conversation = conversationRepository.findById(conversationId).orElseThrow();
        return ResponseEntity.ok(messageRepository.findByConversationOrderByTimestampAsc(conversation));
    }

    // Finds an existing direct conversation between two users or creates a new one
    @PostMapping("/conversations/direct")
    public ResponseEntity<Conversation> getOrCreateConversation(@RequestParam Long userId1, @RequestParam Long userId2) {
        User user1 = userRepository.findById(userId1).orElseThrow();
        User user2 = userRepository.findById(userId2).orElseThrow();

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

    // Retrieves the direct chat history between two specific users
    @GetMapping("/conversation")
    public ResponseEntity<List<Message>> getConversation(@RequestParam Long user1Id, @RequestParam Long user2Id) {
        User user1 = userRepository.findById(user1Id).orElseThrow();
        User user2 = userRepository.findById(user2Id).orElseThrow();

        List<Message> messages = messageRepository.findBySenderAndReceiverOrReceiverAndSenderOrderByTimestampAsc(user1, user2, user1, user2);
        return ResponseEntity.ok(messages);
    }

    // Sends a message within a conversation or directly between sender and receiver
    @PostMapping
    public ResponseEntity<Message> sendMessage(@RequestBody SendMessageDTO request) {
        User sender = userRepository.findById(request.getSenderId()).orElseThrow();
        User receiver = request.getReceiverId() != null ? userRepository.findById(request.getReceiverId()).orElse(null) : null;
        Conversation conversation = request.getConversationId() != null
                ? conversationRepository.findById(request.getConversationId()).orElse(null)
                : null;

        Message message = Message.builder()
                .conversation(conversation)
                .sender(sender)
                .receiver(receiver)
                .content(request.getContent())
                .build();

        return ResponseEntity.ok(messageRepository.save(message));
    }
}
