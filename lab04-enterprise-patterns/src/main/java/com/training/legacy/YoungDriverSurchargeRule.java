package com.training.legacy;

import java.math.BigDecimal;
import java.util.Optional;

public class YoungDriverSurchargeRule implements PremiumRule {
    private static final int YOUNG_DRIVER_AGE_THRESHOLD = 25;

    @Override
    public BigDecimal apply(BigDecimal amount, PremiumCalculator.Customer customer, PremiumCalculator.Policy policy) {
        if (policy == null || policy.policyType() != PremiumCalculator.PolicyType.AUTO) {
            return amount;
        }

        return Optional.ofNullable(customer)
                .map(PremiumCalculator.Customer::age)
                .filter(age -> age < YOUNG_DRIVER_AGE_THRESHOLD)
                .map(_ -> amount.multiply(BigDecimal.ONE.add(PricingConstants.YOUNG_DRIVER_SURCHARGE)))
                .orElse(amount);
    }
}
