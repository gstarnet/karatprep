package com.gstarnet.karatprep.core;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class JoinListsByIdExample {

    record Order(String id, String customerId, BigDecimal amount) {}
    record CustomerProfile(String id, String email) {}
    record OrderSummary(String orderId, String customerEmail, BigDecimal amount) {}

    public static void main(String[] args) {
        List<Order> orders = List.of(
                new Order("order-1", "customer-1", new BigDecimal("19.99")),
                new Order("order-2", "customer-2", new BigDecimal("35.50")));
        List<CustomerProfile> customers = List.of(
                new CustomerProfile("customer-1", "a@example.com"),
                new CustomerProfile("customer-2", "b@example.com"));

        joinOrdersToCustomers(orders, customers).forEach(System.out::println);
    }

    static List<OrderSummary> joinOrdersToCustomers(List<Order> orders, List<CustomerProfile> customers) {
        Map<String, CustomerProfile> customersById = customers.stream()
                .collect(Collectors.toMap(CustomerProfile::id, Function.identity()));

        return orders.stream()
                .map(order -> new OrderSummary(order.id(), customersById.get(order.customerId()).email(), order.amount()))
                .toList();
    }
}
