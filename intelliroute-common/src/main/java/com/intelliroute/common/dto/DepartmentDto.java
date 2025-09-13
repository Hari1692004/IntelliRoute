package com.intelliroute.common.dto;

import com.intelliroute.common.model.Department;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DepartmentDto extends BaseDto {
    
    @NotBlank(message = "Department name is required")
    @Size(max = 100, message = "Department name must not exceed 100 characters")
    private String name;
    
    private String description;
    private boolean active;
    
    public static DepartmentDto fromEntity(Department department) {
        if (department == null) {
            return null;
        }
        
        return DepartmentDto.builder()
                .id(department.getId().toString())
                .name(department.getName())
                .description(department.getDescription())
                .active(department.isActive())
                .createdAt(department.getCreatedAt())
                .updatedAt(department.getUpdatedAt())
                .build();
    }
    
    public Department toEntity() {
        return Department.builder()
                .name(this.name)
                .description(this.description)
                .active(this.active)
                .build();
    }
}
