package com.intelliroute.common.validation;

import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UUIDValidatorTest {

    private UUIDValidator validator;
    
    @Mock
    private ConstraintValidatorContext context;
    
    @Mock
    private ConstraintValidatorContext.ConstraintViolationBuilder builder;
    
    @BeforeEach
    void setUp() {
        validator = new UUIDValidator();
        validator.initialize(mock(ValidUUID.class));
        
        when(context.buildConstraintViolationWithTemplate(anyString()))
            .thenReturn(builder);
        when(builder.addConstraintViolation())
            .thenReturn(context);
    }
    
    @Test
    void isValid_WhenNull_ReturnsTrue() {
        assertTrue(validator.isValid(null, context));
        verifyNoInteractions(context);
    }
    
    @Test
    void isValid_WhenEmpty_ReturnsTrue() {
        assertTrue(validator.isValid("", context));
        verifyNoInteractions(context);
    }
    
    @Test
    void isValid_WhenValidUUID_ReturnsTrue() {
        String validUUID = "550e8400-e29b-41d4-a716-446655440000";
        assertTrue(validator.isValid(validUUID, context));
        verifyNoInteractions(context);
    }
    
    @Test
    void isValid_WhenInvalidUUID_ReturnsFalse() {
        String invalidUUID = "not-a-valid-uuid";
        assertFalse(validator.isValid(invalidUUID, context));
    }
    
    @Test
    void isValid_WhenNullUUID_ReturnsTrue() {
        String nullUUID = "00000000-0000-0000-0000-000000000000";
        assertTrue(validator.isValid(nullUUID, context));
        verifyNoInteractions(context);
    }
    
    @Test
    void isValid_WhenUUIDWithSpaces_ReturnsFalse() {
        String uuidWithSpaces = "550e8400-e29b-41d4-a716-446655440000 ";
        assertFalse(validator.isValid(uuidWithSpaces, context));
    }
}
