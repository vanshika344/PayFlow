package com.vanshika.PayFlow.Order;

import com.vanshika.PayFlow.merchant.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderRepository orders;
    private final MerchantRepository merchants;

    record Request(@Min(100) long amount,
                   @NotBlank @Size(max = 100) String receipt) {}

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentOrder create(@RequestHeader("X-API-Key") String apiKey,
                               @Valid @RequestBody Request request) {
        Long merchantId = authenticate(apiKey);
        if (orders.existsByMerchantIdAndReceipt(merchantId, request.receipt()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Receipt already used");

        return orders.save(new PaymentOrder(merchantId, request.amount(), request.receipt()));
    }

    @GetMapping("/{id}")
    public PaymentOrder get(@RequestHeader("X-API-Key") String apiKey,
                            @PathVariable Long id) {
        return orders.findByIdAndMerchantId(id, authenticate(apiKey))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private Long authenticate(String apiKey) {
        return merchants.findByApiKeyHash(MerchantController.hash(apiKey))
                .map(Merchant::getId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }
}