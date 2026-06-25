package com.aaryansharma.payflow.fraud;

import java.util.Optional;

/**
 * A pluggable fraud rule. Implementations inspect the {@link ScoringContext}
 * and optionally raise a {@link FraudSignal}. New rules can be added simply by
 * registering another Spring bean implementing this interface.
 */
public interface FraudRule {

    Optional<FraudSignal> evaluate(ScoringContext context);
}
