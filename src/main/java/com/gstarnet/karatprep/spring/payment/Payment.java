package com.gstarnet.karatprep.spring.payment;

import java.math.BigDecimal;
import java.time.Instant;

public record Payment(
        String paymentId,
        String idempotencyKey,
        String orderId,
        String customerId,
        BigDecimal amount,
        String currency,
        PaymentStatus status,
        Instant authorizedAt) {
}
