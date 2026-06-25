package com.aaryansharma.payflow.event;

/**
 * Abstraction over event publishing so the domain logic does not depend on a
 * specific broker. Backed by an in-memory implementation by default and by
 * Kafka under the {@code prod} profile.
 */
public interface PaymentEventPublisher {

    void publish(PaymentEvent event);
}
