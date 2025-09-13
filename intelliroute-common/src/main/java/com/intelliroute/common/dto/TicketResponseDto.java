package com.intelliroute.common.dto;

import com.intelliroute.common.enums.TicketPriority;
import com.intelliroute.common.enums.TicketStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "Response DTO for ticket operations")
public class TicketResponseDto extends BaseDto {
    
    @Schema(description = "Title of the ticket", example = "Unable to access email")
    private String title;
    
    @Schema(description = "Description of the issue")
    private String description;
    
    @Schema(description = "Current status of the ticket", example = "OPEN")
    private TicketStatus status;
    
    @Schema(description = "Priority level of the ticket", example = "HIGH")
    private TicketPriority priority;
    
    @Schema(description = "User who created the ticket")
    private UserDto createdBy;
    
    @Schema(description = "User assigned to the ticket")
    private UserDto assignedTo;
    
    @Schema(description = "Department responsible for the ticket")
    private DepartmentDto department;
    
    @Schema(description = "Category of the ticket")
    private CategoryDto category;
    
    @Schema(description = "Tags for better categorization")
    private List<String> tags;
    
    @Schema(description = "Timestamp when the ticket was created")
    private LocalDateTime createdAt;
    
    @Schema(description = "Timestamp when the ticket was last updated")
    private LocalDateTime updatedAt;
    
    @Schema(description = "Timestamp when the ticket was resolved")
    private LocalDateTime resolvedAt;
    
    @Schema(description = "Timestamp when the ticket was closed")
    private LocalDateTime closedAt;
    
    @Schema(description = "Resolution details if the ticket is resolved")
    private String resolution;
    
    @Schema(description = "Whether the ticket is archived")
    private boolean archived;
}
