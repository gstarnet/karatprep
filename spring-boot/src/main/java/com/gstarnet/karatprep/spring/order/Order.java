package com.gstarnet.karatprep.spring.order;

import java.math.BigDecimal;

public record Order(String id, String customerId, BigDecimal total, String currency, OrderStatus status) {
}
