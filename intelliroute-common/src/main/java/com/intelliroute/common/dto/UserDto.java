package com.intelliroute.common.dto;

import com.intelliroute.common.model.Department;
import com.intelliroute.common.model.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDto extends BaseDto {
    
    @NotBlank(message = "Employee ID is required")
    @Size(max = 50, message = "Employee ID must not exceed 50 characters")
    private String employeeId;
    
    @NotBlank(message = "First name is required")
    @Size(max = 100, message = "First name must not exceed 100 characters")
    private String firstName;
    
    @NotBlank(message = "Last name is required")
    @Size(max = 100, message = "Last name must not exceed 100 characters")
    private String lastName;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    private String email;
    
    @Pattern(regexp = "^\\(?\\d{3}\\)?[- ]?\\d{3}[- ]?\\d{4}$", 
             message = "Phone number must be valid (e.g., 123-456-7890 or (123) 456-7890)")
    private String phoneNumber;
    
    private DepartmentDto department;
    private boolean active;
    
    public static UserDto fromEntity(User user) {
        if (user == null) {
            return null;
        }
        
        return UserDto.builder()
                .id(user.getId().toString())
                .employeeId(user.getEmployeeId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .department(DepartmentDto.fromEntity(user.getDepartment()))
                .active(user.isActive())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
    
    public User toEntity() {
        return User.builder()
                .employeeId(this.employeeId)
                .firstName(this.firstName)
                .lastName(this.lastName)
                .email(this.email)
                .department(this.department != null ? this.department.toEntity() : null)
                .active(this.active)
                .build();
    }
    
    public String getFullName() {
        return String.format("%s %s", firstName, lastName).trim();
    }
}
