package com.jzargo.pricing.repository;

import com.jzargo.pricing.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageRepository extends JpaRepository<Message, Long> {
    boolean existsByMessageId(String messageId);
}
