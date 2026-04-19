package com.gstarnet.karatprep.spring.events;

import com.gstarnet.karatprep.spring.payment.PaymentAuthorizedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class LoggingPaymentEventListener {

    private static final Logger log = LoggerFactory.getLogger(LoggingPaymentEventListener.class);

    @EventListener
    void onPaymentAuthorized(PaymentAuthorizedEvent event) {
        log.info("Payment authorized eventId={} paymentId={} orderId={}",
                event.eventId(), event.paymentId(), event.orderId());
    }
}
