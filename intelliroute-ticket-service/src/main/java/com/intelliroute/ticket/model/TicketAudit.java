package com.intelliroute.ticket.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "ticket_audit")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TicketAudit {
    
    public static final String EVENT_TYPE_STATUS_CHANGE = "STATUS_CHANGE";
    public static final String EVENT_TYPE_ASSIGNMENT_CHANGE = "ASSIGNMENT_CHANGE";
    public static final String EVENT_TYPE_RESPONSE = "RESPONSE";
    public static final String EVENT_TYPE_PRIORITY_CHANGE = "PRIORITY_CHANGE";
    public static final String EVENT_TYPE_DEPARTMENT_CHANGE = "DEPARTMENT_CHANGE";
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "ticket_id", nullable = false)
    private String ticketId;
    
    @Column(name = "event_type", nullable = false)
    private String eventType;
    
    @Column(name = "old_value")
    private String oldValue;
    
    @Column(name = "new_value")
    private String newValue;
    
    @Column(name = "user_id")
    private String userId;
    
    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;
    
    @Column(name = "details", columnDefinition = "TEXT")
    private String details;
    
    public TicketAudit(String ticketId, String eventType, String oldValue, String newValue, String userId, String details) {
        this.ticketId = ticketId;
        this.eventType = eventType;
        this.oldValue = oldValue;
        this.newValue = newValue;
        this.userId = userId;
        this.timestamp = LocalDateTime.now();
        this.details = details;
    }
}
