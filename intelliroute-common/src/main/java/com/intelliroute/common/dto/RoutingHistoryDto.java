package com.intelliroute.common.dto;

import com.intelliroute.common.model.RoutingHistory;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoutingHistoryDto extends BaseDto {
    
    private TicketDto ticket;
    private DepartmentDto fromDepartment;
    private DepartmentDto toDepartment;
    private UserDto assignedTo;
    private String reason;
    private String routedBy;
    private boolean autoRouted;
    
    public static RoutingHistoryDto fromEntity(RoutingHistory routingHistory) {
        if (routingHistory == null) {
            return null;
        }
        
        return RoutingHistoryDto.builder()
                .id(routingHistory.getId().toString())
                .ticket(TicketDto.fromEntity(routingHistory.getTicket()))
                .fromDepartment(DepartmentDto.fromEntity(routingHistory.getFromDepartment()))
                .toDepartment(DepartmentDto.fromEntity(routingHistory.getToDepartment()))
                .assignedTo(UserDto.fromEntity(routingHistory.getAssignedTo()))
                .reason(routingHistory.getReason())
                .routedBy(routingHistory.getRoutedBy())
                .autoRouted(routingHistory.isAutoRouted())
                .createdAt(routingHistory.getCreatedAt())
                .updatedAt(routingHistory.getUpdatedAt())
                .build();
    }
    
    public RoutingHistory toEntity() {
        return RoutingHistory.builder()
                .ticket(this.ticket != null ? this.ticket.toEntity() : null)
                .fromDepartment(this.fromDepartment != null ? this.fromDepartment.toEntity() : null)
                .toDepartment(this.toDepartment != null ? this.toDepartment.toEntity() : null)
                .assignedTo(this.assignedTo != null ? this.assignedTo.toEntity() : null)
                .reason(this.reason)
                .routedBy(this.routedBy)
                .autoRouted(this.autoRouted)
                .build();
    }
}
