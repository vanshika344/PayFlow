package com.vanshika.PayFlow.payment;

import com.vanshika.PayFlow.Order.*;
import com.vanshika.PayFlow.ledger.*;
import com.vanshika.PayFlow.merchant.*;
import com.vanshika.PayFlow.webhook.OutboxService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequiredArgsConstructor
public class RefundController {

    private final OutboxService outbox;
    private final OrderRepository orders;
    private final MerchantRepository merchants;
    private final AccountRepository accounts;
    private final LedgerService ledger;

    @PostMapping("/api/orders/{orderId}/refund")
    @Transactional
    public PaymentOrder refund(@PathVariable Long orderId,
                               @RequestHeader("X-API-Key") String apiKey) {
        Merchant merchant = merchants.findByApiKeyHash(MerchantController.hash(apiKey))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        PaymentOrder order = orders.findForUpdate(orderId)
                .filter(o -> o.getMerchantId().equals(merchant.getId()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (order.getStatus() != PaymentOrder.Status.PAID)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only a paid order can be refunded");

        Long cashId = accounts.findByName("PayFlow Gateway Cash").orElseThrow().getId();
        ledger.post("refund-" + orderId, "Refund for order " + orderId,
                merchant.getAccountId(), cashId, order.getAmount());
        order.markRefunded();
        outbox.publish(merchant.getId(), "refund.processed", orderId, order.getAmount());
        return order;
    }
}