package com.vanshika.PayFlow.merchant;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MerchantRepository extends JpaRepository<Merchant, Long> {
    boolean existsByEmail(String email);
    Optional<Merchant> findByApiKeyHash(String apiKeyHash);
}