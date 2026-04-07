package com.training.dto;

import jakarta.validation.constraints.*;
import com.training.model.PolicyType;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO for creating a new policy.
 * Contains only the fields that clients should provide when creating a policy.
 */
public class CreatePolicyRequest {
    
    /**
     * Customer identifier.
     */
    @NotBlank(message = "customerId cannot be blank")
    @Size(max = 50, message = "customerId must not exceed 50 characters")
    private String customerId;
    
    /**
     * Policy type (AUTO, HOME, LIFE).
     */
    @NotNull(message = "policyType cannot be null")
    private PolicyType policyType;
    
    /**
     * Premium amount, must be positive.
     */
    @NotNull(message = "premium cannot be null")
    @DecimalMin(value = "0.01", message = "premium must be greater than 0")
    private BigDecimal premium;
    
    /**
     * Policy start date.
     */
    @NotNull(message = "startDate cannot be null")
    private LocalDate startDate;
    
    /**
     * Policy end date.
     */
    @NotNull(message = "endDate cannot be null")
    private LocalDate endDate;
    
    /**
     * Default constructor.
     */
    public CreatePolicyRequest() {
    }
    
    /**
     * Constructor with all fields.
     * @param customerId the customer ID
     * @param policyType the policy type
     * @param premium the premium amount
     * @param startDate the start date
     * @param endDate the end date
     */
    public CreatePolicyRequest(String customerId, PolicyType policyType, BigDecimal premium, 
                               LocalDate startDate, LocalDate endDate) {
        this.customerId = customerId;
        this.policyType = policyType;
        this.premium = premium;
        this.startDate = startDate;
        this.endDate = endDate;
    }
    
    // Getters and Setters
    
    /**
     * Gets the customer ID.
     * @return the customer ID
     */
    public String getCustomerId() {
        return customerId;
    }
    
    /**
     * Sets the customer ID.
     * @param customerId the customer ID to set
     */
    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }
    
    /**
     * Gets the policy type.
     * @return the policy type
     */
    public PolicyType getPolicyType() {
        return policyType;
    }
    
    /**
     * Sets the policy type.
     * @param policyType the policy type to set
     */
    public void setPolicyType(PolicyType policyType) {
        this.policyType = policyType;
    }
    
    /**
     * Gets the premium amount.
     * @return the premium amount
     */
    public BigDecimal getPremium() {
        return premium;
    }
    
    /**
     * Sets the premium amount.
     * @param premium the premium amount to set
     */
    public void setPremium(BigDecimal premium) {
        this.premium = premium;
    }
    
    /**
     * Gets the start date.
     * @return the start date
     */
    public LocalDate getStartDate() {
        return startDate;
    }
    
    /**
     * Sets the start date.
     * @param startDate the start date to set
     */
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }
    
    /**
     * Gets the end date.
     * @return the end date
     */
    public LocalDate getEndDate() {
        return endDate;
    }
    
    /**
     * Sets the end date.
     * @param endDate the end date to set
     */
    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
}
