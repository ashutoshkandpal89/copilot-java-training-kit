package com.training.legacy;

import java.math.BigDecimal;
import java.util.Optional;

public class HighRiskHomeSurchargeRule implements PremiumRule {
    private static final String HIGH_RISK_ZONE = "HIGH";

    @Override
    public BigDecimal apply(BigDecimal amount, PremiumCalculator.Customer customer, PremiumCalculator.Policy policy) {
        if (policy == null || policy.policyType() != PremiumCalculator.PolicyType.HOME) {
            return amount;
        }

        return Optional.ofNullable(customer)
                .map(PremiumCalculator.Customer::riskZone)
                .filter(zone -> HIGH_RISK_ZONE.equals(zone))
                .map(_ -> amount.multiply(BigDecimal.ONE.add(PricingConstants.HIGH_RISK_SURCHARGE)))
                .orElse(amount);
    }
}
