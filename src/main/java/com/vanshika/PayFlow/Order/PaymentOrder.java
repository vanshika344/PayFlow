package com.vanshika.PayFlow.Order;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "orders")
@Getter
@NoArgsConstructor
public class PaymentOrder {

    public enum Status { CREATED, PAID, FAILED , REFUNDED}

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long merchantId;
    private long amount;
    private String currency = "INR";
    private String receipt;
    @Enumerated(EnumType.STRING)
    private Status status = Status.CREATED;

    public PaymentOrder(Long merchantId, long amount, String receipt) {
        this.merchantId = merchantId;
        this.amount = amount;
        this.receipt = receipt;
    }
    public void markPaid() { status = Status.PAID; }
    public void markFailed() { status = Status.FAILED; }
    public void markRefunded() { status = Status.REFUNDED; }
}