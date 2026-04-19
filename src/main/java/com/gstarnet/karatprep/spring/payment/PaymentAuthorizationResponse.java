package com.gstarnet.karatprep.spring.payment;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;

@Schema(description = """
        Response DTO for a payment authorization.
        Technical representation: replayed=true means the idempotency key was already processed and the service returned
        the original result without publishing another event or creating another payment.
        """)
public record PaymentAuthorizationResponse(
        @Schema(description = "Internal payment identifier generated when the authorization is first accepted.")
        String paymentId,
        @Schema(description = "Order that was authorized.", example = "order-100")
        String orderId,
        @Schema(description = "Authorized amount.", example = "42.50")
        BigDecimal amount,
        @Schema(description = "Authorized currency.", example = "USD")
        String currency,
        @Schema(description = "Authorization status for the focused example.", example = "AUTHORIZED")
        PaymentStatus status,
        @Schema(description = "True when this response came from a previous authorization using the same idempotency key.")
        boolean replayed,
        @Schema(description = "UTC timestamp when the original authorization was recorded.")
        Instant authorizedAt) {

    static PaymentAuthorizationResponse from(Payment payment, boolean replayed) {
        return new PaymentAuthorizationResponse(
                payment.paymentId(),
                payment.orderId(),
                payment.amount(),
                payment.currency(),
                payment.status(),
                replayed,
                payment.authorizedAt());
    }
}
