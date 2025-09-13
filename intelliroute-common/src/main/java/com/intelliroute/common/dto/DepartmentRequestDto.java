package com.intelliroute.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "Request DTO for creating or updating a department")
public class DepartmentRequestDto extends BaseDto {
    
    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must be less than 100 characters")
    @Schema(description = "Name of the department", example = "IT Support")
    private String name;
    
    @Size(max = 500, message = "Description must be less than 500 characters")
    @Schema(description = "Detailed description of the department", 
            example = "Handles all IT-related support requests including hardware, software, and network issues.")
    private String description;
    
    @Schema(description = "ID of the department head", 
            example = "550e8400-e29b-41d4-a716-446655440000")
    private String headId;
    
    @Schema(description = "ID of the parent department", 
            example = "550e8400-e29b-41d4-a716-446655440001")
    private String parentDepartmentId;
    
    @Schema(description = "Contact email for the department", 
            example = "it-support@example.com")
    private String contactEmail;
    
    @Schema(description = "Contact phone number for the department", 
            example = "+1-555-123-4567")
    private String contactPhone;
    
    @Schema(description = "Location of the department", 
            example = "Building A, Floor 3")
    private String location;
    
    @Schema(description = "List of category IDs associated with this department")
    private List<String> categoryIds;
    
    @Schema(description = "Whether the department is active", example = "true")
    private Boolean active = true;
}
