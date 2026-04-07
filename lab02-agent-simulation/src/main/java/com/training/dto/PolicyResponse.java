package com.training.dto;

import com.training.model.Policy;
import com.training.model.PolicyStatus;
import com.training.model.PolicyType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO representing a policy in API responses.
 * Contains all policy information for client consumption.
 */
public class PolicyResponse {
    
    /**
     * Unique policy identifier.
     */
    private Long policyId;
    
    /**
     * Customer identifier.
     */
    private String customerId;
    
    /**
     * Policy type.
     */
    private PolicyType policyType;
    
    /**
     * Premium amount.
     */
    private BigDecimal premium;
    
    /**
     * Current status of the policy.
     */
    private PolicyStatus status;
    
    /**
     * Policy start date.
     */
    private LocalDate startDate;
    
    /**
     * Policy end date.
     */
    private LocalDate endDate;
    
    /**
     * Creation timestamp.
     */
    private LocalDateTime createdAt;
    
    /**
     * Last update timestamp.
     */
    private LocalDateTime updatedAt;
    
    /**
     * Default constructor.
     */
    public PolicyResponse() {
    }
    
    /**
     * Constructor from a Policy entity.
     * @param policy the policy entity to convert
     */
    public PolicyResponse(Policy policy) {
        if (policy != null) {
            this.policyId = policy.getPolicyId();
            this.customerId = policy.getCustomerId();
            this.policyType = policy.getPolicyType();
            this.premium = policy.getPremium();
            this.status = policy.getStatus();
            this.startDate = policy.getStartDate();
            this.endDate = policy.getEndDate();
            this.createdAt = policy.getCreatedAt();
            this.updatedAt = policy.getUpdatedAt();
        }
    }
    
    // Getters and Setters
    
    /**
     * Gets the policy ID.
     * @return the policy ID
     */
    public Long getPolicyId() {
        return policyId;
    }
    
    /**
     * Sets the policy ID.
     * @param policyId the policy ID to set
     */
    public void setPolicyId(Long policyId) {
        this.policyId = policyId;
    }
    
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
     * Gets the policy status.
     * @return the policy status
     */
    public PolicyStatus getStatus() {
        return status;
    }
    
    /**
     * Sets the policy status.
     * @param status the policy status to set
     */
    public void setStatus(PolicyStatus status) {
        this.status = status;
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
    
    /**
     * Gets the creation timestamp.
     * @return the creation timestamp
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    /**
     * Sets the creation timestamp.
     * @param createdAt the creation timestamp to set
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    /**
     * Gets the update timestamp.
     * @return the update timestamp
     */
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    /**
     * Sets the update timestamp.
     * @param updatedAt the update timestamp to set
     */
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
