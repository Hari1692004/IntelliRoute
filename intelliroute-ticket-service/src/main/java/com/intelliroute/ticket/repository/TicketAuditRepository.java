package com.intelliroute.ticket.repository;

import com.intelliroute.ticket.model.TicketAudit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TicketAuditRepository extends JpaRepository<TicketAudit, Long> {
    
    /**
     * Find the first response time for a ticket in hours
     * @param ticketId The ID of the ticket
     * @return The time to first response in hours, or empty if no response found
     */
    @Query("""
        SELECT EXTRACT(EPOCH FROM (MIN(a.timestamp) - t.createdAt))/3600.0 
        FROM TicketAudit a 
        JOIN com.intelliroute.common.model.Ticket t ON a.ticketId = t.id 
        WHERE a.ticketId = :ticketId 
        AND a.eventType = 'RESPONSE' 
        AND a.timestamp >= t.createdAt
        GROUP BY t.id, t.createdAt
    """)
    Optional<Double> findFirstResponseTime(@Param("ticketId") String ticketId);
    
    /**
     * Count responses by ticket ID and event type
     * @param ticketId The ID of the ticket
     * @param eventType The type of event to count
     * @return The number of audit entries matching the criteria
     */
    long countByTicketIdAndEventType(String ticketId, String eventType);
}
