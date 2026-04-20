package com.gstarnet.karatprep.spring.payment;

import com.gstarnet.karatprep.spring.config.PaymentProperties;
import com.gstarnet.karatprep.spring.customer.CustomerLookupService;
import com.gstarnet.karatprep.spring.events.DomainEvent;
import com.gstarnet.karatprep.spring.events.DomainEventPublisher;
import com.gstarnet.karatprep.spring.order.OrderRepository;
import com.gstarnet.karatprep.spring.order.OrderService;
import com.gstarnet.karatprep.spring.shared.BusinessException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PaymentAuthorizationServiceTest {

    private final CapturingPublisher publisher = new CapturingPublisher();
    private final PaymentAuthorizationService service = new PaymentAuthorizationService(
            new PaymentRepository(),
            new OrderService(new OrderRepository()),
            new CustomerLookupService(),
            publisher,
            new PaymentProperties(List.of("USD"), 2),
            Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC));

    @Test
    void authorizesPaymentAndPublishesEvent() {
        PaymentAuthorizationResponse response = service.authorize(validRequest("idem-1"));

        assertThat(response.status()).isEqualTo(PaymentStatus.AUTHORIZED);
        assertThat(response.replayed()).isFalse();
        assertThat(publisher.events).hasSize(1);
    }

    @Test
    void returnsSamePaymentForDuplicateIdempotencyKey() {
        PaymentAuthorizationResponse first = service.authorize(validRequest("idem-2"));
        PaymentAuthorizationResponse second = service.authorize(validRequest("idem-2"));

        assertThat(second.paymentId()).isEqualTo(first.paymentId());
        assertThat(second.replayed()).isTrue();
        assertThat(publisher.events).hasSize(1);
    }

    @Test
    void rejectsAmountThatDoesNotMatchOrder() {
        PaymentAuthorizationRequest request = new PaymentAuthorizationRequest(
                "idem-3", "order-100", "customer-1", new BigDecimal("1.00"), "USD");

        assertThatThrownBy(() -> service.authorize(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Payment amount does not match order total");
    }

    @Test
    void validatesBatchSizeAndCurrency() {
        BatchPaymentValidationResponse response = service.validateBatch(new BatchPaymentValidationRequest(List.of(
                validRequest("a"),
                new PaymentAuthorizationRequest("b", "order-100", "customer-1", new BigDecimal("42.50"), "CAD"),
                validRequest("c"))));

        assertThat(response.valid()).isFalse();
        assertThat(response.errors()).contains(
                "Batch size exceeds maximum of 2",
                "Unsupported currency CAD for order order-100");
    }

    private static PaymentAuthorizationRequest validRequest(String idempotencyKey) {
        return new PaymentAuthorizationRequest(
                idempotencyKey, "order-100", "customer-1", new BigDecimal("42.50"), "USD");
    }

    private static final class CapturingPublisher implements DomainEventPublisher {
        private final List<DomainEvent> events = new ArrayList<>();

        @Override
        public void publish(DomainEvent event) {
            events.add(event);
        }
    }
}
