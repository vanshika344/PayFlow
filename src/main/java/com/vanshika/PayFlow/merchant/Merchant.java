package com.vanshika.PayFlow.merchant;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "merchants")
@Getter
@NoArgsConstructor
public class Merchant {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String email;
    private String apiKeyHash;
    private Long accountId;
    private String webhookUrl;
    private String webhookSecret;

    public void setWebhook(String url, String secret) {
        this.webhookUrl = url;
        this.webhookSecret = secret;
    }

    public Merchant(String name, String email, String apiKeyHash, Long accountId) {
        this.name = name;
        this.email = email;
        this.apiKeyHash = apiKeyHash;
        this.accountId = accountId;
    }
}