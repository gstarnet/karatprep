package com.gstarnet.karatprep.core;

import java.math.BigDecimal;
import java.util.List;

public class LoopsVsStreamsExample {

    record Payment(String id, String status, BigDecimal amount) {}

    public static void main(String[] args) {
        List<Payment> payments = List.of(
                new Payment("p1", "APPROVED", new BigDecimal("10.00")),
                new Payment("p2", "DECLINED", new BigDecimal("15.00")),
                new Payment("p3", "APPROVED", new BigDecimal("20.00")));

        System.out.println(totalApprovedLoop(payments));
        System.out.println(totalApprovedStream(payments));
    }

    static BigDecimal totalApprovedLoop(List<Payment> payments) {
        BigDecimal total = BigDecimal.ZERO;
        for (Payment payment : payments) {
            if ("APPROVED".equals(payment.status())) {
                total = total.add(payment.amount());
            }
        }
        return total;
    }

    static BigDecimal totalApprovedStream(List<Payment> payments) {
        return payments.stream()
                .filter(payment -> "APPROVED".equals(payment.status()))
                .map(Payment::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
