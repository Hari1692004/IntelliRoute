package com.intelliroute.common.dto.request;

import com.intelliroute.common.constants.TicketPriority;
import com.intelliroute.common.constants.TicketStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Request object for updating an existing ticket")
public class UpdateTicketRequest {
    
    @Size(max = 255, message = "Title must not exceed 255 characters")
    @Schema(description = "Updated title of the ticket", example = "Email access issue - URGENT")
    private String title;
    
    @Schema(description = "Updated description of the issue", 
            example = "Still unable to access email. This is affecting my work.")
    private String description;
    
    @Schema(description = "Updated status of the ticket", example = "IN_PROGRESS")
    private TicketStatus status;
    
    @Schema(description = "Updated priority level of the ticket", example = "HIGH")
    private TicketPriority priority;
    
    @Schema(description = "Updated department ID to assign this ticket to", 
            example = "123e4567-e89b-12d3-a456-426614174000")
    private String departmentId;
    
    @Schema(description = "Updated user ID to assign this ticket to (set to empty string to unassign)", 
            example = "123e4567-e89b-12d3-a456-426614174000")
    private String assigneeId;
    
    @Schema(description = "Additional notes or comments about the update", 
            example = "Issue escalated to network team for investigation.")
    private String comment;
    
    @Schema(description = "Reason for the update (required for status changes)", 
            example = "Issue requires network team's attention.")
    private String reason;
}
