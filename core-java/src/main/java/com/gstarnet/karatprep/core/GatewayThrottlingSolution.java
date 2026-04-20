package com.gstarnet.karatprep.core;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class GatewayThrottlingSolution {

    public static void main(String[] args) throws IOException {
        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(System.in));
        BufferedWriter bufferedWriter = new BufferedWriter(new FileWriter(System.getenv("OUTPUT_PATH")));

        int requestsCount = Integer.parseInt(bufferedReader.readLine().trim());
        List<String> requests = new ArrayList<>();

        for (int i = 0; i < requestsCount; i++) {
            requests.add(bufferedReader.readLine());
        }

        List<String> result = Result.getDomainRequestStatus(requests);

        bufferedWriter.write(result.stream().collect(Collectors.joining("\n")) + "\n");

        bufferedReader.close();
        bufferedWriter.close();
    }

    public static class Result {
        private static final String OK = "{status: 200, message: OK}";
        private static final String TOO_MANY = "{status: 429, message: Too many requests}";

        public static List<String> getDomainRequestStatus(List<String> requests) {
            List<String> result = new ArrayList<>();

            /*
             * Queue variation:
             *
             * Map<String, Queue<Integer>> last5Sec = new HashMap<>();
             * Map<String, Queue<Integer>> last30Sec = new HashMap<>();
             *
             * Queue<Integer> q5 = last5Sec.computeIfAbsent(domain, key -> new ArrayDeque<>());
             * Queue<Integer> q30 = last30Sec.computeIfAbsent(domain, key -> new ArrayDeque<>());
             *
             * while (!q5.isEmpty() && q5.peek() <= t - 5) q5.poll();
             * while (!q30.isEmpty() && q30.peek() <= t - 30) q30.poll();
             *
             * q5.add(t);
             * q30.add(t);
             *
             * Deque reads a little cleaner here because peekFirst/pollFirst/addLast
             * make the direction explicit: read/remove old timestamps from the front,
             * then add the accepted timestamp to the back.
             */
            Map<String, Deque<Integer>> last5Sec = new HashMap<>();
            Map<String, Deque<Integer>> last30Sec = new HashMap<>();

            for (int t = 0; t < requests.size(); t++) {
                String domain = requests.get(t);
                Deque<Integer> q5 = last5Sec.computeIfAbsent(domain, key -> new ArrayDeque<>());
                Deque<Integer> q30 = last30Sec.computeIfAbsent(domain, key -> new ArrayDeque<>());

                while (!q5.isEmpty() && q5.peekFirst() <= t - 5) {
                    q5.pollFirst();
                }
                while (!q30.isEmpty() && q30.peekFirst() <= t - 30) {
                    q30.pollFirst();
                }

                if (q5.size() >= 2 || q30.size() >= 5) {
                    result.add(TOO_MANY);
                } else {
                    q5.addLast(t);
                    q30.addLast(t);
                    result.add(OK);
                }
            }

            return result;
        }
    }
}
