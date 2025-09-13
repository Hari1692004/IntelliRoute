package com.intelliroute.common.utils;

import com.intelliroute.common.exception.BadRequestException;
import org.apache.commons.lang3.StringUtils;

import java.util.Collection;
import java.util.Objects;

public class ValidationUtils {

    private ValidationUtils() {
        // Private constructor to prevent instantiation
    }

    public static void validateRequired(Object value, String fieldName) {
        if (value == null) {
            throw new BadRequestException(fieldName + " is required");
        }
        if (value instanceof String && StringUtils.isBlank((String) value)) {
            throw new BadRequestException(fieldName + " cannot be empty");
        }
        if (value instanceof Collection && ((Collection<?>) value).isEmpty()) {
            throw new BadRequestException(fieldName + " cannot be empty");
        }
    }

    public static void validateMaxLength(String value, String fieldName, int maxLength) {
        if (value != null && value.length() > maxLength) {
            throw new BadRequestException(
                String.format("%s cannot exceed %d characters", fieldName, maxLength)
            );
        }
    }

    public static void validateMinLength(String value, String fieldName, int minLength) {
        if (value != null && value.length() < minLength) {
            throw new BadRequestException(
                String.format("%s must be at least %d characters", fieldName, minLength)
            );
        }
    }

    public static void validateEmail(String email) {
        if (email == null || !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new BadRequestException("Invalid email format");
        }
    }

    public static void validateEquals(Object obj1, Object obj2, String message) {
        if (!Objects.equals(obj1, obj2)) {
            throw new BadRequestException(message);
        }
    }

    public static void validateTrue(boolean condition, String message) {
        if (!condition) {
            throw new BadRequestException(message);
        }
    }
}
