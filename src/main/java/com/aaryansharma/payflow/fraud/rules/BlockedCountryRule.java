package com.aaryansharma.payflow.fraud.rules;

import com.aaryansharma.payflow.fraud.FraudProperties;
import com.aaryansharma.payflow.fraud.FraudRule;
import com.aaryansharma.payflow.fraud.FraudSignal;
import com.aaryansharma.payflow.fraud.ScoringContext;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Optional;

/**
 * Raises a high-weight signal when the transaction originates from a
 * blocked country.
 */
@Component
public class BlockedCountryRule implements FraudRule {

    private static final int SCORE = 80;

    private final FraudProperties properties;

    public BlockedCountryRule(FraudProperties properties) {
        this.properties = properties;
    }

    @Override
    public Optional<FraudSignal> evaluate(ScoringContext context) {
        String country = context.country();
        if (country != null
                && properties.blockedCountries().contains(country.toUpperCase(Locale.ROOT))) {
            return Optional.of(new FraudSignal(SCORE, "Country " + country + " is blocked"));
        }
        return Optional.empty();
    }
}
