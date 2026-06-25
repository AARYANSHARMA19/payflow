package com.aaryansharma.payflow.fraud.rules;

import com.aaryansharma.payflow.fraud.FraudProperties;
import com.aaryansharma.payflow.fraud.FraudRule;
import com.aaryansharma.payflow.fraud.FraudSignal;
import com.aaryansharma.payflow.fraud.ScoringContext;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Raises a signal when the transaction amount exceeds the configured threshold.
 */
@Component
public class AmountThresholdRule implements FraudRule {

    private static final int SCORE = 40;

    private final FraudProperties properties;

    public AmountThresholdRule(FraudProperties properties) {
        this.properties = properties;
    }

    @Override
    public Optional<FraudSignal> evaluate(ScoringContext context) {
        if (context.amount().compareTo(properties.amountThreshold()) > 0) {
            return Optional.of(new FraudSignal(SCORE,
                    "Amount %.2f exceeds threshold %.2f"
                            .formatted(context.amount(), properties.amountThreshold())));
        }
        return Optional.empty();
    }
}
