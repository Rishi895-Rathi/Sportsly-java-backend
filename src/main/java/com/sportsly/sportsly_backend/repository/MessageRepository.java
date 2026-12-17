package com.sportsly.sportsly_backend.repository;

import com.sportsly.sportsly_backend.entity.Conversation;
import com.sportsly.sportsly_backend.entity.Message;
import com.sportsly.sportsly_backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
    List<Message> findBySenderAndReceiverOrReceiverAndSenderOrderByTimestampAsc(User sender1, User receiver1, User receiver2, User sender2);
    List<Message> findByConversationOrderByTimestampAsc(Conversation conversation);
    Optional<Message> findFirstByConversationOrderByTimestampDesc(Conversation conversation);
}
