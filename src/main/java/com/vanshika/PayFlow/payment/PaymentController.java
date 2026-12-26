package com.vanshika.PayFlow.payment;
import com.vanshika.PayFlow.webhook.OutboxService;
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

    private final OutboxService outbox;
    private final OrderRepository orders;
    private final PaymentRepository payments;
    private final MerchantRepository merchants;
    private final AccountRepository accounts;
    private final LedgerService ledger;

    record Request(boolean success) {}
    @PostMapping("/{orderId}/pay")
    @Transactional
    public Payment pay(@PathVariable Long orderId,
                       @RequestHeader("Idempotency-Key") String key,
                       @RequestBody Request request) {
        PaymentOrder order = orders.findForUpdate(orderId) // lock first
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Payment.Status wanted = request.success()
                ? Payment.Status.SUCCESS : Payment.Status.FAILED;

        var previous = payments.findByIdempotencyKey(key);
        if (previous.isPresent()) {
            Payment p = previous.get();
            if (!p.getOrderId().equals(orderId) || p.getStatus() != wanted)
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Key already used for a different request");
            return p; // retry: same answer, no new charge
        }

        if (order.getStatus() == PaymentOrder.Status.PAID || order.getStatus() == PaymentOrder.Status.REFUNDED)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Order already paid");

        if (!request.success()) {
            order.markFailed();
        } else {
            Long cashId = accounts.findByName("PayFlow Gateway Cash").orElseThrow().getId();
            Long merchantAccountId = merchants.findById(order.getMerchantId())
                    .orElseThrow().getAccountId();
            ledger.post("order-" + orderId, "Payment for order " + orderId,
                    cashId, merchantAccountId, order.getAmount());
            order.markPaid();
            outbox.publish(order.getMerchantId(), "payment.success", orderId, order.getAmount());
        }
        return payments.save(new Payment(orderId, wanted, key));
    }
}