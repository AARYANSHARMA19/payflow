package com.aaryansharma.payflow.payment.dto;

import com.aaryansharma.payflow.fraud.FraudDecision;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Result returned to the caller after a payment is processed.
 */
public record PaymentResponse(
        UUID id,
        String customerId,
        BigDecimal amount,
        String currency,
        String country,
        FraudDecision status,
        int riskScore,
        List<String> riskReasons,
        Instant createdAt) {
}
