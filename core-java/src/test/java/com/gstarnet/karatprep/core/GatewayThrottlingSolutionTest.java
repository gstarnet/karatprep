package com.gstarnet.karatprep.core;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;

class GatewayThrottlingSolutionTest {

    private static final String OK = "{status: 200, message: OK}";
    private static final String TOO_MANY = "{status: 429, message: Too many requests}";

    @Test
    void throttlesDomainsByAcceptedRequestsInFiveAndThirtySecondWindows() {
        List<String> requests = List.of(
                "www.abc.com",
                "www.hd.com",
                "www.abc.com",
                "www.pqr.com",
                "www.abc.com",
                "www.pqr.com",
                "www.pqr.com"
        );

        assertThat(GatewayThrottlingSolution.Result.getDomainRequestStatus(requests))
                .containsExactly(OK, OK, OK, OK, TOO_MANY, OK, TOO_MANY);
    }

    @Test
    void handlesRandomlyAllocatedRequestsForAtLeastFourDomains() {
        List<String> requests = new ArrayList<>();
        Map<String, Integer> expectedCounts = Map.of(
                "www.hr.com", 10,
                "www.api.com", 13,
                "www.shop.com", 16,
                "www.news.com", 19
        );

        expectedCounts.forEach((domain, count) -> {
            for (int i = 0; i < count; i++) {
                requests.add(domain);
            }
        });

        Collections.shuffle(requests, new Random(42));

        assertThat(GatewayThrottlingSolution.Result.getDomainRequestStatus(requests))
                .containsExactlyElementsOf(expectedStatusesByScanningAcceptedHistory(requests));

        assertThat(requests).hasSize(58);
        expectedCounts.forEach((domain, count) ->
                assertThat(Collections.frequency(requests, domain)).isBetween(10, 20).isEqualTo(count));
    }

    private static List<String> expectedStatusesByScanningAcceptedHistory(List<String> requests) {
        List<String> expected = new ArrayList<>();
        Map<String, List<Integer>> acceptedTimesByDomain = new HashMap<>();

        for (int t = 0; t < requests.size(); t++) {
            String domain = requests.get(t);
            int currentTime = t;
            List<Integer> acceptedTimes = acceptedTimesByDomain.computeIfAbsent(domain, key -> new ArrayList<>());

            long acceptedInLastFiveSeconds = acceptedTimes.stream()
                    .filter(time -> time >= currentTime - 4)
                    .count();
            long acceptedInLastThirtySeconds = acceptedTimes.stream()
                    .filter(time -> time >= currentTime - 29)
                    .count();

            if (acceptedInLastFiveSeconds >= 2 || acceptedInLastThirtySeconds >= 5) {
                expected.add(TOO_MANY);
            } else {
                acceptedTimes.add(t);
                expected.add(OK);
            }
        }

        return expected;
    }
}
