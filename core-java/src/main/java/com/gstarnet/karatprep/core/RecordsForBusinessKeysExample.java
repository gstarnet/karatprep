package com.gstarnet.karatprep.core;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

public class RecordsForBusinessKeysExample {

    record IdempotencyKey(String merchantId, String requestId) {}
    record PaymentRequest(String orderId, BigDecimal amount, String currency) {}

    public static void main(String[] args) {
        Map<IdempotencyKey, PaymentRequest> requests = new HashMap<>();
        requests.put(
                new IdempotencyKey("merchant-7", "retry-100"),
                new PaymentRequest("order-100", new BigDecimal("42.50"), "USD"));

        System.out.println(requests.get(new IdempotencyKey("merchant-7", "retry-100")));
    }
}
