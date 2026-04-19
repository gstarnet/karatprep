package com.gstarnet.karatprep.core;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.math.BigDecimal;

public class TryWithResourcesExample {

    public static void main(String[] args) throws IOException {
        String csv = "order-1,10.00\norder-2,20.00\n";
        System.out.println(totalCsvAmount(csv));
    }

    static BigDecimal totalCsvAmount(String csv) throws IOException {
        BigDecimal total = BigDecimal.ZERO;
        try (BufferedReader reader = new BufferedReader(new StringReader(csv))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                total = total.add(new BigDecimal(parts[1]));
            }
        }
        return total;
    }
}
