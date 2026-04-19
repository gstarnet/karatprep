package com.gstarnet.karatprep.core;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DuplicateDetectionExample {

    public static void main(String[] args) {
        List<String> orderIds = List.of("order-1", "order-2", "order-1", "order-3");
        System.out.println("Duplicates: " + duplicateIds(orderIds));
    }

    public static Set<String> duplicateIds(List<String> ids) {
        Set<String> seen = new HashSet<>();
        Set<String> duplicates = new HashSet<>();
        for (String id : ids) {
            if (!seen.add(id)) {
                duplicates.add(id);
            }
        }
        return duplicates;
    }
}
