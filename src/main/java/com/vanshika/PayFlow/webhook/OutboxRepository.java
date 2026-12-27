package com.vanshika.PayFlow.webhook;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface OutboxRepository extends JpaRepository<OutboxEvent, Long> {
    List<OutboxEvent> findTop20ByStatusAndNextAttemptAtLessThanEqualOrderByIdAsc(
            OutboxEvent.Status status, Instant time);
}