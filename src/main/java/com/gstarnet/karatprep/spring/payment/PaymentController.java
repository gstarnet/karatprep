package com.gstarnet.karatprep.spring.payment;

import com.gstarnet.karatprep.spring.shared.ApiError;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/payments")
@Tag(
        name = "Payments",
        description = """
                Payment authorization and validation examples.
                Technical representation: demonstrates REST controller to service to repository layering, request validation,
                idempotency, short transaction-boundary thinking, and async event publishing through an abstraction.
                """)
public class PaymentController {

    private final PaymentAuthorizationService authorizationService;

    public PaymentController(PaymentAuthorizationService authorizationService) {
        this.authorizationService = authorizationService;
    }

    @PostMapping("/authorize")
    @Operation(
            summary = "POST /payments/authorize - authorize a retry-safe payment",
            description = """
                    Request URL: POST /payments/authorize

                    Problem:
                    Payment clients retry when a network call times out. Without idempotency, a retry can create duplicate
                    authorizations or publish duplicate downstream events.

                    Implemented solution:
                    The controller validates the request DTO, delegates to PaymentAuthorizationService, checks order/customer
                    business rules, stores the first result by idempotency key, and returns the original result for later
                    retries. This prevents duplicate side effects while keeping the controller thin and testable.
                    """,
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "Payment authorization request. Use order-100/customer-1/42.50/USD for the seeded happy path.",
                    content = @Content(
                            schema = @Schema(implementation = PaymentAuthorizationRequest.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "idempotencyKey": "idem-100",
                                      "orderId": "order-100",
                                      "customerId": "customer-1",
                                      "amount": "42.50",
                                      "currency": "USD"
                                    }
                                    """))),
            responses = {
                    @ApiResponse(responseCode = "200", description = "Payment authorized or idempotent replay returned",
                            content = @Content(schema = @Schema(implementation = PaymentAuthorizationResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Request validation failed",
                            content = @Content(schema = @Schema(implementation = ApiError.class))),
                    @ApiResponse(responseCode = "404", description = "Order or customer was not found",
                            content = @Content(schema = @Schema(implementation = ApiError.class))),
                    @ApiResponse(responseCode = "422", description = "Business rule failed, such as amount or currency mismatch",
                            content = @Content(schema = @Schema(implementation = ApiError.class)))
            })
    PaymentAuthorizationResponse authorize(@Valid @RequestBody PaymentAuthorizationRequest request) {
        return authorizationService.authorize(request);
    }

    @PostMapping("/batches/validate")
    @Operation(
            summary = "POST /payments/batches/validate - validate a payment batch before processing",
            description = """
                    Request URL: POST /payments/batches/validate

                    Problem:
                    Batch handlers should reject invalid or oversized work before starting side effects, remote calls, or writes.

                    Implemented solution:
                    The endpoint runs Jakarta validation on every request item, then performs cheap service-level checks such
                    as configured batch size and supported currency. It returns all batch-level errors so callers can fix the
                    request in one pass.
                    """,
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "Batch of payment authorization requests to validate.",
                    content = @Content(
                            schema = @Schema(implementation = BatchPaymentValidationRequest.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "requests": [
                                        {
                                          "idempotencyKey": "batch-idem-1",
                                          "orderId": "order-100",
                                          "customerId": "customer-1",
                                          "amount": "42.50",
                                          "currency": "USD"
                                        }
                                      ]
                                    }
                                    """))),
            responses = {
                    @ApiResponse(responseCode = "200", description = "Batch validation completed",
                            content = @Content(schema = @Schema(implementation = BatchPaymentValidationResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Request shape validation failed",
                            content = @Content(schema = @Schema(implementation = ApiError.class)))
            })
    BatchPaymentValidationResponse validateBatch(@Valid @RequestBody BatchPaymentValidationRequest request) {
        return authorizationService.validateBatch(request);
    }
}
