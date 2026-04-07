package com.training.claims;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * DTO for incoming claim submissions.
 */
public class ClaimRequest {

    @NotBlank
    @Size(min = 5, max = 20)
    private String policyNumber;

    @NotNull
    private ClaimType claimType;

    @NotBlank
    @Size(min = 10, max = 1000)
    private String description;

    @NotNull
    @PastOrPresent
    private LocalDate incidentDate;

    @NotNull
    @Positive
    private BigDecimal claimAmount;

    private List<String> supportingDocuments;

    // Getters and setters
    public String getPolicyNumber() { return policyNumber; }
    public void setPolicyNumber(String policyNumber) { this.policyNumber = policyNumber; }
    public ClaimType getClaimType() { return claimType; }
    public void setClaimType(ClaimType claimType) { this.claimType = claimType; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDate getIncidentDate() { return incidentDate; }
    public void setIncidentDate(LocalDate incidentDate) { this.incidentDate = incidentDate; }
    public BigDecimal getClaimAmount() { return claimAmount; }
    public void setClaimAmount(BigDecimal claimAmount) { this.claimAmount = claimAmount; }
    public List<String> getSupportingDocuments() { return supportingDocuments; }
    public void setSupportingDocuments(List<String> supportingDocuments) { this.supportingDocuments = supportingDocuments; }
}
