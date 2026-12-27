package com.vanshika.PayFlow.webhook;

import com.vanshika.PayFlow.merchant.*;
import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class WebhookSender {

    private final OutboxRepository events;
    private final MerchantRepository merchants;
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3)).build();

    @Scheduled(fixedDelay = 5000)
    public void sendPending() {
        for (OutboxEvent event : events.findTop20ByStatusAndNextAttemptAtLessThanEqualOrderByIdAsc(
                OutboxEvent.Status.PENDING, Instant.now())) {
            send(event);
            events.save(event);
        }
    }

    private void send(OutboxEvent event) {
        Merchant merchant = merchants.findById(event.getMerchantId()).orElseThrow();
        if (merchant.getWebhookUrl() == null) {
            event.giveUp();
            return;
        }
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(merchant.getWebhookUrl()))
                    .timeout(Duration.ofSeconds(5))
                    .header("Content-Type", "application/json")
                    .header("X-PayFlow-Signature", sign(event.getPayload(), merchant.getWebhookSecret()))
                    .POST(HttpRequest.BodyPublishers.ofString(event.getPayload()))
                    .build();
            int code = client.send(request, HttpResponse.BodyHandlers.discarding()).statusCode();
            if (code >= 200 && code < 300) event.markSent();
            else event.markAttemptFailed();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            event.markAttemptFailed();
        }
    }

    private String sign(String payload, String secret) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return HexFormat.of().formatHex(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
    }
}