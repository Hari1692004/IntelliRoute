package com.intelliroute.common.dto;

import com.intelliroute.common.enums.TicketPriority;
import com.intelliroute.common.validation.ValidUUID;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.validation.groups.Default;
import lombok.Data;

import java.util.List;
import java.util.Set;

/**
 * Request DTO for creating or updating a ticket.
 * Uses validation groups to apply different validation rules for create and update operations.
 */
@Data
@Schema(description = "Request DTO for creating or updating a ticket")
public class TicketRequestDto extends BaseDto {

    public interface CreateValidationGroup {}
    public interface UpdateValidationGroup {}
    
    @NotBlank(message = "{validation.ticket.title.required}", groups = {Default.class, CreateValidationGroup.class})
    @Size(min = 5, max = 200, message = "{validation.ticket.title.size}", 
          groups = {Default.class, CreateValidationGroup.class, UpdateValidationGroup.class})
    @Pattern(regexp = "^[\p{L}0-9\s.,!?-]*$", message = "{validation.ticket.title.invalid}",
           groups = {Default.class, CreateValidationGroup.class, UpdateValidationGroup.class})
    @Schema(description = "Title of the ticket", example = "Unable to access email", requiredMode = Schema.RequiredMode.REQUIRED)
    private String title;
    
    @NotBlank(message = "{validation.ticket.description.required}", 
             groups = {Default.class, CreateValidationGroup.class})
    @Size(min = 10, max = 5000, message = "{validation.ticket.description.size}",
          groups = {Default.class, CreateValidationGroup.class, UpdateValidationGroup.class})
    @Schema(description = "Detailed description of the issue", 
            example = "I've been unable to access my email since yesterday. Getting authentication error.",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String description;
    
    @NotNull(message = "{validation.ticket.priority.required}", 
             groups = {Default.class, CreateValidationGroup.class})
    @Schema(description = "Priority of the ticket", example = "HIGH", 
            requiredMode = Schema.RequiredMode.REQUIRED)
    private TicketPriority priority;
    
    @ValidUUID(message = "{validation.category.id.invalid}", 
              groups = {Default.class, CreateValidationGroup.class, UpdateValidationGroup.class})
    @Schema(description = "ID of the category this ticket belongs to", 
            example = "550e8400-e29b-41d4-a716-446655440000")
    private String categoryId;
    
    @ValidUUID(message = "{validation.department.id.invalid}",
              groups = {Default.class, UpdateValidationGroup.class})
    @Schema(description = "ID of the department this ticket is assigned to", 
            example = "550e8400-e29b-41d4-a716-446655440001")
    private String departmentId;
    
    @ValidUUID(message = "{validation.user.id.invalid}",
              groups = {Default.class, UpdateValidationGroup.class})
    @Schema(description = "ID of the user this ticket is assigned to", 
            example = "550e8400-e29b-41d4-a716-446655440002")
    private String assignedToId;
    
    @Size(max = 10, message = "{validation.ticket.tags.size}",
          groups = {Default.class, CreateValidationGroup.class, UpdateValidationGroup.class})
    @ArraySchema(schema = @Schema(description = "Tag for categorization", example = "email"), 
                maxItems = 10)
    private Set<@Size(max = 20, message = "{validation.ticket.tag.size}") 
               @Pattern(regexp = "^[a-zA-Z0-9-_]+", message = "{validation.ticket.tag.invalid}") 
               String> tags;
}
