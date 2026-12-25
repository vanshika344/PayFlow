package com.vanshika.PayFlow.Order;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<PaymentOrder, Long> {
    boolean existsByMerchantIdAndReceipt(Long merchantId, String receipt);
    Optional<PaymentOrder> findByIdAndMerchantId(Long id, Long merchantId);
}