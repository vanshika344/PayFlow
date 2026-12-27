package com.vanshika.PayFlow.merchant;

import com.vanshika.PayFlow.ledger.Account;
import com.vanshika.PayFlow.ledger.AccountRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.Base64;
import java.util.HexFormat;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/merchants")
@RequiredArgsConstructor
public class MerchantController {

    private final MerchantRepository merchants;
    private final AccountRepository accounts;

    record Request(@NotBlank @Size(max = 100) String name,
                   @NotBlank @Email @Size(max = 150) String email) {}
    record Response(Long id, String name, String apiKey) {}

    record WebhookRequest(@NotBlank @Size(max = 300) @Pattern(regexp = "https?://.+") String url) {}
    record WebhookResponse(String url, String secret) {}

    @PutMapping("/webhook")
    @Transactional
    public WebhookResponse setWebhook(@RequestHeader("X-API-Key") String apiKey,
                                      @Valid @RequestBody WebhookRequest request) {
        Merchant merchant = merchants.findByApiKeyHash(hash(apiKey))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        byte[] random = new byte[32];
        new SecureRandom().nextBytes(random);
        String secret = "whsec_" + Base64.getUrlEncoder().withoutPadding().encodeToString(random);
        merchant.setWebhook(request.url(), secret);
        return new WebhookResponse(request.url(), secret);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Response register(@Valid @RequestBody Request request) {
        if (merchants.existsByEmail(request.email()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");

        byte[] random = new byte[32];
        new SecureRandom().nextBytes(random);
        String apiKey = "sk_test_" + Base64.getUrlEncoder().withoutPadding().encodeToString(random);

        Account account = accounts.save(
                new Account(request.name() + " Payable", Account.Type.LIABILITY));
        Merchant merchant = merchants.save(
                new Merchant(request.name(), request.email(), hash(apiKey), account.getId()));

        return new Response(merchant.getId(), merchant.getName(), apiKey);
    }

    public static String hash(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}