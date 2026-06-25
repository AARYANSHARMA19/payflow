package com.aaryansharma.payflow.fraud;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Runs every registered {@link FraudRule}, sums their score contributions
 * (capped at 100), and maps the total to an {@link FraudDecision} using the
 * configured review/decline thresholds.
 */
@Service
public class FraudScoringService {

    private final List<FraudRule> rules;
    private final FraudProperties properties;

    public FraudScoringService(List<FraudRule> rules, FraudProperties properties) {
        this.rules = rules;
        this.properties = properties;
    }

    public FraudResult score(ScoringContext context) {
        int total = 0;
        List<String> reasons = new ArrayList<>();

        for (FraudRule rule : rules) {
            var signal = rule.evaluate(context);
            if (signal.isPresent()) {
                total += signal.get().score();
                reasons.add(signal.get().reason());
            }
        }

        int capped = Math.min(total, 100);
        FraudDecision decision = decide(capped);
        return new FraudResult(capped, decision, reasons);
    }

    private FraudDecision decide(int score) {
        if (score >= properties.declineScore()) {
            return FraudDecision.DECLINE;
        }
        if (score >= properties.reviewScore()) {
            return FraudDecision.REVIEW;
        }
        return FraudDecision.APPROVE;
    }
}
