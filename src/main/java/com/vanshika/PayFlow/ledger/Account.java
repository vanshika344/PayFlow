package com.vanshika.PayFlow.ledger;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "accounts")
@Getter
@NoArgsConstructor
public class Account {

    public enum Type { ASSET, LIABILITY, REVENUE, EXPENSE, CAPITAL }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    @Enumerated(EnumType.STRING)
    private Type type;

    public Account(String name, Type type) {
        this.name = name;
        this.type = type;
    }
}