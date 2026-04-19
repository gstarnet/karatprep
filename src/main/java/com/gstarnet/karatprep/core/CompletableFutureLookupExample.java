package com.gstarnet.karatprep.core;

import java.util.concurrent.CompletableFuture;

public class CompletableFutureLookupExample {

    record CustomerProfile(String id, boolean active) {}
    record FraudSignal(String orderId, boolean risky) {}
    record Decision(CustomerProfile customer, FraudSignal fraudSignal) {}

    public static void main(String[] args) {
        Decision decision = authorize("customer-1", "order-9");
        System.out.println(decision);
    }

    static Decision authorize(String customerId, String orderId) {
        CompletableFuture<CustomerProfile> customerFuture =
                CompletableFuture.supplyAsync(() -> lookupCustomer(customerId));
        CompletableFuture<FraudSignal> fraudFuture =
                CompletableFuture.supplyAsync(() -> lookupFraudSignal(orderId));

        // Good when calls are independent and latency matters. Wrong when it hides ordering or error handling.
        return customerFuture.thenCombine(fraudFuture, Decision::new).join();
    }

    private static CustomerProfile lookupCustomer(String customerId) {
        return new CustomerProfile(customerId, true);
    }

    private static FraudSignal lookupFraudSignal(String orderId) {
        return new FraudSignal(orderId, false);
    }
}
