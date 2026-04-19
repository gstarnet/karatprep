package com.gstarnet.karatprep.core;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class EqualsHashCodeCorrectnessExample {

    static final class BusinessKey {
        private final String merchantId;
        private final String externalOrderId;

        BusinessKey(String merchantId, String externalOrderId) {
            this.merchantId = merchantId;
            this.externalOrderId = externalOrderId;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof BusinessKey that)) {
                return false;
            }
            return Objects.equals(merchantId, that.merchantId)
                    && Objects.equals(externalOrderId, that.externalOrderId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(merchantId, externalOrderId);
        }
    }

    public static void main(String[] args) {
        Set<BusinessKey> processed = new HashSet<>();
        processed.add(new BusinessKey("merchant-1", "order-9"));
        processed.add(new BusinessKey("merchant-1", "order-9"));
        System.out.println("Unique keys: " + processed.size());
    }
}
