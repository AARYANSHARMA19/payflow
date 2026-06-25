package com.aaryansharma.payflow.event;

import com.aaryansharma.payflow.fraud.FraudDecision;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Domain event emitted whenever a payment is processed. Downstream consumers
 * (ledger, notifications, analytics) react to these.
 */
public record PaymentEvent(
        UUID paymentId,
        String customerId,
        BigDecimal amount,
        String currency,
        FraudDecision status,
        int riskScore,
        Instant occurredAt) {
}
