package com.feelfree.repository;

import com.feelfree.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    // Get all messages for a specific user, ordered by time
    List<Message> findByUserIdOrderBySentAtAsc(Long userId);
}
