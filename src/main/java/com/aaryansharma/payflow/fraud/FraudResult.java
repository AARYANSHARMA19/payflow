package com.aaryansharma.payflow.fraud;

import java.util.List;

/**
 * Aggregated fraud outcome: total (capped) score, the decision derived from it,
 * and the reasons that contributed.
 */
public record FraudResult(int score, FraudDecision decision, List<String> reasons) {
}
