package com.vanshika.PayFlow.payment;

import com.vanshika.PayFlow.Order.*;
import com.vanshika.PayFlow.ledger.*;
import com.vanshika.PayFlow.merchant.MerchantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/checkout")
@RequiredArgsConstructor
public class PaymentController {

    private final OrderRepository orders;
    private final PaymentRepository payments;
    private final MerchantRepository merchants;
    private final AccountRepository accounts;
    private final LedgerService ledger;

    record Request(boolean success) {}

    @PostMapping("/{orderId}/pay")
    @Transactional
    public Payment pay(@PathVariable Long orderId, @RequestBody Request request) {
        PaymentOrder order = orders.findForUpdate(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (order.getStatus() == PaymentOrder.Status.PAID)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Order already paid");

        if (!request.success()) {
            order.markFailed();
            return payments.save(new Payment(orderId, Payment.Status.FAILED));
        }

        Long cashId = accounts.findByName("PayFlow Gateway Cash").orElseThrow().getId();
        Long merchantAccountId = merchants.findById(order.getMerchantId())
                .orElseThrow().getAccountId();

        ledger.post("order-" + orderId, "Payment for order " + orderId,
                cashId, merchantAccountId, order.getAmount());
        order.markPaid();
        return payments.save(new Payment(orderId, Payment.Status.SUCCESS));
    }
}