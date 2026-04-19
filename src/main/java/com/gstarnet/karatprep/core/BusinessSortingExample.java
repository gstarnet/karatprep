package com.gstarnet.karatprep.core;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.gstarnet.karatprep.karatstyle.PracticalExercises.Invoice;


public class BusinessSortingExample {

    

    public static void main(String[] args) {
    	
        /* 
         * Stream sort:
         * Creates a new sorted list instead of changing the original list.
         * The running time grows with the number of items,
         * multiplied by the number of sorting levels needed (O(n log n)).
         * Uses extra memory that grows with the list size (O(n)).
         *
        List<Invoice> invoices = List.of(
                new Invoice("inv-2", LocalDate.now().plusDays(3), new BigDecimal("50.00")),
                new Invoice("inv-1", LocalDate.now().plusDays(1), new BigDecimal("250.00")),
                new Invoice("inv-3", LocalDate.now().plusDays(1), new BigDecimal("25.00"))
        );

        invoices = invoices.stream()
                .sorted(Comparator.comparing(Invoice::dueDate)
                        .thenComparing(Invoice::amount))
                .toList();
        */

		/*
		 * Better alternative: in-place sort. Sorts the same list without creating
		 * another list. The running time grows with the number of items, multiplied by
		 * the number of sorting levels needed (O(n log n)). This is better than writing
		 * your own simple sorting logic, which is often O(n^2) and slower for larger
		 * lists. Uses less extra memory than the stream-based version.
		 */
        var invoices = new ArrayList<>(List.of(
                new Invoice("inv-2", LocalDate.now().plusDays(3), new BigDecimal("50.00")),
                new Invoice("inv-1", LocalDate.now().plusDays(1), new BigDecimal("250.00")),
                new Invoice("inv-3", LocalDate.now().plusDays(1), new BigDecimal("25.00"))
        ));

        invoices.sort(Comparator.comparing(Invoice::dueDate)
                .thenComparing(Invoice::amount));

        invoices.forEach(System.out::println);
        // if t null it will throw exception on to string call ..
        //invoices.forEach(t->{ System.out.println(t.toString());} );
        
    }
}
