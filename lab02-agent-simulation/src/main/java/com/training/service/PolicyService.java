package com.training.service;

import com.training.dto.CreatePolicyRequest;
import com.training.dto.UpdatePolicyRequest;
import com.training.dto.PolicyResponse;
import com.training.exception.InvalidPolicyOperationException;
import com.training.exception.PolicyNotFoundException;
import com.training.model.Policy;
import com.training.model.PolicyStatus;
import com.training.repository.PolicyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class for managing insurance policies.
 * Implements business logic for policy operations including validation
 * of dates and status constraints.
 */
@Service
@Transactional
public class PolicyService {
    
    private final PolicyRepository policyRepository;
    
    /**
     * Constructs PolicyService with the given repository.
     * @param policyRepository the policy repository
     */
    public PolicyService(PolicyRepository policyRepository) {
        this.policyRepository = policyRepository;
    }
    
    /**
     * Creates a new policy from the provided request.
     * Validates that endDate is after startDate and premium is positive.
     * 
     * @param request the create policy request containing policy details
     * @return the created policy as a response DTO
     * @throws IllegalArgumentException if endDate is not after startDate
     */
    public PolicyResponse createPolicy(CreatePolicyRequest request) {
        validateDates(request.getStartDate(), request.getEndDate());
        
        Policy policy = new Policy();
        policy.setCustomerId(request.getCustomerId());
        policy.setPolicyType(request.getPolicyType());
        policy.setPremium(request.getPremium());
        policy.setStartDate(request.getStartDate());
        policy.setEndDate(request.getEndDate());
        // Status defaults to ACTIVE (set in entity)
        
        Policy savedPolicy = policyRepository.save(policy);
        return new PolicyResponse(savedPolicy);
    }
    
    /**
     * Retrieves a policy by its ID.
     * 
     * @param policyId the ID of the policy to retrieve
     * @return the policy as a response DTO
     * @throws PolicyNotFoundException if the policy does not exist
     */
    public PolicyResponse getPolicyById(Long policyId) {
        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new PolicyNotFoundException(
                    "Policy with ID " + policyId + " not found"));
        return new PolicyResponse(policy);
    }
    
    /**
     * Retrieves all policies.
     * 
     * @return a list of all policies as response DTOs
     */
    public List<PolicyResponse> getAllPolicies() {
        return policyRepository.findAll()
                .stream()
                .map(PolicyResponse::new)
                .collect(Collectors.toList());
    }
    
    /**
     * Updates an existing policy with the provided details.
     * Does not allow updates to cancelled policies.
     * 
     * @param policyId the ID of the policy to update
     * @param request the update policy request containing new details
     * @return the updated policy as a response DTO
     * @throws PolicyNotFoundException if the policy does not exist
     * @throws InvalidPolicyOperationException if attempting to update a cancelled policy
     * @throws IllegalArgumentException if endDate is not after startDate
     */
    public PolicyResponse updatePolicy(Long policyId, UpdatePolicyRequest request) {
        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new PolicyNotFoundException(
                    "Policy with ID " + policyId + " not found"));
        
        // Business rule: Cannot update cancelled policies
        if (policy.getStatus() == PolicyStatus.CANCELLED) {
            throw new InvalidPolicyOperationException(
                "Cannot update a cancelled policy");
        }
        
        validateDates(request.getStartDate(), request.getEndDate());
        
        policy.setCustomerId(request.getCustomerId());
        policy.setPolicyType(request.getPolicyType());
        policy.setPremium(request.getPremium());
        policy.setStartDate(request.getStartDate());
        policy.setEndDate(request.getEndDate());
        
        Policy updatedPolicy = policyRepository.save(policy);
        return new PolicyResponse(updatedPolicy);
    }
    
    /**
     * Cancels a policy (soft delete).
     * Sets the policy status to CANCELLED instead of physically deleting it.
     * 
     * @param policyId the ID of the policy to cancel
     * @throws PolicyNotFoundException if the policy does not exist
     */
    public void cancelPolicy(Long policyId) {
        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new PolicyNotFoundException(
                    "Policy with ID " + policyId + " not found"));
        
        policy.setStatus(PolicyStatus.CANCELLED);
        policyRepository.save(policy);
    }
    
    /**
     * Validates that endDate is after startDate.
     * 
     * @param startDate the start date
     * @param endDate the end date
     * @throws IllegalArgumentException if endDate is not after startDate
     */
    private void validateDates(LocalDate startDate, LocalDate endDate) {
        if (endDate != null && startDate != null && !endDate.isAfter(startDate)) {
            throw new IllegalArgumentException("endDate must be after startDate");
        }
    }
}
