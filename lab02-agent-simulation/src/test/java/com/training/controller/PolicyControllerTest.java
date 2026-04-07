package com.training.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.training.dto.CreatePolicyRequest;
import com.training.dto.PolicyResponse;
import com.training.dto.UpdatePolicyRequest;
import com.training.exception.InvalidPolicyOperationException;
import com.training.exception.PolicyNotFoundException;
import com.training.model.PolicyStatus;
import com.training.model.PolicyType;
import com.training.service.PolicyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for PolicyController REST endpoints.
 * Tests API endpoint behavior, HTTP status codes, and response validation.
 */
@WebMvcTest(PolicyController.class)
@DisplayName("PolicyController REST API Tests")
class PolicyControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private PolicyService policyService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    private CreatePolicyRequest validCreateRequest;
    private UpdatePolicyRequest validUpdateRequest;
    private PolicyResponse testPolicyResponse;
    
    @BeforeEach
    void setUp() {
        // Setup test request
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
        
        // Setup test response
        testPolicyResponse = new PolicyResponse();
        testPolicyResponse.setPolicyId(1L);
        testPolicyResponse.setCustomerId("CUST001");
        testPolicyResponse.setPolicyType(PolicyType.AUTO);
        testPolicyResponse.setPremium(new BigDecimal("500.00"));
        testPolicyResponse.setStatus(PolicyStatus.ACTIVE);
        testPolicyResponse.setStartDate(LocalDate.of(2024, 1, 1));
        testPolicyResponse.setEndDate(LocalDate.of(2025, 1, 1));
    }
    
    // ============ POST /api/policies - CREATE TESTS ============
    
    @Test
    @DisplayName("POST /api/policies should return 201 Created")
    void testCreatePolicy_Returns201() throws Exception {
        when(policyService.createPolicy(any(CreatePolicyRequest.class)))
                .thenReturn(testPolicyResponse);
        
        mockMvc.perform(post("/api/policies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validCreateRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.policyId", is(1)))
                .andExpect(jsonPath("$.customerId", is("CUST001")))
                .andExpect(jsonPath("$.status", is("ACTIVE")));
    }
    
    @Test
    @DisplayName("POST /api/policies with invalid policy type should return 400")
    void testCreatePolicy_InvalidPolicyType() throws Exception {
        String invalidRequest = "{\"customerId\":\"CUST001\",\"policyType\":\"INVALID\",\"premium\":500.00}";
        
        mockMvc.perform(post("/api/policies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidRequest))
                .andExpect(status().isBadRequest());
    }
    
    @Test
    @DisplayName("POST /api/policies with missing required fields should return 400")
    void testCreatePolicy_MissingRequiredFields() throws Exception {
        String incompleteRequest = "{\"customerId\":\"CUST001\"}";
        
        mockMvc.perform(post("/api/policies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(incompleteRequest))
                .andExpect(status().isBadRequest());
    }
    
    @Test
    @DisplayName("POST /api/policies with no body should return 400")
    void testCreatePolicy_EmptyBody() throws Exception {
        mockMvc.perform(post("/api/policies")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }
    
    // ============ GET /api/policies/{id} - READ TESTS ============
    
    @Test
    @DisplayName("GET /api/policies/{id} for existing policy should return 200")
    void testGetPolicyById_Returns200() throws Exception {
        when(policyService.getPolicyById(1L)).thenReturn(testPolicyResponse);
        
        mockMvc.perform(get("/api/policies/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.policyId", is(1)))
                .andExpect(jsonPath("$.customerId", is("CUST001")))
                .andExpect(jsonPath("$.policyType", is("AUTO")));
    }
    
    @Test
    @DisplayName("GET /api/policies/{id} for non-existent policy should return 404")
    void testGetPolicyById_NotFound() throws Exception {
        when(policyService.getPolicyById(999L))
                .thenThrow(new PolicyNotFoundException("Policy not found"));
        
        mockMvc.perform(get("/api/policies/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error", is("Not Found")))
                .andExpect(jsonPath("$.message", containsString("not found")));
    }
    
    @Test
    @DisplayName("GET /api/policies/{id} with invalid ID format should return 400")
    void testGetPolicyById_InvalidIdFormat() throws Exception {
        mockMvc.perform(get("/api/policies/invalid"))
                .andExpect(status().isBadRequest());
    }
    
    // ============ GET /api/policies - LIST TESTS ============
    
    @Test
    @DisplayName("GET /api/policies should return 200 with all policies")
    void testGetAllPolicies_Returns200() throws Exception {
        PolicyResponse policy2 = new PolicyResponse();
        policy2.setPolicyId(2L);
        policy2.setCustomerId("CUST002");
        
        when(policyService.getAllPolicies())
                .thenReturn(Arrays.asList(testPolicyResponse, policy2));
        
        mockMvc.perform(get("/api/policies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].policyId", is(1)))
                .andExpect(jsonPath("$[1].policyId", is(2)));
    }
    
    @Test
    @DisplayName("GET /api/policies should return empty list when no policies exist")
    void testGetAllPolicies_EmptyList() throws Exception {
        when(policyService.getAllPolicies()).thenReturn(Arrays.asList());
        
        mockMvc.perform(get("/api/policies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }
    
    // ============ PUT /api/policies/{id} - UPDATE TESTS ============
    
    @Test
    @DisplayName("PUT /api/policies/{id} for existing policy should return 200")
    void testUpdatePolicy_Returns200() throws Exception {
        when(policyService.updatePolicy(eq(1L), any(UpdatePolicyRequest.class)))
                .thenReturn(testPolicyResponse);
        
        mockMvc.perform(put("/api/policies/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validUpdateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.policyId", is(1)))
                .andExpect(jsonPath("$.customerId", is("CUST001")));
    }
    
    @Test
    @DisplayName("PUT /api/policies/{id} for non-existent policy should return 404")
    void testUpdatePolicy_NotFound() throws Exception {
        when(policyService.updatePolicy(eq(999L), any(UpdatePolicyRequest.class)))
                .thenThrow(new PolicyNotFoundException("Policy not found"));
        
        mockMvc.perform(put("/api/policies/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validUpdateRequest)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error", is("Not Found")));
    }
    
    @Test
    @DisplayName("PUT /api/policies/{id} for cancelled policy should return 409 Conflict")
    void testUpdatePolicy_CancelledPolicy() throws Exception {
        when(policyService.updatePolicy(eq(1L), any(UpdatePolicyRequest.class)))
                .thenThrow(new InvalidPolicyOperationException(
                    "Cannot update a cancelled policy"));
        
        mockMvc.perform(put("/api/policies/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validUpdateRequest)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error", is("Conflict")))
                .andExpect(jsonPath("$.message", containsString("cancelled")));
    }
    
    @Test
    @DisplayName("PUT /api/policies/{id} with invalid request should return 400")
    void testUpdatePolicy_BadRequest() throws Exception {
        String invalidRequest = "{\"customerId\":\"\"}";
        
        mockMvc.perform(put("/api/policies/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidRequest))
                .andExpect(status().isBadRequest());
    }
    
    // ============ DELETE /api/policies/{id} - CANCEL TESTS ============
    
    @Test
    @DisplayName("DELETE /api/policies/{id} should return 204 No Content")
    void testCancelPolicy_Returns204() throws Exception {
        doNothing().when(policyService).cancelPolicy(1L);
        
        mockMvc.perform(delete("/api/policies/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
    }
    
    @Test
    @DisplayName("DELETE /api/policies/{id} for non-existent policy should return 404")
    void testCancelPolicy_NotFound() throws Exception {
        doThrow(new PolicyNotFoundException("Policy not found"))
                .when(policyService).cancelPolicy(999L);
        
        mockMvc.perform(delete("/api/policies/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error", is("Not Found")));
    }
    
    @Test
    @DisplayName("DELETE /api/policies/{id} multiple times should be idempotent")
    void testCancelPolicy_Idempotent() throws Exception {
        doNothing().when(policyService).cancelPolicy(1L);
        
        // First delete
        mockMvc.perform(delete("/api/policies/1"))
                .andExpect(status().isNoContent());
        
        // Second delete should also succeed
        mockMvc.perform(delete("/api/policies/1"))
                .andExpect(status().isNoContent());
        
        verify(policyService, times(2)).cancelPolicy(1L);
    }
    
    @Test
    @DisplayName("DELETE /api/policies/{id} with invalid ID format should return 400")
    void testCancelPolicy_InvalidIdFormat() throws Exception {
        mockMvc.perform(delete("/api/policies/invalid"))
                .andExpect(status().isBadRequest());
    }
    
    // ============ RESPONSE VALIDATION TESTS ============
    
    @Test
    @DisplayName("Response should include all policy fields")
    void testResponseIncludesAllFields() throws Exception {
        when(policyService.getPolicyById(1L)).thenReturn(testPolicyResponse);
        
        mockMvc.perform(get("/api/policies/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.policyId").exists())
                .andExpect(jsonPath("$.customerId").exists())
                .andExpect(jsonPath("$.policyType").exists())
                .andExpect(jsonPath("$.premium").exists())
                .andExpect(jsonPath("$.status").exists())
                .andExpect(jsonPath("$.startDate").exists())
                .andExpect(jsonPath("$.endDate").exists())
                .andExpect(jsonPath("$.createdAt").exists());
    }
    
    @Test
    @DisplayName("Response should have correct content type")
    void testResponseContentType() throws Exception {
        when(policyService.getPolicyById(1L)).thenReturn(testPolicyResponse);
        
        mockMvc.perform(get("/api/policies/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }
}
