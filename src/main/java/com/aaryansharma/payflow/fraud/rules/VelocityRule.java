package com.aaryansharma.payflow.fraud.rules;

import com.aaryansharma.payflow.fraud.FraudProperties;
import com.aaryansharma.payflow.fraud.FraudRule;
import com.aaryansharma.payflow.fraud.FraudSignal;
import com.aaryansharma.payflow.fraud.ScoringContext;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Raises a signal when a customer has made too many recent transactions
 * within the configured velocity window.
 */
@Component
public class VelocityRule implements FraudRule {

    private static final int SCORE = 50;

    private final FraudProperties properties;

    public VelocityRule(FraudProperties properties) {
        this.properties = properties;
    }

    @Override
    public Optional<FraudSignal> evaluate(ScoringContext context) {
        if (context.recentTransactionCount() >= properties.velocityThreshold()) {
            return Optional.of(new FraudSignal(SCORE,
                    "High velocity: %d recent transactions"
                            .formatted(context.recentTransactionCount())));
        }
        return Optional.empty();
    }
}
