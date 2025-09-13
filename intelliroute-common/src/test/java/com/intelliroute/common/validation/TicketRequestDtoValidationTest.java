package com.intelliroute.common.validation;

import com.intelliroute.common.dto.TicketRequestDto;
import com.intelliroute.common.enums.TicketPriority;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@SpringJUnitConfig(ValidationTestConfig.class)
class TicketRequestDtoValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            validator = factory.getValidator();
        }
    }

    @Test
    void testValidTicketRequest() {
        TicketRequestDto request = createValidTicketRequest();
        Set<ConstraintViolation<TicketRequestDto>> violations = validator.validate(request, 
            TicketRequestDto.CreateValidationGroup.class);
        
        assertTrue(violations.isEmpty(), "No validation violations should occur for valid request");
    }

    @Test
    void testInvalidTitle() {
        TicketRequestDto request = createValidTicketRequest();
        request.setTitle(""); // Empty title
        
        Set<ConstraintViolation<TicketRequestDto>> violations = validator.validate(request, 
            TicketRequestDto.CreateValidationGroup.class);
        
        assertEquals(1, violations.size(), "Should have one violation for empty title");
        assertEquals("Title is required", violations.iterator().next().getMessage());
        
        request.setTitle("A"); // Too short
        violations = validator.validate(request, TicketRequestDto.CreateValidationGroup.class);
        assertEquals(1, violations.size(), "Should have one violation for short title");
        
        request.setTitle("A".repeat(201)); // Too long
        violations = validator.validate(request, TicketRequestDto.CreateValidationGroup.class);
        assertEquals(1, violations.size(), "Should have one violation for long title");
    }

    @Test
    void testInvalidDescription() {
        TicketRequestDto request = createValidTicketRequest();
        request.setDescription(""); // Empty description
        
        Set<ConstraintViolation<TicketRequestDto>> violations = validator.validate(request, 
            TicketRequestDto.CreateValidationGroup.class);
        
        assertEquals(1, violations.size(), "Should have one violation for empty description");
        
        request.setDescription("Short"); // Too short
        violations = validator.validate(request, TicketRequestDto.CreateValidationGroup.class);
        assertEquals(1, violations.size(), "Should have one violation for short description");
    }

    @Test
    void testInvalidPriority() {
        TicketRequestDto request = createValidTicketRequest();
        request.setPriority(null); // Null priority
        
        Set<ConstraintViolation<TicketRequestDto>> violations = validator.validate(request, 
            TicketRequestDto.CreateValidationGroup.class);
        
        assertEquals(1, violations.size(), "Should have one violation for null priority");
    }

    @Test
    void testInvalidCategoryId() {
        TicketRequestDto request = createValidTicketRequest();
        request.setCategoryId("invalid-uuid");
        
        Set<ConstraintViolation<TicketRequestDto>> violations = validator.validate(request, 
            TicketRequestDto.CreateValidationGroup.class);
        
        assertEquals(1, violations.size(), "Should have one violation for invalid UUID");
    }

    @Test
    void testInvalidTags() {
        TicketRequestDto request = createValidTicketRequest();
        request.setTags(Set.of("valid-tag", "a".repeat(21))); // One tag too long
        
        Set<ConstraintViolation<TicketRequestDto>> violations = validator.validate(request, 
            TicketRequestDto.CreateValidationGroup.class);
        
        assertEquals(1, violations.size(), "Should have one violation for long tag");
        
        request.setTags(Set.of("valid-tag", "invalid tag")); // Space in tag
        violations = validator.validate(request, TicketRequestDto.CreateValidationGroup.class);
        assertEquals(1, violations.size(), "Should have one violation for invalid tag format");
    }

    @Test
    void testUpdateValidation() {
        // For update, required fields are not validated (since they can be partially updated)
        TicketRequestDto request = new TicketRequestDto();
        request.setTitle(""); // Would be invalid for create
        
        Set<ConstraintViolation<TicketRequestDto>> violations = validator.validate(request, 
            TicketRequestDto.UpdateValidationGroup.class);
        
        assertTrue(violations.isEmpty(), "Empty title should be allowed for update");
    }

    private TicketRequestDto createValidTicketRequest() {
        TicketRequestDto request = new TicketRequestDto();
        request.setTitle("Test Ticket");
        request.setDescription("This is a test ticket description");
        request.setPriority(TicketPriority.MEDIUM);
        request.setCategoryId("550e8400-e29b-41d4-a716-446655440000");
        request.setDepartmentId("650e8400-e29b-41d4-a716-446655440001");
        request.setAssignedToId("750e8400-e29b-41d4-a716-446655440002");
        request.setTags(Set.of("test", "validation"));
        return request;
    }
}
