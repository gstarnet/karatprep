package com.gstarnet.karatprep.spring.events;

import java.time.Instant;

public interface DomainEvent {
    String eventId();

    Instant occurredAt();
}
