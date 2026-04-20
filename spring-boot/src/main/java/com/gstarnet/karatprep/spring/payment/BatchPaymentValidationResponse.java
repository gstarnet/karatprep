package com.gstarnet.karatprep.spring.payment;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Batch validation result with a boolean summary and clear per-batch error messages.")
public record BatchPaymentValidationResponse(boolean valid, List<String> errors) {
}
