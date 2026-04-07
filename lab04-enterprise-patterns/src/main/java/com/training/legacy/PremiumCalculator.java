package com.training.legacy;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

/**
 * ============================================================
 * LAB 04: PremiumCalculator (Java 17 Modern Implementation)
 * ============================================================
 *
 * Modernized to use Java 17 features:
 * - Records for immutable data classes
 * - Optional for safe null handling
 * - List.of() for immutable collections
 * - Lambda expressions and functional programming
 * - Switch expressions for pattern matching
 *
 * Architecture:
 * - Applies the Strategy pattern
 * - Each calculation rule is a separate strategy implementation
 * - Rules are composed and applied in sequence
 *
 * See prompts.md for implementation details.
 * ============================================================
 */
public class PremiumCalculator {

    // Typed list of premium rules (strategy implementations)
    private final List<PremiumRule> premiumRules;

    // Strongly-typed policy types
    public enum PolicyType { AUTO, HOME, LIFE }

    public PremiumCalculator() {
        // Wire strategy implementations in a clear order: base multiplier, surcharges, then discounts
        this.premiumRules = List.of(
            new BaseMultiplierRule(),
            new YoungDriverSurchargeRule(),
            new HighRiskHomeSurchargeRule(),
            new LoyaltyDiscountRule(),
            new MultiPolicyDiscountRule()
        );
    }

    /**
     * Calculates the premium for a given customer and policy.
     * Applies all configured strategy rules in sequence using functional composition.
     */
    public BigDecimal calculate(Customer customer, Policy policy) {
        return Optional.ofNullable(policy)
                .filter(p -> p.basePremium() != null)
                .map(p -> premiumRules.stream()
                        .reduce(p.basePremium(),
                                (premium, rule) -> rule.apply(premium, customer, p),
                                (a, b) -> a)
                        .setScale(2, RoundingMode.HALF_UP))
                .orElse(BigDecimal.ZERO);
    }

    /**
     * Returns a structured premium breakdown using a record instead of raw types.
     */
    public PremiumBreakdown getPremiumBreakdown(Customer customer, Policy policy) {
        return Optional.ofNullable(customer)
                .filter(_ -> policy != null)
                .map(c -> new PremiumBreakdown(
                        policy.basePremium(),
                        policy.policyType(),
                        c.customerId(),
                        calculate(c, policy)))
                .orElse(null);
    }


    // ─── NESTED DATA CLASSES (using Java 17 records) ──────────────────────────

    /**
     * Immutable record for premium calculation breakdown.
     */
    public record PremiumBreakdown(BigDecimal basePremium, PolicyType policyType, 
                                   String customerId, BigDecimal finalPremium) {
    }

    public static record Customer(String customerId, Integer age, String riskZone,
                                  Integer yearsAsCustomer, Integer numberOfPolicies) {
    }

    public static record Policy(String policyId, PolicyType policyType, BigDecimal basePremium) {
    }
}
