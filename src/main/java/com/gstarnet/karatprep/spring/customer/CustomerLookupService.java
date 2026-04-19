package com.gstarnet.karatprep.spring.customer;

import com.gstarnet.karatprep.spring.shared.NotFoundException;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Service
public class CustomerLookupService {

    private final Map<String, CustomerProfile> customers = Map.of(
            "customer-1", new CustomerProfile("customer-1", "buyer1@example.com", true),
            "customer-2", new CustomerProfile("customer-2", "buyer2@example.com", true));

    public Optional<CustomerProfile> findById(String id) {
        return Optional.ofNullable(customers.get(id));
    }

    public CustomerProfile requireActiveCustomer(String id) {
        CustomerProfile customer = findById(id)
                .orElseThrow(() -> new NotFoundException("Customer not found: " + id));
        if (!customer.active()) {
            throw new NotFoundException("Customer is not active: " + id);
        }
        return customer;
    }
}
