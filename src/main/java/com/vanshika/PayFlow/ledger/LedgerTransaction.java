package com.vanshika.PayFlow.ledger;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "ledger_transactions")
@Getter
@NoArgsConstructor
public class LedgerTransaction {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String reference;
    private String description;

    public LedgerTransaction(String reference, String description) {
        this.reference = reference;
        this.description = description;
    }
}