package com.intelliroute.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Request DTO for creating or updating a user")
public class UserRequestDto extends BaseDto {
    
    @NotBlank(message = "First name is required")
    @Size(max = 50, message = "First name must be less than 50 characters")
    @Schema(description = "User's first name", example = "John")
    private String firstName;
    
    @NotBlank(message = "Last name is required")
    @Size(max = 50, message = "Last name must be less than 50 characters")
    @Schema(description = "User's last name", example = "Doe")
    private String lastName;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    @Schema(description = "User's email address", example = "john.doe@example.com")
    private String email;
    
    @Pattern(regexp = "^[0-9]{6,10}$", message = "Employee ID must be 6-10 digits")
    @Schema(description = "Employee ID", example = "123456")
    private String employeeId;
    
    @Schema(description = "ID of the department user belongs to", 
            example = "550e8400-e29b-41d4-a716-446655440000")
    private String departmentId;
    
    @Schema(description = "User's job title", example = "Software Engineer")
    private String jobTitle;
    
    @Pattern(regexp = "^\\(?\\d{3}\\)?[- ]?\\d{3}[- ]?\\d{4}$", 
             message = "Phone number must be valid (e.g., 123-456-7890)")
    @Schema(description = "User's phone number", example = "123-456-7890")
    private String phoneNumber;
    
    @Schema(description = "Whether the user is active", example = "true")
    private Boolean active = true;
    
    @Schema(description = "List of role IDs assigned to the user")
    private List<String> roleIds;
}
