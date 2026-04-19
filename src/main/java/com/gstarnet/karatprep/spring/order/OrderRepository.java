package com.gstarnet.karatprep.spring.order;

import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class OrderRepository {

    private final Map<String, Order> orders = new ConcurrentHashMap<>();

    public OrderRepository() {
        orders.put("order-100", new Order("order-100", "customer-1", new BigDecimal("42.50"), "USD", OrderStatus.OPEN));
        orders.put("order-200", new Order("order-200", "customer-2", new BigDecimal("15.00"), "USD", OrderStatus.OPEN));
    }

    public Optional<Order> findById(String id) {
        return Optional.ofNullable(orders.get(id));
    }
}
