package com.training.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Policy entity representing an insurance policy.
 * Manages customer insurance policies with validation on creation and updates.
 */
@Entity
@Table(name = "policies")
public class Policy {
    
    /**
     * Unique policy identifier, auto-generated.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long policyId;
    
    /**
     * Customer identifier, max 50 characters.
     */
    @NotBlank(message = "customerId cannot be blank")
    @Size(max = 50, message = "customerId must not exceed 50 characters")
    @Column(nullable = false, length = 50)
    private String customerId;
    
    /**
     * Type of insurance policy (AUTO, HOME, LIFE).
     */
    @NotNull(message = "policyType cannot be null")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PolicyType policyType;
    
    /**
     * Premium amount, must be positive.
     */
    @NotNull(message = "premium cannot be null")
    @DecimalMin(value = "0.01", message = "premium must be greater than 0")
    @Column(nullable = false)
    private BigDecimal premium;
    
    /**
     * Current status of the policy (defaults to ACTIVE).
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PolicyStatus status = PolicyStatus.ACTIVE;
    
    /**
     * Policy start date, required.
     */
    @NotNull(message = "startDate cannot be null")
    @Column(nullable = false)
    private LocalDate startDate;
    
    /**
     * Policy end date, must be after startDate.
     */
    @NotNull(message = "endDate cannot be null")
    @Column(nullable = false)
    private LocalDate endDate;
    
    /**
     * Timestamp when the policy was created.
     */
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    /**
     * Timestamp when the policy was last updated.
     */
    @Column()
    private LocalDateTime updatedAt;
    
    /**
     * JPA lifecycle callback to set createdAt on entity creation.
     */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    /**
     * JPA lifecycle callback to update updatedAt on entity update.
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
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
     * Sets the customer ID with trimming.
     * @param customerId the customer ID to set
     */
    public void setCustomerId(String customerId) {
        this.customerId = customerId != null ? customerId.trim() : null;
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
