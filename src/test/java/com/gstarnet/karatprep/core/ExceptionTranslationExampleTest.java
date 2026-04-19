package com.gstarnet.karatprep.core;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ExceptionTranslationExampleTest {

    @Test
    void translatesLowLevelGatewayException() {
        assertThatThrownBy(ExceptionTranslationExample::authorize)
                .isInstanceOf(ExceptionTranslationExample.PaymentAuthorizationException.class)
                .hasMessage("Payment gateway did not respond in time")
                .hasCauseInstanceOf(ExceptionTranslationExample.GatewayTimeoutException.class);
    }
}
