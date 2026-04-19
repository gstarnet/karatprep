package com.gstarnet.karatprep.spring.payment;

import com.gstarnet.karatprep.spring.events.DomainEvent;

import java.time.Instant;

public record PaymentAuthorizedEvent(
        String eventId,
        Instant occurredAt,
        String paymentId,
        String orderId,
        String customerId) implements DomainEvent {
}
