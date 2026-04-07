package com.training.legacy;

import java.math.BigDecimal;
import java.util.Optional;

public class LoyaltyDiscountRule implements PremiumRule {
    private static final int LOYALTY_THRESHOLD_YEARS = 3;

    @Override
    public BigDecimal apply(BigDecimal amount, PremiumCalculator.Customer customer, PremiumCalculator.Policy policy) {
        return Optional.ofNullable(customer)
                .map(PremiumCalculator.Customer::yearsAsCustomer)
                .filter(years -> years >= LOYALTY_THRESHOLD_YEARS)
                .map(_ -> amount.multiply(BigDecimal.ONE.subtract(PricingConstants.LOYALTY_DISCOUNT)))
                .orElse(amount);
    }
}
