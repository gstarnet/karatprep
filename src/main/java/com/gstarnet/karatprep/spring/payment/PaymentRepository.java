package com.gstarnet.karatprep.spring.payment;

import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Repository
public class PaymentRepository {

    private final ConcurrentMap<String, Payment> paymentsByIdempotencyKey = new ConcurrentHashMap<>();

    public Optional<Payment> findByIdempotencyKey(String idempotencyKey) {
        return Optional.ofNullable(paymentsByIdempotencyKey.get(idempotencyKey));
    }

    public Payment saveIfAbsent(Payment payment) {
        Payment existing = paymentsByIdempotencyKey.putIfAbsent(payment.idempotencyKey(), payment);
        return existing == null ? payment : existing;
    }
}
