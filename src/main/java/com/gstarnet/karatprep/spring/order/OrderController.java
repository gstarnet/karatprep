package com.gstarnet.karatprep.spring.order;

import com.gstarnet.karatprep.spring.shared.ApiError;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders")
@Tag(
        name = "Orders",
        description = """
                Order read examples.
                Technical representation: demonstrates controller-service-repository layering and DTO/domain separation for a
                simple read path that payment authorization can depend on.
                """)
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/{orderId}")
    @Operation(
            summary = "GET /orders/{orderId} - look up an order",
            description = """
                    Request URL: GET /orders/{orderId}

                    Problem:
                    Payment services usually need a fast, explainable read path to verify order ownership, amount, currency,
                    and status before authorizing money movement.

                    Implemented solution:
                    The controller delegates to OrderService, which translates a missing repository result into a 404. The
                    response is an API DTO instead of exposing the repository record directly.
                    """,
            responses = {
                    @ApiResponse(responseCode = "200", description = "Order found",
                            content = @Content(schema = @Schema(implementation = OrderResponse.class))),
                    @ApiResponse(responseCode = "404", description = "Order not found",
                            content = @Content(schema = @Schema(implementation = ApiError.class)))
            })
    OrderResponse getOrder(
            @Parameter(description = "Order identifier. Seed value: order-100.", example = "order-100")
            @PathVariable String orderId) {
        return OrderResponse.from(orderService.getOrder(orderId));
    }
}
