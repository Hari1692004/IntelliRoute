package com.intelliroute.common.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "routing_history")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoutingHistory extends BaseEntity {

    @NotNull(message = "Ticket is required")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ticket_id", foreignKey = @ForeignKey(name = "fk_routing_ticket"), nullable = false)
    private Ticket ticket;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_department_id", foreignKey = @ForeignKey(name = "fk_routing_from_dept"))
    private Department fromDepartment;

    @NotNull(message = "Target department is required")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "to_department_id", foreignKey = @ForeignKey(name = "fk_routing_to_dept"), nullable = false)
    private Department toDepartment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to", foreignKey = @ForeignKey(name = "fk_routing_assignee"))
    private User assignedTo;

    @Column(columnDefinition = "TEXT")
    private String reason;

    @Column(name = "routed_by", nullable = false, length = 100)
    private String routedBy;

    @Column(name = "is_auto_routed", nullable = false)
    @Builder.Default
    private boolean autoRouted = true;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RoutingHistory that)) return false;
        return this.getId() != null && this.getId().equals(that.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "RoutingHistory{" +
               "id=" + getId() +
               ", ticketId=" + (ticket != null ? ticket.getId() : null) +
               ", fromDepartmentId=" + (fromDepartment != null ? fromDepartment.getId() : null) +
               ", toDepartmentId=" + (toDepartment != null ? toDepartment.getId() : null) +
               ", assignedToId=" + (assignedTo != null ? assignedTo.getId() : null) +
               ", autoRouted=" + autoRouted +
               '}';
    }
}
