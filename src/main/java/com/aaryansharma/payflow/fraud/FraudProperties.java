package com.aaryansharma.payflow.fraud;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;
import java.util.List;

/**
 * Tunable fraud thresholds, bound from the {@code app.fraud} prefix.
 */
@ConfigurationProperties(prefix = "app.fraud")
public record FraudProperties(
        BigDecimal amountThreshold,
        int velocityWindowMinutes,
        int velocityThreshold,
        List<String> blockedCountries,
        int reviewScore,
        int declineScore) {
}
