package com.aaryansharma.payflow.fraud;

import com.aaryansharma.payflow.fraud.rules.AmountThresholdRule;
import com.aaryansharma.payflow.fraud.rules.BlockedCountryRule;
import com.aaryansharma.payflow.fraud.rules.VelocityRule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class FraudScoringServiceTest {

    private FraudScoringService service;

    @BeforeEach
    void setUp() {
        FraudProperties props = new FraudProperties(
                new BigDecimal("5000.00"), 5, 5, List.of("XX", "ZZ"), 50, 80);
        service = new FraudScoringService(
                List.of(new AmountThresholdRule(props),
                        new VelocityRule(props),
                        new BlockedCountryRule(props)),
                props);
    }

    @Test
    void approvesLowRiskTransaction() {
        var result = service.score(new ScoringContext(new BigDecimal("100.00"), "EUR", "HU", 0));

        assertThat(result.score()).isZero();
        assertThat(result.decision()).isEqualTo(FraudDecision.APPROVE);
        assertThat(result.reasons()).isEmpty();
    }

    @Test
    void largeAmountAloneStaysBelowReviewThreshold() {
        var result = service.score(new ScoringContext(new BigDecimal("6000.00"), "EUR", "HU", 0));

        assertThat(result.score()).isEqualTo(40);
        assertThat(result.decision()).isEqualTo(FraudDecision.APPROVE);
    }

    @Test
    void highVelocityTriggersReview() {
        var result = service.score(new ScoringContext(new BigDecimal("10.00"), "EUR", "HU", 5));

        assertThat(result.score()).isEqualTo(50);
        assertThat(result.decision()).isEqualTo(FraudDecision.REVIEW);
    }

    @Test
    void blockedCountryIsDeclined() {
        var result = service.score(new ScoringContext(new BigDecimal("10.00"), "EUR", "XX", 0));

        assertThat(result.score()).isEqualTo(80);
        assertThat(result.decision()).isEqualTo(FraudDecision.DECLINE);
    }

    @Test
    void combinesSignalsAndCapsScoreAtHundred() {
        // amount(40) + velocity(50) + blocked(80) = 170, capped to 100 -> DECLINE
        var result = service.score(new ScoringContext(new BigDecimal("9000.00"), "EUR", "ZZ", 10));

        assertThat(result.score()).isEqualTo(100);
        assertThat(result.decision()).isEqualTo(FraudDecision.DECLINE);
        assertThat(result.reasons()).hasSize(3);
    }
}
