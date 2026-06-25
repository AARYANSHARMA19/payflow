package com.aaryansharma.payflow.event;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Production event publisher. Publishes each payment event to a Kafka topic,
 * keyed by customer id so a customer's events stay ordered within a partition.
 */
@Component
@Profile("prod")
public class KafkaPaymentEventPublisher implements PaymentEventPublisher {

    private final KafkaTemplate<String, PaymentEvent> kafkaTemplate;
    private final String topic;

    public KafkaPaymentEventPublisher(
            KafkaTemplate<String, PaymentEvent> kafkaTemplate,
            @Value("${app.kafka.payment-events-topic:payment-events}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    @Override
    public void publish(PaymentEvent event) {
        kafkaTemplate.send(topic, event.customerId(), event);
    }
}
