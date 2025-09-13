package com.intelliroute.common.dto;

import com.intelliroute.common.constants.TicketPriority;
import com.intelliroute.common.constants.TicketStatus;
import com.intelliroute.common.model.Ticket;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TicketDto extends BaseDto {
    
    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must not exceed 255 characters")
    private String title;
    
    @NotBlank(message = "Description is required")
    private String description;
    
    @NotNull(message = "Status is required")
    private TicketStatus status;
    
    @NotNull(message = "Priority is required")
    private TicketPriority priority;
    
    @NotNull(message = "Created by is required")
    private UserDto createdBy;
    
    private UserDto assignedTo;
    private DepartmentDto assignedDepartment;
    private String resolutionNotes;
    private LocalDateTime closedAt;
    private List<RoutingHistoryDto> routingHistory;
    
    public static TicketDto fromEntity(Ticket ticket) {
        if (ticket == null) {
            return null;
        }
        
        return TicketDto.builder()
                .id(ticket.getId().toString())
                .title(ticket.getTitle())
                .description(ticket.getDescription())
                .status(ticket.getStatus())
                .priority(ticket.getPriority())
                .createdBy(UserDto.fromEntity(ticket.getCreatedBy()))
                .assignedTo(UserDto.fromEntity(ticket.getAssignedTo()))
                .assignedDepartment(DepartmentDto.fromEntity(ticket.getAssignedDepartment()))
                .resolutionNotes(ticket.getResolutionNotes())
                .closedAt(ticket.getClosedAt())
                .createdAt(ticket.getCreatedAt())
                .updatedAt(ticket.getUpdatedAt())
                .build();
    }
    
    public Ticket toEntity() {
        return Ticket.builder()
                .title(this.title)
                .description(this.description)
                .status(this.status)
                .priority(this.priority)
                .createdBy(this.createdBy != null ? this.createdBy.toEntity() : null)
                .assignedTo(this.assignedTo != null ? this.assignedTo.toEntity() : null)
                .assignedDepartment(this.assignedDepartment != null ? this.assignedDepartment.toEntity() : null)
                .resolutionNotes(this.resolutionNotes)
                .build();
    }
}
