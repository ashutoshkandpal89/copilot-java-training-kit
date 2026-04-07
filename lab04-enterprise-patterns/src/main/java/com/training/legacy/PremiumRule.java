package com.training.legacy;

import java.math.BigDecimal;

/**
 * A rule that transforms a premium amount based on customer and policy.
 */
@FunctionalInterface
public interface PremiumRule {
    BigDecimal apply(BigDecimal amount, PremiumCalculator.Customer customer, PremiumCalculator.Policy policy);
}
