package com.aaryansharma.payflow.fraud;

/**
 * A single risk signal raised by a {@link FraudRule}: a score contribution
 * and a human-readable reason.
 */
public record FraudSignal(int score, String reason) {
}
