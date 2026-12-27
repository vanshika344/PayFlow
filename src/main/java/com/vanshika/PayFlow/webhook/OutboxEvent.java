package com.vanshika.PayFlow.webhook;
import jakarta.persistence.*;
import java.time.Instant;
import lombok.*;

@Entity
@Table(name = "outbox_events")
@Getter
@NoArgsConstructor
public class OutboxEvent {

    public enum Status { PENDING, SENT, FAILED }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long merchantId;
    private String eventType;
    private String payload;
    @Enumerated(EnumType.STRING)
    private Status status = Status.PENDING;
    private int attempts;
    private Instant nextAttemptAt = Instant.now();

    public OutboxEvent(Long merchantId, String eventType, String payload) {
        this.merchantId = merchantId;
        this.eventType = eventType;
        this.payload = payload;
    }
    public void markSent() { attempts++; status = Status.SENT; }

    public void markAttemptFailed() {
        attempts++;
        if (attempts >= 5) status = Status.FAILED;
        else nextAttemptAt = Instant.now().plusSeconds(10L << (attempts - 1)); // 10, 20, 40, 80 s
    }

    public void giveUp() { status = Status.FAILED; }
}