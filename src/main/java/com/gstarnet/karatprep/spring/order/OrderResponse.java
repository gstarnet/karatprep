package com.gstarnet.karatprep.spring.order;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = """
        Read-only order DTO returned by the API.
        Technical representation: API response shape is separate from repository/domain storage so external contracts can
        evolve without forcing persistence or domain model changes.
        """)
public record OrderResponse(String id, String customerId, BigDecimal total, String currency, OrderStatus status) {

    static OrderResponse from(Order order) {
        return new OrderResponse(order.id(), order.customerId(), order.total(), order.currency(), order.status());
    }
}
