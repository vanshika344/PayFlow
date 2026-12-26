package com.vanshika.PayFlow.webhook;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;

@Service
@RequiredArgsConstructor
public class OutboxService {

    private final OutboxRepository events;

    @Transactional(propagation = Propagation.MANDATORY) // must join the payment's transaction
    public void publish(Long merchantId, String type, Long orderId, long amount) {
        String payload = """
                {"event":"%s","orderId":%d,"amount":%d}""".formatted(type, orderId, amount);
        events.save(new OutboxEvent(merchantId, type, payload));
    }
}