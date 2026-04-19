package com.gstarnet.karatprep.spring.payment;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

@Schema(description = """
        Request DTO for authorizing one payment.
        Technical representation: the idempotency key is the retry-safe business identifier, while order/customer/amount
        values are validated against the in-memory domain model before any side effect is recorded.
        """)
public record PaymentAuthorizationRequest(
        @Schema(description = "Client-generated key used to make retries safe.", example = "idem-100")
        @NotBlank String idempotencyKey,
        @Schema(description = "Order being paid. Example local seed order: order-100.", example = "order-100")
        @NotBlank String orderId,
        @Schema(description = "Customer expected to own the order. Example local seed customer: customer-1.", example = "customer-1")
        @NotBlank String customerId,
        @Schema(description = "Payment amount. Must match the order total in this focused example.", example = "42.50")
        @NotNull @DecimalMin(value = "0.01") BigDecimal amount,
        @Schema(description = "ISO currency code. Must be configured as supported.", example = "USD")
        @NotBlank String currency) {
}
