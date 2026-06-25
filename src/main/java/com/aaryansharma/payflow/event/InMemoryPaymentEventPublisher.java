package com.aaryansharma.payflow.event;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Default event publisher used outside production. Records published events in
 * memory so the application runs with zero external dependencies and tests can
 * assert on what was published.
 */
@Component
@Profile("!prod")
public class InMemoryPaymentEventPublisher implements PaymentEventPublisher {

    private final List<PaymentEvent> published = new CopyOnWriteArrayList<>();

    @Override
    public void publish(PaymentEvent event) {
        published.add(event);
    }

    public List<PaymentEvent> getPublished() {
        return List.copyOf(published);
    }
}
