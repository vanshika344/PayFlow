package com.vanshika.PayFlow.ledger;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "ledger_entries")
@Getter
@NoArgsConstructor
public class LedgerEntry {

    public enum Direction { DEBIT, CREDIT }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long transactionId;
    private Long accountId;
    @Enumerated(EnumType.STRING)
    private Direction direction;
    private long amount; // paise

    public LedgerEntry(Long transactionId, Long accountId, Direction direction, long amount) {
        this.transactionId = transactionId;
        this.accountId = accountId;
        this.direction = direction;
        this.amount = amount;
    }
}