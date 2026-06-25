package com.aaryansharma.payflow.fraud;

import java.math.BigDecimal;

/**
 * Immutable input to the fraud rules. Keeping the rules dependent only on this
 * context (rather than on the database) makes them trivial to unit test.
 */
public record ScoringContext(
        BigDecimal amount,
        String currency,
        String country,
        long recentTransactionCount) {
}
