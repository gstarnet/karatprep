package com.gstarnet.karatprep.spring.events;

public interface DomainEventPublisher {
    void publish(DomainEvent event);
}
