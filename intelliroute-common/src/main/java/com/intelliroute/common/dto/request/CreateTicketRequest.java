package com.intelliroute.common.dto.request;

import com.intelliroute.common.constants.TicketPriority;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Request object for creating a new ticket")
public class CreateTicketRequest {
    
    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must not exceed 255 characters")
    @Schema(description = "Title of the ticket", example = "Cannot access email", required = true)
    private String title;
    
    @NotBlank(message = "Description is required")
    @Schema(description = "Detailed description of the issue", 
            example = "I am unable to access my email account since this morning.", 
            required = true)
    private String description;
    
    @Schema(description = "Priority level of the ticket", example = "MEDIUM")
    private TicketPriority priority = TicketPriority.MEDIUM;
    
    @Schema(description = "ID of the department to assign this ticket to (optional)", 
            example = "123e4567-e89b-12d3-a456-426614174000")
    private String departmentId;
    
    @Schema(description = "ID of the user to assign this ticket to (optional)", 
            example = "123e4567-e89b-12d3-a456-426614174000")
    private String assigneeId;
}
