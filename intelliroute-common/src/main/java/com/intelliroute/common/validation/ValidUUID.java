package com.intelliroute.common.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

/**
 * Validates that the annotated string is a valid UUID.
 * Can be applied to fields, methods, or method/constructor parameters.
 */
@Documented
@Constraint(validatedBy = UUIDValidator.class)
@Target({ElementType.METHOD, ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidUUID {
    
    /**
     * @return the error message template
     */
    String message() default "{validation.uuid.invalid}";
    
    /**
     * @return the groups the constraint belongs to
     */
    Class<?>[] groups() default {};
    
    /**
     * @return the payload associated to the constraint
     */
    Class<? extends Payload>[] payload() default {};
    
    /**
     * Defines several {@code @ValidUUID} annotations on the same element.
     */
    @Target({ElementType.METHOD, ElementType.FIELD, ElementType.PARAMETER})
    @Retention(RetentionPolicy.RUNTIME)
    @Documented
    public @interface List {
        ValidUUID[] value();
    }
}
