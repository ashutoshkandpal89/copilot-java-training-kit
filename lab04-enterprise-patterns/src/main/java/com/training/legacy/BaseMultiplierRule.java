package com.training.legacy;

import java.math.BigDecimal;
import java.util.Optional;

public class BaseMultiplierRule implements PremiumRule {
    @Override
    public BigDecimal apply(BigDecimal amount, PremiumCalculator.Customer customer, PremiumCalculator.Policy policy) {
        return Optional.ofNullable(policy)
                .map(p -> switch (p.policyType()) {
                    case AUTO -> amount.multiply(PricingConstants.AUTO_BASE_MULTIPLIER);
                    case HOME -> amount.multiply(PricingConstants.HOME_BASE_MULTIPLIER);
                    case LIFE -> amount.multiply(PricingConstants.LIFE_BASE_MULTIPLIER);
                })
                .orElse(amount);
    }
}
