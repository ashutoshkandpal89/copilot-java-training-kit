package com.training.service;

import com.training.dto.CreatePolicyRequest;
import com.training.dto.UpdatePolicyRequest;
import com.training.dto.PolicyResponse;
import com.training.exception.InvalidPolicyOperationException;
import com.training.exception.PolicyNotFoundException;
import com.training.model.Policy;
import com.training.model.PolicyStatus;
import com.training.model.PolicyType;
import com.training.repository.PolicyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for PolicyService.
 * Tests business logic, validation, and error handling.
 */
@DisplayName("PolicyService Tests")
class PolicyServiceTest {
    
    @Mock
    private PolicyRepository policyRepository;
    
    private PolicyService policyService;
    private CreatePolicyRequest validCreateRequest;
    private UpdatePolicyRequest validUpdateRequest;
    private Policy testPolicy;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        policyService = new PolicyService(policyRepository);
        
        // Setup valid request
        validCreateRequest = new CreatePolicyRequest(
                "CUST001",
                PolicyType.AUTO,
                new BigDecimal("500.00"),
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2025, 1, 1)
        );
        
        validUpdateRequest = new UpdatePolicyRequest(
                "CUST001",
                PolicyType.HOME,
                new BigDecimal("600.00"),
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2025, 1, 1)
        );
        
        // Setup test policy
        testPolicy = new Policy();
        testPolicy.setPolicyId(1L);
        testPolicy.setCustomerId("CUST001");
        testPolicy.setPolicyType(PolicyType.AUTO);
        testPolicy.setPremium(new BigDecimal("500.00"));
        testPolicy.setStatus(PolicyStatus.ACTIVE);
        testPolicy.setStartDate(LocalDate.of(2024, 1, 1));
        testPolicy.setEndDate(LocalDate.of(2025, 1, 1));
    }
    
    // ============ CREATE POLICY TESTS ============
    
    @Test
    @DisplayName("Should create policy with valid request")
    void testCreatePolicy_WithValidRequest() {
        when(policyRepository.save(any(Policy.class))).thenReturn(testPolicy);
        
        PolicyResponse response = policyService.createPolicy(validCreateRequest);
        
        assertNotNull(response);
        assertEquals("CUST001", response.getCustomerId());
        assertEquals(PolicyType.AUTO, response.getPolicyType());
        assertEquals(PolicyStatus.ACTIVE, response.getStatus());
        verify(policyRepository, times(1)).save(any(Policy.class));
    }
    
    @Test
    @DisplayName("Should set policy status to ACTIVE on creation")
    void testCreatePolicy_StatusDefaultsToActive() {
        when(policyRepository.save(any(Policy.class))).thenReturn(testPolicy);
        
        PolicyResponse response = policyService.createPolicy(validCreateRequest);
        
        assertEquals(PolicyStatus.ACTIVE, response.getStatus());
    }
    
    @Test
    @DisplayName("Should reject policy when endDate is before startDate")
    void testCreatePolicy_EndDateBeforeStartDate() {
        CreatePolicyRequest invalidRequest = new CreatePolicyRequest(
                "CUST001",
                PolicyType.AUTO,
                new BigDecimal("500.00"),
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2024, 1, 1)  // Before start date
        );
        
        assertThrows(IllegalArgumentException.class, 
                () -> policyService.createPolicy(invalidRequest));
    }
    
    @Test
    @DisplayName("Should reject policy when endDate equals startDate")
    void testCreatePolicy_EndDateEqualsStartDate() {
        CreatePolicyRequest invalidRequest = new CreatePolicyRequest(
                "CUST001",
                PolicyType.AUTO,
                new BigDecimal("500.00"),
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2024, 1, 1)  // Same as start date
        );
        
        assertThrows(IllegalArgumentException.class,
                () -> policyService.createPolicy(invalidRequest));
    }
    
    @Test
    @DisplayName("Should accept policy with valid date range")
    void testCreatePolicy_ValidDateRange() {
        when(policyRepository.save(any(Policy.class))).thenReturn(testPolicy);
        
        assertDoesNotThrow(() -> policyService.createPolicy(validCreateRequest));
        verify(policyRepository).save(any(Policy.class));
    }
    
    @ParameterizedTest
    @ValueSource(strings = {"AUTO", "HOME", "LIFE"})
    @DisplayName("Should accept all valid policy types")
    void testCreatePolicy_AllPolicyTypes(String policyTypeStr) {
        PolicyType policyType = PolicyType.valueOf(policyTypeStr);
        CreatePolicyRequest request = new CreatePolicyRequest(
                "CUST001",
                policyType,
                new BigDecimal("500.00"),
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2025, 1, 1)
        );
        
        when(policyRepository.save(any(Policy.class))).thenReturn(testPolicy);
        
        assertDoesNotThrow(() -> policyService.createPolicy(request));
    }
    
    // ============ GET POLICY TESTS ============
    
    @Test
    @DisplayName("Should retrieve policy by valid ID")
    void testGetPolicyById_ValidId() {
        when(policyRepository.findById(1L)).thenReturn(Optional.of(testPolicy));
        
        PolicyResponse response = policyService.getPolicyById(1L);
        
        assertNotNull(response);
        assertEquals(1L, response.getPolicyId());
        assertEquals("CUST001", response.getCustomerId());
    }
    
    @Test
    @DisplayName("Should throw PolicyNotFoundException for non-existent ID")
    void testGetPolicyById_InvalidId() {
        when(policyRepository.findById(999L)).thenReturn(Optional.empty());
        
        assertThrows(PolicyNotFoundException.class,
                () -> policyService.getPolicyById(999L));
    }
    
    @Test
    @DisplayName("Should throw exception with correct message for missing policy")
    void testGetPolicyById_ExceptionMessage() {
        when(policyRepository.findById(999L)).thenReturn(Optional.empty());
        
        PolicyNotFoundException ex = assertThrows(PolicyNotFoundException.class,
                () -> policyService.getPolicyById(999L));
        
        assertTrue(ex.getMessage().contains("999"));
        assertTrue(ex.getMessage().contains("not found"));
    }
    
    @Test
    @DisplayName("Should retrieve all policies")
    void testGetAllPolicies() {
        Policy policy2 = new Policy();
        policy2.setPolicyId(2L);
        policy2.setCustomerId("CUST002");
        
        when(policyRepository.findAll()).thenReturn(Arrays.asList(testPolicy, policy2));
        
        List<PolicyResponse> responses = policyService.getAllPolicies();
        
        assertEquals(2, responses.size());
        verify(policyRepository, times(1)).findAll();
    }
    
    @Test
    @DisplayName("Should return empty list when no policies exist")
    void testGetAllPolicies_Empty() {
        when(policyRepository.findAll()).thenReturn(Arrays.asList());
        
        List<PolicyResponse> responses = policyService.getAllPolicies();
        
        assertTrue(responses.isEmpty());
    }
    
    // ============ UPDATE POLICY TESTS ============
    
    @Test
    @DisplayName("Should update policy with valid request")
    void testUpdatePolicy_ValidUpdate() {
        when(policyRepository.findById(1L)).thenReturn(Optional.of(testPolicy));
        when(policyRepository.save(any(Policy.class))).thenReturn(testPolicy);
        
        PolicyResponse response = policyService.updatePolicy(1L, validUpdateRequest);
        
        assertNotNull(response);
        verify(policyRepository).findById(1L);
        verify(policyRepository).save(any(Policy.class));
    }
    
    @Test
    @DisplayName("Should throw PolicyNotFoundException when updating non-existent policy")
    void testUpdatePolicy_NonExistentPolicy() {
        when(policyRepository.findById(999L)).thenReturn(Optional.empty());
        
        assertThrows(PolicyNotFoundException.class,
                () -> policyService.updatePolicy(999L, validUpdateRequest));
    }
    
    @Test
    @DisplayName("Should prevent updating cancelled policy")
    void testUpdatePolicy_CancelledPolicy() {
        testPolicy.setStatus(PolicyStatus.CANCELLED);
        when(policyRepository.findById(1L)).thenReturn(Optional.of(testPolicy));
        
        assertThrows(InvalidPolicyOperationException.class,
                () -> policyService.updatePolicy(1L, validUpdateRequest));
    }
    
    @Test
    @DisplayName("Should reject update with endDate before startDate")
    void testUpdatePolicy_InvalidDates() {
        UpdatePolicyRequest invalidRequest = new UpdatePolicyRequest(
                "CUST001",
                PolicyType.AUTO,
                new BigDecimal("500.00"),
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2024, 1, 1)
        );
        
        when(policyRepository.findById(1L)).thenReturn(Optional.of(testPolicy));
        
        assertThrows(IllegalArgumentException.class,
                () -> policyService.updatePolicy(1L, invalidRequest));
    }
    
    @Test
    @DisplayName("Should allow updating ACTIVE policy")
    void testUpdatePolicy_ActivePolicy() {
        testPolicy.setStatus(PolicyStatus.ACTIVE);
        when(policyRepository.findById(1L)).thenReturn(Optional.of(testPolicy));
        when(policyRepository.save(any(Policy.class))).thenReturn(testPolicy);
        
        assertDoesNotThrow(() -> policyService.updatePolicy(1L, validUpdateRequest));
        verify(policyRepository, times(1)).save(any(Policy.class));
    }
    
    // ============ CANCEL POLICY TESTS ============
    
    @Test
    @DisplayName("Should cancel active policy")
    void testCancelPolicy_ActivePolicy() {
        testPolicy.setStatus(PolicyStatus.ACTIVE);
        when(policyRepository.findById(1L)).thenReturn(Optional.of(testPolicy));
        when(policyRepository.save(any(Policy.class))).thenReturn(testPolicy);
        
        policyService.cancelPolicy(1L);
        
        verify(policyRepository).findById(1L);
        verify(policyRepository).save(any(Policy.class));
    }
    
    @Test
    @DisplayName("Should throw PolicyNotFoundException when cancelling non-existent policy")
    void testCancelPolicy_NonExistentPolicy() {
        when(policyRepository.findById(999L)).thenReturn(Optional.empty());
        
        assertThrows(PolicyNotFoundException.class,
                () -> policyService.cancelPolicy(999L));
    }
    
    @Test
    @DisplayName("Should allow cancelling already cancelled policy (idempotent)")
    void testCancelPolicy_AlreadyCancelled() {
        testPolicy.setStatus(PolicyStatus.CANCELLED);
        when(policyRepository.findById(1L)).thenReturn(Optional.of(testPolicy));
        when(policyRepository.save(any(Policy.class))).thenReturn(testPolicy);
        
        assertDoesNotThrow(() -> policyService.cancelPolicy(1L));
        verify(policyRepository).save(any(Policy.class));
    }
    
    // ============ PREMIUM EDGE CASES ============
    
    @Test
    @DisplayName("Should accept minimum valid premium (0.01)")
    void testCreatePolicy_MinimumPremium() {
        CreatePolicyRequest request = new CreatePolicyRequest(
                "CUST001",
                PolicyType.AUTO,
                new BigDecimal("0.01"),
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2025, 1, 1)
        );
        
        when(policyRepository.save(any(Policy.class))).thenReturn(testPolicy);
        
        assertDoesNotThrow(() -> policyService.createPolicy(request));
    }
    
    @Test
    @DisplayName("Should accept large premium amounts")
    void testCreatePolicy_LargePremium() {
        CreatePolicyRequest request = new CreatePolicyRequest(
                "CUST001",
                PolicyType.AUTO,
                new BigDecimal("999999.99"),
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2025, 1, 1)
        );
        
        when(policyRepository.save(any(Policy.class))).thenReturn(testPolicy);
        
        assertDoesNotThrow(() -> policyService.createPolicy(request));
    }
    
    // ============ CUSTOMER ID EDGE CASES ============
    
    @Test
    @DisplayName("Should accept customer ID at max length (50 chars)")
    void testCreatePolicy_MaxLengthCustomerId() {
        String maxLengthId = "A".repeat(50);
        CreatePolicyRequest request = new CreatePolicyRequest(
                maxLengthId,
                PolicyType.AUTO,
                new BigDecimal("500.00"),
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2025, 1, 1)
        );
        
        when(policyRepository.save(any(Policy.class))).thenReturn(testPolicy);
        
        assertDoesNotThrow(() -> policyService.createPolicy(request));
    }
    
    @Test
    @DisplayName("Should preserve customer ID trimming")
    void testCreatePolicy_CustomerIdTrimming() {
        when(policyRepository.save(any(Policy.class))).thenAnswer(invocation -> {
            Policy policy = invocation.getArgument(0);
            // Verify the trim was done
            assertFalse(policy.getCustomerId().startsWith(" "));
            assertFalse(policy.getCustomerId().endsWith(" "));
            return policy;
        });
        
        CreatePolicyRequest request = new CreatePolicyRequest(
                "  CUST001  ",
                PolicyType.AUTO,
                new BigDecimal("500.00"),
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2025, 1, 1)
        );
        
        policyService.createPolicy(request);
        verify(policyRepository).save(any(Policy.class));
    }
    
    // ============ NULL SAFETY TESTS ============
    
    @Test
    @DisplayName("Should reject null request in createPolicy")
    void testCreatePolicy_NullRequest() {
        assertThrows(NullPointerException.class,
                () -> policyService.createPolicy(null));
    }
    
    @Test
    @DisplayName("Should reject null request in updatePolicy")
    void testUpdatePolicy_NullRequest() {
        when(policyRepository.findById(1L)).thenReturn(Optional.of(testPolicy));
        
        assertThrows(NullPointerException.class,
                () -> policyService.updatePolicy(1L, null));
    }
    
    @Test
    @DisplayName("Should handle null policyId gracefully")
    void testGetPolicyById_NullId() {
        assertThrows(NullPointerException.class,
                () -> policyService.getPolicyById(null));
    }
}
