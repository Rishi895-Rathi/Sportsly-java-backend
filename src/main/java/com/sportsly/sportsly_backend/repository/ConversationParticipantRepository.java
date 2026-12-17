package com.sportsly.sportsly_backend.repository;

import com.sportsly.sportsly_backend.entity.Conversation;
import com.sportsly.sportsly_backend.entity.ConversationParticipant;
import com.sportsly.sportsly_backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConversationParticipantRepository extends JpaRepository<ConversationParticipant, Long> {
    List<ConversationParticipant> findByUser(User user);
    List<ConversationParticipant> findByConversation(Conversation conversation);
    Optional<ConversationParticipant> findByConversationAndUser(Conversation conversation, User user);
}
