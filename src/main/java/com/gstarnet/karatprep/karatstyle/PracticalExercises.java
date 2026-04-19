package com.gstarnet.karatprep.karatstyle;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class PracticalExercises {

    public record PaymentEvent(String eventId, String orderId, String status) {}
    public record CustomerProfile(String id, String email) {}
    public record LookupResult(String id, String value) {}
    public record Invoice(String id, LocalDate dueDate, BigDecimal amount) {}
    public record BusinessKey(String merchantId, String externalId) {}
    public record ProcessingResult(String idempotencyKey, boolean replayed, String value) {}
    public record PaymentRequest(String orderId, String customerId, BigDecimal amount, String currency) {}
    public record PaymentResult(String orderId, boolean accepted, String message) {}

    public static void main(String[] args) {
        System.out.println(deduplicateOrderIds(List.of("o1", "o2", "o1")));
    }

    /**
     * Exercise: deduplicate incoming order IDs.
     * Demonstrates HashSet-backed duplicate removal. Good for request cleanup; wrong if duplicate frequency matters.
     * Performance: one pass through request IDs, preserving first-seen order for explainability.
     */
    public static List<String> deduplicateOrderIds(List<String> orderIds) {
        Set<String> seen = new HashSet<>();
        List<String> result = new ArrayList<>();

        /*
         * Option 1: stream filter.
         *
         * Good in application code when the project already uses this idiom and
         * the list is processed sequentially. It is compact and preserves first-seen
         * order because the stream processes the list from left to right.
         *
         * Avoid when maintainability is more important than brevity, or if someone
         * might later switch this to a parallel stream. The filter has a side effect:
         * seen.add(orderId) changes external state while also returning true only
         * for the first occurrence.
         *
        return orderIds.stream()
                .filter(seen::add)
                .toList();
        */

        /*
         * Option 2: forEach lambda.
         *
         * Works in real application code, but is usually not the best shape for this
         * operation. The lambda mutates both seen and result, so the code is still
         * imperative while being a little harder to step through, break, continue,
         * or extend with validation and logging.
         *
         * Use for simple callbacks with one obvious action. Prefer a loop when the
         * body has branching or multiple side effects.
         *
        orderIds.forEach(orderId -> {
            if (seen.add(orderId)) {
                result.add(orderId);
            }
        });
        */

        /*
         * Option 3: enhanced for loop.
         *
         * Best practical default for application code here. The mutation is explicit,
         * debugging is straightforward, and future changes such as logging, validation,
         * metrics, or early exit can be added without reshaping the code.
         */
        for (String orderId : orderIds) {
            if (seen.add(orderId)) {
                result.add(orderId);
            }
        }
        return result;
    }

    /**
     * Exercise: group payment events by order.
     * Useful for building per-order timelines; wrong for unbounded streams without paging/windowing.
     */
    public static Map<String, List<PaymentEvent>> groupPaymentEventsByOrder(List<PaymentEvent> events) {
        Map<String, List<PaymentEvent>> grouped = new LinkedHashMap<>();
        for (PaymentEvent event : events) {
            grouped.computeIfAbsent(event.orderId(), ignored -> new ArrayList<>()).add(event);
        }
        return grouped;
    }

    /**
     * Exercise: count statuses in a batch.
     * Useful for batch summaries and monitoring. This is a single pass through events.
     */
    public static Map<String, Long> countStatuses(List<PaymentEvent> events) {
        Map<String, Long> counts = new HashMap<>();
        for (PaymentEvent event : events) {
            counts.merge(event.status(), 1L, Long::sum);
        }
        return counts;
    }

    /**
     * Exercise: find missing customer IDs after lookup.
     * Build a found-ID set once, then compare requested IDs without repeated scans.
     */
    public static List<String> missingCustomerIds(List<String> requestedIds, List<CustomerProfile> foundCustomers) {
        Set<String> foundIds = foundCustomers.stream()
                .map(CustomerProfile::id)
                .collect(Collectors.toSet());
        return requestedIds.stream()
                .filter(id -> !foundIds.contains(id))
                .toList();
    }

    /**
     * Exercise: merge two result sets by ID.
     * Good when two independent service calls return partial data for the same IDs.
     */
    public static Map<String, String> mergeResultSets(List<LookupResult> first, List<LookupResult> second) {
        Map<String, String> merged = new LinkedHashMap<>();
        for (LookupResult result : first) {
            merged.put(result.id(), result.value());
        }
        for (LookupResult result : second) {
            merged.merge(result.id(), result.value(), (left, right) -> left + "|" + right);
        }
        return merged;
    }

    /**
     * Exercise: sort invoices by due date then amount.
     * Business sorting should be explicit so reviewers can confirm tie-breakers.
     */
    public static List<Invoice> sortInvoices(List<Invoice> invoices) {
        return invoices.stream()
                .sorted(Comparator.comparing(Invoice::dueDate).thenComparing(Invoice::amount))
                .toList();
    }

    /**
     * Exercise: validate unique business keys.
     * Prevents ambiguous updates before any side effects happen.
     */
    public static void validateUniqueBusinessKeys(List<BusinessKey> keys) {
        Set<BusinessKey> seen = new HashSet<>();
        for (BusinessKey key : keys) {
            if (!seen.add(key)) {
                throw new IllegalArgumentException("Duplicate business key: " + key);
            }
        }
    }

    /**
     * Exercise: make retry-safe processing with idempotency key.
     * Good for retryable HTTP handlers; wrong if payload mismatch under same key is ignored in real systems.
     */
    public static ProcessingResult retrySafeProcess(
            Map<String, String> processedByKey,
            String idempotencyKey,
            Supplier<String> processor) {
        String existing = processedByKey.get(idempotencyKey);
        if (existing != null) {
            return new ProcessingResult(idempotencyKey, true, existing);
        }
        String value = processor.get();
        processedByKey.put(idempotencyKey, value);
        return new ProcessingResult(idempotencyKey, false, value);
    }

    /**
     * Exercise: detect duplicate processing events.
     * Event IDs are natural set keys when event producers guarantee stable IDs.
     */
    public static Set<String> duplicateEventIds(List<PaymentEvent> events) {
        Set<String> seen = new HashSet<>();
        Set<String> duplicates = new HashSet<>();
        for (PaymentEvent event : events) {
            if (!seen.add(event.eventId())) {
                duplicates.add(event.eventId());
            }
        }
        return duplicates;
    }

    /**
     * Exercise: build lookup map once instead of repeated scanning.
     * Practical performance explanation: one map build plus one pass avoids scanning all customers for every order.
     */
    public static Map<String, CustomerProfile> customerLookupMap(List<CustomerProfile> customers) {
        Map<String, CustomerProfile> byId = new HashMap<>();
        for (CustomerProfile customer : customers) {
            byId.put(customer.id(), customer);
        }
        return byId;
    }

    /**
     * Exercise: refactor a large method into smaller methods.
     * The top-level method reads like a checklist; details are isolated and testable.
     */
    public static PaymentResult authorizeSimplePayment(PaymentRequest request) {
        validatePositiveAmount(request);
        validateSupportedCurrency(request.currency());
        return new PaymentResult(request.orderId(), true, "accepted");
    }

    private static void validatePositiveAmount(PaymentRequest request) {
        if (request.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
    }

    private static void validateSupportedCurrency(String currency) {
        if (!Set.of("USD", "EUR").contains(currency)) {
            throw new IllegalArgumentException("unsupported currency: " + currency);
        }
    }

    /**
     * Exercise: compare loop vs stream implementation.
     * Use a loop when branching or debugging is clearer; use streams for straightforward transformations.
     */
    public static BigDecimal approvedTotalLoop(List<PaymentEvent> events, Map<String, BigDecimal> amountByOrderId) {
        BigDecimal total = BigDecimal.ZERO;
        for (PaymentEvent event : events) {
            if ("AUTHORIZED".equals(event.status())) {
                total = total.add(amountByOrderId.getOrDefault(event.orderId(), BigDecimal.ZERO));
            }
        }
        return total;
    }

    public static BigDecimal approvedTotalStream(List<PaymentEvent> events, Map<String, BigDecimal> amountByOrderId) {
        return events.stream()
                .filter(event -> "AUTHORIZED".equals(event.status()))
                .map(event -> amountByOrderId.getOrDefault(event.orderId(), BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Exercise: choose HashMap vs ConcurrentHashMap based on access pattern.
     * Local method state should usually use HashMap; shared mutable service state needs concurrency protection.
     */
    public static ConcurrentMap<String, String> sharedCache() {
        return new ConcurrentHashMap<>();
    }

    /**
     * Exercise: simple retry-aware helper.
     * Keeps retry policy small and visible; wrong for complex distributed failures where a library is safer.
     */
    public static <T> T retry(int maxAttempts, Supplier<T> operation) {
        RuntimeException lastFailure = null;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                return operation.get();
            } catch (RuntimeException ex) {
                lastFailure = ex;
            }
        }
        throw lastFailure;
    }

    /**
     * Exercise: immutable request/result model using records.
     * Records make API examples compact while preserving value-based equality for tests and maps.
     */
    public static PaymentResult decline(PaymentRequest request, String reason) {
        return new PaymentResult(request.orderId(), false, reason);
    }
}
