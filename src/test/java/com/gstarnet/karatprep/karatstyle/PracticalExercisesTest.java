package com.gstarnet.karatprep.karatstyle;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static com.gstarnet.karatprep.karatstyle.PracticalExercises.BusinessKey;
import static com.gstarnet.karatprep.karatstyle.PracticalExercises.CustomerProfile;
import static com.gstarnet.karatprep.karatstyle.PracticalExercises.Invoice;
import static com.gstarnet.karatprep.karatstyle.PracticalExercises.LookupResult;
import static com.gstarnet.karatprep.karatstyle.PracticalExercises.PaymentEvent;
import static com.gstarnet.karatprep.karatstyle.PracticalExercises.PaymentRequest;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PracticalExercisesTest {

    @Test
    void deduplicatesOrderIds() {
        assertThat(PracticalExercises.deduplicateOrderIds(List.of("o1", "o2", "o1")))
                .containsExactly("o1", "o2");
    }

    @Test
    void groupsEventsByOrder() {
        Map<String, List<PaymentEvent>> grouped = PracticalExercises.groupPaymentEventsByOrder(List.of(
                new PaymentEvent("e1", "o1", "AUTHORIZED"),
                new PaymentEvent("e2", "o1", "CAPTURED"),
                new PaymentEvent("e3", "o2", "DECLINED")));

        assertThat(grouped.get("o1")).hasSize(2);
    }

    @Test
    void countsStatuses() {
        assertThat(PracticalExercises.countStatuses(List.of(
                new PaymentEvent("e1", "o1", "AUTHORIZED"),
                new PaymentEvent("e2", "o2", "AUTHORIZED"),
                new PaymentEvent("e3", "o3", "DECLINED"))))
                .containsEntry("AUTHORIZED", 2L)
                .containsEntry("DECLINED", 1L);
    }

    @Test
    void findsMissingCustomerIds() {
        assertThat(PracticalExercises.missingCustomerIds(
                List.of("c1", "c2"),
                List.of(new CustomerProfile("c1", "c1@example.com"))))
                .containsExactly("c2");
    }

    @Test
    void mergesResultSets() {
        assertThat(PracticalExercises.mergeResultSets(
                List.of(new LookupResult("o1", "order")),
                List.of(new LookupResult("o1", "payment"), new LookupResult("o2", "payment"))))
                .containsEntry("o1", "order|payment")
                .containsEntry("o2", "payment");
    }

    @Test
    void sortsInvoices() {
        Invoice later = new Invoice("later", LocalDate.of(2026, 1, 2), new BigDecimal("5.00"));
        Invoice firstByAmount = new Invoice("first", LocalDate.of(2026, 1, 1), new BigDecimal("1.00"));
        Invoice secondByAmount = new Invoice("second", LocalDate.of(2026, 1, 1), new BigDecimal("2.00"));

        assertThat(PracticalExercises.sortInvoices(List.of(later, secondByAmount, firstByAmount)))
                .containsExactly(firstByAmount, secondByAmount, later);
    }

    @Test
    void validatesUniqueBusinessKeys() {
        assertThatThrownBy(() -> PracticalExercises.validateUniqueBusinessKeys(List.of(
                new BusinessKey("m1", "o1"),
                new BusinessKey("m1", "o1"))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Duplicate business key");
    }

    @Test
    void processesRetrySafely() {
        Map<String, String> processed = new HashMap<>();
        AtomicInteger calls = new AtomicInteger();

        PracticalExercises.ProcessingResult first = PracticalExercises.retrySafeProcess(processed, "idem", () -> {
            calls.incrementAndGet();
            return "payment-1";
        });
        PracticalExercises.ProcessingResult second = PracticalExercises.retrySafeProcess(processed, "idem", () -> {
            calls.incrementAndGet();
            return "payment-2";
        });

        assertThat(first.replayed()).isFalse();
        assertThat(second.replayed()).isTrue();
        assertThat(second.value()).isEqualTo("payment-1");
        assertThat(calls).hasValue(1);
    }

    @Test
    void detectsDuplicateEvents() {
        assertThat(PracticalExercises.duplicateEventIds(List.of(
                new PaymentEvent("e1", "o1", "AUTHORIZED"),
                new PaymentEvent("e1", "o1", "AUTHORIZED"))))
                .isEqualTo(Set.of("e1"));
    }

    @Test
    void buildsCustomerLookupMap() {
        Map<String, CustomerProfile> byId = PracticalExercises.customerLookupMap(List.of(
                new CustomerProfile("c1", "c1@example.com")));

        assertThat(byId.get("c1").email()).isEqualTo("c1@example.com");
    }

    @Test
    void authorizesSimplePayment() {
        assertThat(PracticalExercises.authorizeSimplePayment(
                new PaymentRequest("o1", "c1", new BigDecimal("10.00"), "USD")).accepted())
                .isTrue();
    }

    @Test
    void loopAndStreamTotalsMatch() {
        List<PaymentEvent> events = List.of(
                new PaymentEvent("e1", "o1", "AUTHORIZED"),
                new PaymentEvent("e2", "o2", "DECLINED"));
        Map<String, BigDecimal> amounts = Map.of("o1", new BigDecimal("10.00"), "o2", new BigDecimal("5.00"));

        assertThat(PracticalExercises.approvedTotalLoop(events, amounts))
                .isEqualByComparingTo(PracticalExercises.approvedTotalStream(events, amounts));
    }

    @Test
    void createsSharedConcurrentCache() {
        assertThat(PracticalExercises.sharedCache()).isEmpty();
    }

    @Test
    void retriesUntilSuccess() {
        AtomicInteger attempts = new AtomicInteger();

        String result = PracticalExercises.retry(3, () -> {
            if (attempts.incrementAndGet() < 2) {
                throw new IllegalStateException("temporary");
            }
            return "ok";
        });

        assertThat(result).isEqualTo("ok");
        assertThat(attempts).hasValue(2);
    }

    @Test
    void returnsImmutableDeclineResult() {
        assertThat(PracticalExercises.decline(
                new PaymentRequest("o1", "c1", new BigDecimal("10.00"), "USD"), "fraud check").accepted())
                .isFalse();
    }
}
