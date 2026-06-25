package com.aaryansharma.payflow.fraud

import com.aaryansharma.payflow.fraud.rules.AmountThresholdRule
import com.aaryansharma.payflow.fraud.rules.BlockedCountryRule
import com.aaryansharma.payflow.fraud.rules.VelocityRule
import spock.lang.Specification
import spock.lang.Unroll

/**
 * Spock specification covering the fraud decision matrix in a data-driven style.
 */
class FraudRulesSpec extends Specification {

    def props = new FraudProperties(new BigDecimal("5000.00"), 5, 5, ["XX", "ZZ"], 50, 80)
    def service = new FraudScoringService(
            [new AmountThresholdRule(props), new VelocityRule(props), new BlockedCountryRule(props)],
            props)

    @Unroll
    def "amount #amount in #country with velocity #velocity is decided #expectedDecision"() {
        given:
        def context = new ScoringContext(amount, "EUR", country, velocity)

        when:
        def result = service.score(context)

        then:
        result.decision() == expectedDecision

        where:
        amount                    | country | velocity || expectedDecision
        new BigDecimal("100.00")  | "HU"    | 0        || FraudDecision.APPROVE
        new BigDecimal("6000.00") | "HU"    | 0        || FraudDecision.APPROVE
        new BigDecimal("10.00")   | "HU"    | 5        || FraudDecision.REVIEW
        new BigDecimal("10.00")   | "XX"    | 0        || FraudDecision.DECLINE
        new BigDecimal("9000.00") | "ZZ"    | 10       || FraudDecision.DECLINE
    }
}
