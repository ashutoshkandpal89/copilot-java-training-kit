package com.training.legacy;

import java.math.BigDecimal;

/**
 * Shared pricing constants for multipliers and surcharges.
 */
public final class PricingConstants {
    private PricingConstants() {}

    public static final BigDecimal AUTO_BASE_MULTIPLIER = new BigDecimal("1.20");
    public static final BigDecimal HOME_BASE_MULTIPLIER = new BigDecimal("1.10");
    public static final BigDecimal LIFE_BASE_MULTIPLIER = new BigDecimal("1.35");
    public static final BigDecimal YOUNG_DRIVER_SURCHARGE = new BigDecimal("0.25");
    public static final BigDecimal HIGH_RISK_SURCHARGE = new BigDecimal("0.40");
    public static final BigDecimal LOYALTY_DISCOUNT = new BigDecimal("0.05");
    public static final BigDecimal MULTI_POLICY_DISCOUNT = new BigDecimal("0.08");
}
