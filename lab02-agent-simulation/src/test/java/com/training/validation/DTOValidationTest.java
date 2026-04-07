package com.training.validation;

import com.training.dto.CreatePolicyRequest;
import com.training.dto.UpdatePolicyRequest;
import com.training.model.PolicyType;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Bean validation tests for DTOs.
 * Tests annotation-based validation on request objects.
 */
@SpringBootTest
@DisplayName("DTO Validation Tests")
class DTOValidationTest {
    
    @Autowired
    private Validator validator;
    
    private LocalDate validStartDate;
    private LocalDate validEndDate;
    
    @BeforeEach
    void setUp() {
        validStartDate = LocalDate.of(2024, 1, 1);
        validEndDate = LocalDate.of(2025, 1, 1);
    }
    
    // ============ CreatePolicyRequest VALIDATION TESTS ============
    
    @Test
    @DisplayName("Valid CreatePolicyRequest should pass validation")
    void testValidCreateRequest() {
        CreatePolicyRequest request = new CreatePolicyRequest(
                "CUST001",
                PolicyType.AUTO,
                new BigDecimal("500.00"),
                validStartDate,
                validEndDate
        );
        
        Set<ConstraintViolation<CreatePolicyRequest>> violations = validator.validate(request);
        
        assertTrue(violations.isEmpty());
    }
    
    @Test
    @DisplayName("CreatePolicyRequest with null customerId should fail validation")
    void testCreateRequest_NullCustomerId() {
        CreatePolicyRequest request = new CreatePolicyRequest(
                null,
                PolicyType.AUTO,
                new BigDecimal("500.00"),
                validStartDate,
                validEndDate
        );
        
        Set<ConstraintViolation<CreatePolicyRequest>> violations = validator.validate(request);
        
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("customerId")));
    }
    
    @Test
    @DisplayName("CreatePolicyRequest with empty customerId should fail validation")
    void testCreateRequest_EmptyCustomerId() {
        CreatePolicyRequest request = new CreatePolicyRequest(
                "",
                PolicyType.AUTO,
                new BigDecimal("500.00"),
                validStartDate,
                validEndDate
        );
        
        Set<ConstraintViolation<CreatePolicyRequest>> violations = validator.validate(request);
        
        assertFalse(violations.isEmpty());
    }
    
    @Test
    @DisplayName("CreatePolicyRequest with customerID > 50 chars should fail validation")
    void testCreateRequest_ExcessiveCustomerIdLength() {
        String longId = "A".repeat(51);
        CreatePolicyRequest request = new CreatePolicyRequest(
                longId,
                PolicyType.AUTO,
                new BigDecimal("500.00"),
                validStartDate,
                validEndDate
        );
        
        Set<ConstraintViolation<CreatePolicyRequest>> violations = validator.validate(request);
        
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("customerId")));
    }
    
    @Test
    @DisplayName("CreatePolicyRequest with null policyType should fail validation")
    void testCreateRequest_NullPolicyType() {
        CreatePolicyRequest request = new CreatePolicyRequest(
                "CUST001",
                null,  // null policy type
                new BigDecimal("500.00"),
                validStartDate,
                validEndDate
        );
        
        Set<ConstraintViolation<CreatePolicyRequest>> violations = validator.validate(request);
        
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("policyType")));
    }
    
    @Test
    @DisplayName("CreatePolicyRequest with null premium should fail validation")
    void testCreateRequest_NullPremium() {
        CreatePolicyRequest request = new CreatePolicyRequest(
                "CUST001",
                PolicyType.AUTO,
                null,  // null premium
                validStartDate,
                validEndDate
        );
        
        Set<ConstraintViolation<CreatePolicyRequest>> violations = validator.validate(request);
        
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("premium")));
    }
    
    @Test
    @DisplayName("CreatePolicyRequest with negative premium should fail validation")
    void testCreateRequest_NegativePremium() {
        CreatePolicyRequest request = new CreatePolicyRequest(
                "CUST001",
                PolicyType.AUTO,
                new BigDecimal("-100.00"),
                validStartDate,
                validEndDate
        );
        
        Set<ConstraintViolation<CreatePolicyRequest>> violations = validator.validate(request);
        
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("premium")));
    }
    
    @Test
    @DisplayName("CreatePolicyRequest with zero premium should fail validation")
    void testCreateRequest_ZeroPremium() {
        CreatePolicyRequest request = new CreatePolicyRequest(
                "CUST001",
                PolicyType.AUTO,
                BigDecimal.ZERO,
                validStartDate,
                validEndDate
        );
        
        Set<ConstraintViolation<CreatePolicyRequest>> violations = validator.validate(request);
        
        assertFalse(violations.isEmpty());
    }
    
    @Test
    @DisplayName("CreatePolicyRequest with minimum valid premium (0.01) should pass")
    void testCreateRequest_MinimumPremium() {
        CreatePolicyRequest request = new CreatePolicyRequest(
                "CUST001",
                PolicyType.AUTO,
                new BigDecimal("0.01"),
                validStartDate,
                validEndDate
        );
        
        Set<ConstraintViolation<CreatePolicyRequest>> violations = validator.validate(request);
        
        assertTrue(violations.isEmpty());
    }
    
    @Test
    @DisplayName("CreatePolicyRequest with null startDate should fail validation")
    void testCreateRequest_NullStartDate() {
        CreatePolicyRequest request = new CreatePolicyRequest(
                "CUST001",
                PolicyType.AUTO,
                new BigDecimal("500.00"),
                null,
                validEndDate
        );
        
        Set<ConstraintViolation<CreatePolicyRequest>> violations = validator.validate(request);
        
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("startDate")));
    }
    
    @Test
    @DisplayName("CreatePolicyRequest with null endDate should fail validation")
    void testCreateRequest_NullEndDate() {
        CreatePolicyRequest request = new CreatePolicyRequest(
                "CUST001",
                PolicyType.AUTO,
                new BigDecimal("500.00"),
                validStartDate,
                null
        );
        
        Set<ConstraintViolation<CreatePolicyRequest>> violations = validator.validate(request);
        
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("endDate")));
    }
    
    // ============ UpdatePolicyRequest VALIDATION TESTS ============
    
    @Test
    @DisplayName("Valid UpdatePolicyRequest should pass validation")
    void testValidUpdateRequest() {
        UpdatePolicyRequest request = new UpdatePolicyRequest(
                "CUST001",
                PolicyType.AUTO,
                new BigDecimal("500.00"),
                validStartDate,
                validEndDate
        );
        
        Set<ConstraintViolation<UpdatePolicyRequest>> violations = validator.validate(request);
        
        assertTrue(violations.isEmpty());
    }
    
    @Test
    @DisplayName("UpdatePolicyRequest with all null values should fail validation")
    void testUpdateRequest_AllNullValues() {
        UpdatePolicyRequest request = new UpdatePolicyRequest(null, null, null, null, null);
        
        Set<ConstraintViolation<UpdatePolicyRequest>> violations = validator.validate(request);
        
        assertFalse(violations.isEmpty());
        assertTrue(violations.size() >= 3);  // At least 3 fields should fail
    }
    
    // ============ EDGE CASE TESTS ============
    
    @ParameterizedTest
    @ValueSource(strings = {"AUTO", "HOME", "LIFE"})
    @DisplayName("All valid policy types should pass validation")
    void testValidPolicyTypes(String policyTypeStr) {
        PolicyType policyType = PolicyType.valueOf(policyTypeStr);
        CreatePolicyRequest request = new CreatePolicyRequest(
                "CUST001",
                policyType,
                new BigDecimal("500.00"),
                validStartDate,
                validEndDate
        );
        
        Set<ConstraintViolation<CreatePolicyRequest>> violations = validator.validate(request);
        
        assertTrue(violations.isEmpty());
    }
    
    @Test
    @DisplayName("CreatePolicyRequest with maximum valid customerId length should pass")
    void testCreateRequest_MaxCustomerIdLength() {
        String maxLengthId = "A".repeat(50);
        CreatePolicyRequest request = new CreatePolicyRequest(
                maxLengthId,
                PolicyType.AUTO,
                new BigDecimal("500.00"),
                validStartDate,
                validEndDate
        );
        
        Set<ConstraintViolation<CreatePolicyRequest>> violations = validator.validate(request);
        
        assertTrue(violations.isEmpty());
    }
    
    @Test
    @DisplayName("CreatePolicyRequest with various date ranges should pass")
    void testCreateRequest_VariousDateRanges() {
        CreatePolicyRequest request1 = new CreatePolicyRequest(
                "CUST001",
                PolicyType.AUTO,
                new BigDecimal("500.00"),
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2024, 12, 31)
        );
        
        CreatePolicyRequest request2 = new CreatePolicyRequest(
                "CUST001",
                PolicyType.AUTO,
                new BigDecimal("500.00"),
                LocalDate.of(2020, 1, 1),
                LocalDate.of(2030, 12, 31)
        );
        
        Set<ConstraintViolation<CreatePolicyRequest>> violations1 = validator.validate(request1);
        Set<ConstraintViolation<CreatePolicyRequest>> violations2 = validator.validate(request2);
        
        assertTrue(violations1.isEmpty());
        assertTrue(violations2.isEmpty());
    }
    
    @Test
    @DisplayName("CreatePolicyRequest with special characters in customerId should pass")
    void testCreateRequest_SpecialCharactersInCustomerId() {
        CreatePolicyRequest request = new CreatePolicyRequest(
                "CUST-001_ABC",
                PolicyType.AUTO,
                new BigDecimal("500.00"),
                validStartDate,
                validEndDate
        );
        
        Set<ConstraintViolation<CreatePolicyRequest>> violations = validator.validate(request);
        
        assertTrue(violations.isEmpty());
    }
    
    @Test
    @DisplayName("CreatePolicyRequest with large premium values should pass")
    void testCreateRequest_LargePremium() {
        CreatePolicyRequest request = new CreatePolicyRequest(
                "CUST001",
                PolicyType.AUTO,
                new BigDecimal("999999.99"),
                validStartDate,
                validEndDate
        );
        
        Set<ConstraintViolation<CreatePolicyRequest>> violations = validator.validate(request);
        
        assertTrue(violations.isEmpty());
    }
    
    @Test
    @DisplayName("CreatePolicyRequest with decimal precision should pass")
    void testCreateRequest_DecimalPrecision() {
        CreatePolicyRequest request = new CreatePolicyRequest(
                "CUST001",
                PolicyType.AUTO,
                new BigDecimal("123.45"),
                validStartDate,
                validEndDate
        );
        
        Set<ConstraintViolation<CreatePolicyRequest>> violations = validator.validate(request);
        
        assertTrue(violations.isEmpty());
    }
}
