package com.vanshika.PayFlow.payment;

import static org.assertj.core.api.Assertions.assertThat;

import com.vanshika.PayFlow.Order.*;
import com.vanshika.PayFlow.ledger.*;
import com.vanshika.PayFlow.merchant.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.IntFunction;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest
class PaymentConcurrencyTest {

    @Autowired PaymentController controller;
    @Autowired AccountRepository accounts;
    @Autowired MerchantRepository merchants;
    @Autowired OrderRepository orders;
    @Autowired JdbcTemplate jdbc;

    @Test
    void differentKeys_chargeOnlyOnce() throws Exception {
        Long orderId = newOrder();
        List<Future<Payment>> results = payTogether(orderId, i -> UUID.randomUUID().toString());

        long successes = results.stream()
                .filter(f -> f.state() == Future.State.SUCCESS).count();
        assertThat(successes).isEqualTo(1);
        assertThat(entryCount(orderId)).isEqualTo(2); // one debit, one credit
    }

    @Test
    void sameKey_returnsSamePayment() throws Exception {
        Long orderId = newOrder();
        String key = UUID.randomUUID().toString();
        List<Future<Payment>> results = payTogether(orderId, i -> key);

        Set<Long> ids = new HashSet<>();
        for (Future<Payment> f : results) ids.add(f.get().getId());
        assertThat(ids).hasSize(1);
        assertThat(entryCount(orderId)).isEqualTo(2);
    }

    private List<Future<Payment>> payTogether(Long orderId, IntFunction<String> key)
            throws InterruptedException {
        List<Callable<Payment>> tasks = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            String k = key.apply(i);
            tasks.add(() -> controller.pay(orderId, k, new PaymentController.Request(true)));
        }
        try (var pool = Executors.newFixedThreadPool(10)) {
            return pool.invokeAll(tasks);
        }
    }

    private Long newOrder() {
        String unique = UUID.randomUUID().toString();
        Account account = accounts.save(new Account("Test Payable", Account.Type.LIABILITY));
        Merchant merchant = merchants.save(new Merchant("Test", unique + "@example.com",
                MerchantController.hash(unique), account.getId()));
        return orders.save(new PaymentOrder(merchant.getId(), 1000, unique)).getId();
    }

    private int entryCount(Long orderId) {
        return jdbc.queryForObject("""
                select count(*) from ledger_entries e
                join ledger_transactions t on t.id = e.transaction_id
                where t.reference = ?""", Integer.class, "order-" + orderId);
    }
}