package com.intelliroute.common.dto;

import com.intelliroute.common.enums.UserStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "Response DTO for user operations")
public class UserResponseDto extends BaseDto {
    
    @Schema(description = "User's first name", example = "John")
    private String firstName;
    
    @Schema(description = "User's last name", example = "Doe")
    private String lastName;
    
    @Schema(description = "User's full name", example = "John Doe")
    private String fullName;
    
    @Schema(description = "User's email address", example = "john.doe@example.com")
    private String email;
    
    @Schema(description = "Employee ID", example = "123456")
    private String employeeId;
    
    @Schema(description = "Department the user belongs to")
    private DepartmentDto department;
    
    @Schema(description = "User's job title", example = "Software Engineer")
    private String jobTitle;
    
    @Schema(description = "User's phone number", example = "123-456-7890")
    private String phoneNumber;
    
    @Schema(description = "User's status", example = "ACTIVE")
    private UserStatus status;
    
    @Schema(description = "Whether the user is active", example = "true")
    private boolean active;
    
    @Schema(description = "URL to user's profile picture")
    private String profilePictureUrl;
    
    @Schema(description = "Timestamp when the user was created")
    private LocalDateTime createdAt;
    
    @Schema(description = "Timestamp when the user was last updated")
    private LocalDateTime updatedAt;
    
    @Schema(description = "Timestamp of the user's last login")
    private LocalDateTime lastLoginAt;
    
    @Schema(description = "List of roles assigned to the user")
    private List<RoleDto> roles;
    
    @Schema(description = "User's permissions")
    private List<String> permissions;
    
    @Schema(description = "User's preferences as a JSON string")
    private String preferences;
}
