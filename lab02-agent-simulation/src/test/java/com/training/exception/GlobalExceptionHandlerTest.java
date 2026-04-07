package com.training.exception;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.training.controller.PolicyController;
import com.training.service.PolicyService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests for GlobalExceptionHandler.
 * Verifies proper HTTP status codes and error response formats.
 */
@WebMvcTest(PolicyController.class)
@DisplayName("Exception Handler Tests")
class GlobalExceptionHandlerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private PolicyService policyService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    // ============ PolicyNotFoundException TESTS ============
    
    @Test
    @DisplayName("PolicyNotFoundException should return 404 Not Found")
    void testPolicyNotFoundException_Returns404() throws Exception {
        when(policyService.getPolicyById(999L))
                .thenThrow(new PolicyNotFoundException("Policy with ID 999 not found"));
        
        mockMvc.perform(get("/api/policies/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error", is("Not Found")))
                .andExpect(jsonPath("$.message", containsString("999")))
                .andExpect(jsonPath("$.message", containsString("not found")));
    }
    
    @Test
    @DisplayName("PolicyNotFoundException response should have correct structure")
    void testPolicyNotFoundException_ResponseStructure() throws Exception {
        when(policyService.getPolicyById(1L))
                .thenThrow(new PolicyNotFoundException("Test policy not found"));
        
        mockMvc.perform(get("/api/policies/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$", hasKey("error")))
                .andExpect(jsonPath("$", hasKey("message")))
                .andExpect(jsonPath("$", hasSize(2)));  // Only 2 fields
    }
    
    // ============ InvalidPolicyOperationException TESTS ============
    
    @Test
    @DisplayName("InvalidPolicyOperationException should return 409 Conflict")
    void testInvalidPolicyOperationException_Returns409() throws Exception {
        when(policyService.updatePolicy(anyLong(), any()))
                .thenThrow(new InvalidPolicyOperationException(
                    "Cannot update a cancelled policy"));
        
        String request = "{\"customerId\":\"CUST001\",\"policyType\":\"AUTO\"," +
                        "\"premium\":500.00,\"startDate\":\"2024-01-01\",\"endDate\":\"2025-01-01\"}";
        
        mockMvc.perform(put("/api/policies/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error", is("Conflict")))
                .andExpect(jsonPath("$.message", containsString("cancelled")));
    }
    
    @Test
    @DisplayName("InvalidPolicyOperationException should have correct message")
    void testInvalidPolicyOperationException_Message() throws Exception {
        String errorMsg = "Cannot update a cancelled policy";
        when(policyService.updatePolicy(anyLong(), any()))
                .thenThrow(new InvalidPolicyOperationException(errorMsg));
        
        String request = "{\"customerId\":\"CUST001\",\"policyType\":\"AUTO\"," +
                        "\"premium\":500.00,\"startDate\":\"2024-01-01\",\"endDate\":\"2025-01-01\"}";
        
        mockMvc.perform(put("/api/policies/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", is(errorMsg)));
    }
    
    // ============ VALIDATION ERROR TESTS ============
    
    @Test
    @DisplayName("Validation errors should return 400 Bad Request")
    void testValidationError_Returns400() throws Exception {
        String invalidRequest = "{\"customerId\":\"\",\"policyType\":\"AUTO\"}";
        
        mockMvc.perform(post("/api/policies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidRequest))
                .andExpect(status().isBadRequest());
    }
    
    @Test
    @DisplayName("Validation error response should include field errors")
    void testValidationError_FieldErrors() throws Exception {
        String invalidRequest = "{\"customerId\":\"\",\"policyType\":null}";
        
        mockMvc.perform(post("/api/policies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("Validation Failed")))
                .andExpect(jsonPath("$.fieldErrors", isA(Object.class)));
    }
    
    @Test
    @DisplayName("Validation error should list field names with messages")
    void testValidationError_MultipleFieldErrors() throws Exception {
        String invalidRequest = "{\"customerId\":\"\"}";
        
        mockMvc.perform(post("/api/policies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors", notNullValue()));
    }
    
    // ============ ILLEGAL ARGUMENT EXCEPTION TESTS ============
    
    @Test
    @DisplayName("IllegalArgumentException for invalid dates should return 400")
    void testIllegalArgumentException_InvalidDates() throws Exception {
        when(policyService.createPolicy(any()))
                .thenThrow(new IllegalArgumentException("endDate must be after startDate"));
        
        String request = "{\"customerId\":\"CUST001\",\"policyType\":\"AUTO\"," +
                        "\"premium\":500.00,\"startDate\":\"2025-01-01\",\"endDate\":\"2024-01-01\"}";
        
        mockMvc.perform(post("/api/policies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("Bad Request")))
                .andExpect(jsonPath("$.message", containsString("endDate")));
    }
    
    // ============ ERROR RESPONSE STRUCTURE TESTS ============
    
    @Test
    @DisplayName("Error response should have consistent structure")
    void testErrorResponse_ConsistentStructure() throws Exception {
        when(policyService.getPolicyById(999L))
                .thenThrow(new PolicyNotFoundException("Not found"));
        
        mockMvc.perform(get("/api/policies/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$", hasKey("error")))
                .andExpect(jsonPath("$", hasKey("message")))
                .andExpect(jsonPath("$.error", notNullValue()))
                .andExpect(jsonPath("$.message", notNullValue()));
    }
    
    @Test
    @DisplayName("Error message should not expose internal details")
    void testErrorResponse_NoInternalDetails() throws Exception {
        when(policyService.getPolicyById(999L))
                .thenThrow(new PolicyNotFoundException("Policy not found"));
        
        mockMvc.perform(get("/api/policies/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", not(containsString("java."))))
                .andExpect(jsonPath("$.message", not(containsString("at "))));
    }
    
    // ============ CONTENT TYPE TESTS ============
    
    @Test
    @DisplayName("Error responses should be JSON format")
    void testErrorResponse_JsonContentType() throws Exception {
        when(policyService.getPolicyById(999L))
                .thenThrow(new PolicyNotFoundException("Not found"));
        
        mockMvc.perform(get("/api/policies/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }
    
    // ============ HTTP STATUS CODE TESTS ============
    
    @Test
    @DisplayName("Missing required JSON body should return 400")
    void testMissingBody_Returns400() throws Exception {
        mockMvc.perform(post("/api/policies")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }
    
    @Test
    @DisplayName("Invalid HTTP method should return 405")
    void testInvalidHttpMethod_Returns405() throws Exception {
        mockMvc.perform(patch("/api/policies/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isMethodNotAllowed());
    }
    
    @Test
    @DisplayName("Invalid mandatory field should return 400")
    void testInvalidMandatoryField_Returns400() throws Exception {
        String invalidRequest = "{\"policyType\":\"INVALID_TYPE\"}";
        
        mockMvc.perform(post("/api/policies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidRequest))
                .andExpect(status().isBadRequest());
    }
}
