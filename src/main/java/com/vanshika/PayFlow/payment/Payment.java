package com.vanshika.PayFlow.payment;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "payments")
@Getter
@NoArgsConstructor
public class Payment {

    public enum Status { SUCCESS, FAILED }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long orderId;
    @Enumerated(EnumType.STRING)
    private Status status;
    private String idempotencyKey;

    public Payment(Long orderId, Status status, String idempotencyKey) {
        this.orderId = orderId;
        this.status = status;
        this.idempotencyKey = idempotencyKey;
    }
}