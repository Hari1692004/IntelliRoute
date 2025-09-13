package com.intelliroute.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "Response DTO for department operations")
public class DepartmentResponseDto extends BaseDto {
    
    @Schema(description = "Name of the department", example = "IT Support")
    private String name;
    
    @Schema(description = "Code of the department", example = "IT")
    private String code;
    
    @Schema(description = "Description of the department")
    private String description;
    
    @Schema(description = "Department head user")
    private UserDto head;
    
    @Schema(description = "Parent department")
    private DepartmentDto parentDepartment;
    
    @Schema(description = "Contact email for the department")
    private String contactEmail;
    
    @Schema(description = "Contact phone number for the department")
    private String contactPhone;
    
    @Schema(description = "Location of the department")
    private String location;
    
    @Schema(description = "Whether the department is active")
    private boolean active;
    
    @Schema(description = "List of sub-departments")
    private List<DepartmentDto> subDepartments;
    
    @Schema(description = "List of categories this department handles")
    private List<CategoryDto> categories;
    
    @Schema(description = "Number of users in this department")
    private int userCount;
    
    @Schema(description = "Number of open tickets assigned to this department")
    private int openTicketCount;
    
    @Schema(description = "Timestamp when the department was created")
    private LocalDateTime createdAt;
    
    @Schema(description = "Timestamp when the department was last updated")
    private LocalDateTime updatedAt;
}
