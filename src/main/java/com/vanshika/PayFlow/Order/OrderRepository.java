package com.vanshika.PayFlow.Order;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface OrderRepository extends JpaRepository<PaymentOrder, Long> {
    boolean existsByMerchantIdAndReceipt(Long merchantId, String receipt);
    Optional<PaymentOrder> findByIdAndMerchantId(Long id, Long merchantId);

    @Lock(LockModeType.PESSIMISTIC_WRITE) // second payment must wait
    @Query("select o from PaymentOrder o where o.id = :id")
    Optional<PaymentOrder> findForUpdate(@Param("id") Long id);
}