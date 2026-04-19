package com.gstarnet.karatprep.spring.payment;

import com.gstarnet.karatprep.spring.config.PaymentProperties;
import com.gstarnet.karatprep.spring.customer.CustomerLookupService;
import com.gstarnet.karatprep.spring.events.DomainEventPublisher;
import com.gstarnet.karatprep.spring.order.Order;
import com.gstarnet.karatprep.spring.order.OrderService;
import com.gstarnet.karatprep.spring.order.OrderStatus;
import com.gstarnet.karatprep.spring.shared.BusinessException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class PaymentAuthorizationService {

    private final PaymentRepository paymentRepository;
    private final OrderService orderService;
    private final CustomerLookupService customerLookupService;
    private final DomainEventPublisher eventPublisher;
    private final PaymentProperties paymentProperties;
    private final Clock clock;

    @Autowired
    public PaymentAuthorizationService(
            PaymentRepository paymentRepository,
            OrderService orderService,
            CustomerLookupService customerLookupService,
            DomainEventPublisher eventPublisher,
            PaymentProperties paymentProperties) {
        this(paymentRepository, orderService, customerLookupService, eventPublisher, paymentProperties, Clock.systemUTC());
    }

    PaymentAuthorizationService(
            PaymentRepository paymentRepository,
            OrderService orderService,
            CustomerLookupService customerLookupService,
            DomainEventPublisher eventPublisher,
            PaymentProperties paymentProperties,
            Clock clock) {
        this.paymentRepository = paymentRepository;
        this.orderService = orderService;
        this.customerLookupService = customerLookupService;
        this.eventPublisher = eventPublisher;
        this.paymentProperties = paymentProperties;
        this.clock = clock;
    }

    public PaymentAuthorizationResponse authorize(PaymentAuthorizationRequest request) {
        Payment existing = paymentRepository.findByIdempotencyKey(request.idempotencyKey()).orElse(null);
        if (existing != null) {
            return PaymentAuthorizationResponse.from(existing, true);
        }

        Order order = orderService.getOrder(request.orderId());
        customerLookupService.requireActiveCustomer(request.customerId());
        validateRequestAgainstOrder(request, order);

        // With a real database this method would be one short transaction: validate, insert payment, publish after commit.
        Payment payment = new Payment(
                UUID.randomUUID().toString(),
                request.idempotencyKey(),
                request.orderId(),
                request.customerId(),
                request.amount(),
                request.currency(),
                PaymentStatus.AUTHORIZED,
                Instant.now(clock));

        Payment saved = paymentRepository.saveIfAbsent(payment);
        boolean replayed = !saved.paymentId().equals(payment.paymentId());
        if (!replayed) {
            eventPublisher.publish(new PaymentAuthorizedEvent(
                    UUID.randomUUID().toString(),
                    Instant.now(clock),
                    saved.paymentId(),
                    saved.orderId(),
                    saved.customerId()));
        }
        return PaymentAuthorizationResponse.from(saved, replayed);
    }

    public BatchPaymentValidationResponse validateBatch(BatchPaymentValidationRequest batch) {
        List<String> errors = new ArrayList<>();
        if (batch.requests().size() > paymentProperties.maxBatchSize()) {
            errors.add("Batch size exceeds maximum of " + paymentProperties.maxBatchSize());
        }

        for (PaymentAuthorizationRequest request : batch.requests()) {
            if (!paymentProperties.supportedCurrencies().contains(request.currency())) {
                errors.add("Unsupported currency " + request.currency() + " for order " + request.orderId());
            }
        }
        return new BatchPaymentValidationResponse(errors.isEmpty(), errors);
    }

    private void validateRequestAgainstOrder(PaymentAuthorizationRequest request, Order order) {
        if (order.status() != OrderStatus.OPEN) {
            throw new BusinessException("Order is not open for payment: " + request.orderId());
        }
        if (!order.customerId().equals(request.customerId())) {
            throw new BusinessException("Payment customer does not match order customer");
        }
        if (order.total().compareTo(request.amount()) != 0) {
            throw new BusinessException("Payment amount does not match order total");
        }
        if (!order.currency().equals(request.currency())) {
            throw new BusinessException("Payment currency does not match order currency");
        }
        if (!paymentProperties.supportedCurrencies().contains(request.currency())) {
            throw new BusinessException("Unsupported currency: " + request.currency());
        }
    }
}
