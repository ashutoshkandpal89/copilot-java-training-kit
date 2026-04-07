package com.training.controller;

import com.training.dto.CreatePolicyRequest;
import com.training.dto.UpdatePolicyRequest;
import com.training.dto.PolicyResponse;
import com.training.service.PolicyService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * REST Controller for Policy API endpoints.
 * Provides endpoints for creating, reading, updating, and cancelling insurance policies.
 */
@RestController
@RequestMapping("/api/policies")
public class PolicyController {
    
    private final PolicyService policyService;
    
    /**
     * Constructs PolicyController with the given service.
     * @param policyService the policy service
     */
    public PolicyController(PolicyService policyService) {
        this.policyService = policyService;
    }
    
    /**
     * Creates a new policy.
     * 
     * @param request the create policy request (validated)
     * @return 201 Created with the created policy
     */
    @PostMapping
    public ResponseEntity<PolicyResponse> createPolicy(@Valid @RequestBody CreatePolicyRequest request) {
        PolicyResponse response = policyService.createPolicy(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    /**
     * Retrieves a policy by its ID.
     * 
     * @param id the ID of the policy to retrieve
     * @return 200 OK with the policy
     */
    @GetMapping("/{id}")
    public ResponseEntity<PolicyResponse> getPolicyById(@PathVariable Long id) {
        PolicyResponse response = policyService.getPolicyById(id);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Retrieves all policies.
     * 
     * @return 200 OK with the list of all policies
     */
    @GetMapping
    public ResponseEntity<List<PolicyResponse>> getAllPolicies() {
        List<PolicyResponse> policies = policyService.getAllPolicies();
        return ResponseEntity.ok(policies);
    }
    
    /**
     * Updates an existing policy.
     * 
     * @param id the ID of the policy to update
     * @param request the update policy request (validated)
     * @return 200 OK with the updated policy
     */
    @PutMapping("/{id}")
    public ResponseEntity<PolicyResponse> updatePolicy(
            @PathVariable Long id,
            @Valid @RequestBody UpdatePolicyRequest request) {
        PolicyResponse response = policyService.updatePolicy(id, request);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Cancels a policy (soft delete).
     * Sets the policy status to CANCELLED.
     * 
     * @param id the ID of the policy to cancel
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelPolicy(@PathVariable Long id) {
        policyService.cancelPolicy(id);
        return ResponseEntity.noContent().build();
    }
}
