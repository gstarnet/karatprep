package com.gstarnet.karatprep.spring.payment;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

@Schema(description = """
        Batch validation request for payment authorization payloads.
        Technical representation: validates the batch shape and cheap business checks before expensive or side-effecting work.
        """)
public record BatchPaymentValidationRequest(@NotEmpty List<@Valid PaymentAuthorizationRequest> requests) {
}
