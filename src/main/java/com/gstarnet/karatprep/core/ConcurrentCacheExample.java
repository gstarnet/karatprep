package com.gstarnet.karatprep.core;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ConcurrentCacheExample {

    static final class CustomerCache {
        private final Map<String, String> emailByCustomerId = new ConcurrentHashMap<>();

        String getOrLoadEmail(String customerId) {
            return emailByCustomerId.computeIfAbsent(customerId, this::loadEmail);
        }

        private String loadEmail(String customerId) {
            return customerId + "@example.com";
        }
    }

    public static void main(String[] args) {
        CustomerCache cache = new CustomerCache();
        System.out.println(cache.getOrLoadEmail("customer-42"));
    }
}
