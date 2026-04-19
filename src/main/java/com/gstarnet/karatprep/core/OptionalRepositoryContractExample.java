package com.gstarnet.karatprep.core;

import java.util.Map;
import java.util.Optional;

public class OptionalRepositoryContractExample {

    record CustomerProfile(String id, String email) {}

    static final class CustomerRepository {
        private final Map<String, CustomerProfile> customers = Map.of(
                "customer-1", new CustomerProfile("customer-1", "buyer@example.com"));

        Optional<CustomerProfile> findById(String id) {
            return Optional.ofNullable(customers.get(id));
        }
    }

    public static void main(String[] args) {
        CustomerRepository repository = new CustomerRepository();
        String email = repository.findById("customer-1")
                .map(CustomerProfile::email)
                .orElse("missing@example.com");
        System.out.println(email);
    }
}
