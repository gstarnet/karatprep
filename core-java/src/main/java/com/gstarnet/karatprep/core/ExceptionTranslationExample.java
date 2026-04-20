package com.gstarnet.karatprep.core;

public class ExceptionTranslationExample {

    static final class GatewayTimeoutException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        GatewayTimeoutException(String message) {
            super(message);
        }
    }

    static final class PaymentAuthorizationException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        PaymentAuthorizationException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    public static void main(String[] args) {
        try {
            authorize();
        } catch (PaymentAuthorizationException ex) {
            System.out.println(ex.getMessage());
        }
    }

    static void authorize() {
        try {
            callGateway();
        } catch (GatewayTimeoutException ex) {
            throw new PaymentAuthorizationException("Payment gateway did not respond in time", ex);
        }
    }

    private static void callGateway() {
        throw new GatewayTimeoutException("socket timeout");
    }
}
