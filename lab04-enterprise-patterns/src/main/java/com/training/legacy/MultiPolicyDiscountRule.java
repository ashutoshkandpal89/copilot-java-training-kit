package com.training.legacy;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Strategy that applies a multi-policy discount when the customer has more than one active policy.
 * Implemented as a record to leverage Java 17 compact class syntax while maintaining compatibility.
 */
public record MultiPolicyDiscountRule() implements PremiumRule {
    private static final int MULTI_POLICY_THRESHOLD = 1;

    @Override
    public BigDecimal apply(BigDecimal amount, PremiumCalculator.Customer customer, PremiumCalculator.Policy policy) {
        return Optional.ofNullable(customer)
                .map(PremiumCalculator.Customer::numberOfPolicies)
                .filter(count -> count > MULTI_POLICY_THRESHOLD)
                .map(_ -> amount.multiply(BigDecimal.ONE.subtract(PricingConstants.MULTI_POLICY_DISCOUNT)))
                .orElse(amount);
    }
}
