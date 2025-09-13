package com.intelliroute.ticket.repository;

import com.intelliroute.common.constants.TicketPriority;
import com.intelliroute.common.constants.TicketStatus;
import com.intelliroute.common.model.Ticket;
import com.intelliroute.common.model.User;
import com.intelliroute.common.repository.BaseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TicketRepository extends BaseRepository<Ticket, UUID> {
    
    @Query("SELECT t FROM Ticket t LEFT JOIN FETCH t.assignedTo LEFT JOIN FETCH t.assignedDepartment WHERE t.id = :id")
    Optional<Ticket> findByIdWithDetails(@Param("id") UUID id);
    
    Page<Ticket> findByStatus(TicketStatus status, Pageable pageable);
    
    Page<Ticket> findByPriority(TicketPriority priority, Pageable pageable);
    
    Page<Ticket> findByAssignedTo(User assignedTo, Pageable pageable);
    
    Page<Ticket> findByAssignedDepartmentId(UUID departmentId, Pageable pageable);
    
    @Query("SELECT t FROM Ticket t WHERE " +
           "(:status IS NULL OR t.status = :status) AND " +
           "(:priority IS NULL OR t.priority = :priority) AND " +
           "(:departmentId IS NULL OR t.assignedDepartment.id = :departmentId) AND " +
           "(:assignedToId IS NULL OR t.assignedTo.id = :assignedToId) AND " +
           "(LOWER(t.title) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(t.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<Ticket> searchTickets(
            @Param("status") TicketStatus status,
            @Param("priority") TicketPriority priority,
            @Param("departmentId") UUID departmentId,
            @Param("assignedToId") UUID assignedToId,
            @Param("searchTerm") String searchTerm,
            Pageable pageable
    );
    
    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.assignedTo = :user AND t.status = 'OPEN'")
    long countOpenTicketsByAssignee(@Param("user") User user);
    
    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.assignedDepartment.id = :departmentId AND t.status = 'OPEN'")
    long countOpenTicketsByDepartment(@Param("departmentId") UUID departmentId);
    
    // Analytics queries
    @Query("SELECT t.status, COUNT(t) FROM Ticket t GROUP BY t.status")
    List<Object[]> countByStatus();
    
    @Query("SELECT t.priority, COUNT(t) FROM Ticket t GROUP BY t.priority")
    List<Object[]> countByPriority();
    
    @Query("SELECT t.assignedDepartment, COUNT(t) FROM Ticket t GROUP BY t.assignedDepartment")
    List<Object[]> countByDepartment();
    
    @Query("SELECT t.assignedTo, COUNT(t) FROM Ticket t WHERE t.assignedTo IS NOT NULL GROUP BY t.assignedTo")
    List<Object[]> countByAssignee();
    
    @Query("SELECT AVG(EXTRACT(EPOCH FROM (t.resolvedAt - t.createdAt))/3600.0) FROM Ticket t WHERE t.status = 'RESOLVED'")
    Double findAverageResolutionTime();
    
    @Query("""
        SELECT AVG(EXTRACT(EPOCH FROM (r.timestamp - t.createdAt))/3600.0) 
        FROM TicketAudit r 
        JOIN Ticket t ON r.ticketId = t.id 
        WHERE r.eventType = 'RESPONSE' 
        AND r.timestamp = (
            SELECT MIN(r2.timestamp) 
            FROM TicketAudit r2 
            WHERE r2.ticketId = t.id 
            AND r2.eventType = 'RESPONSE'
        )
    """)
    Double findAverageResponseTime();
    
    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.createdAt BETWEEN :startDate AND :endDate")
    long countByCreatedAtBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.status = 'RESOLVED' AND t.resolvedAt BETWEEN :startDate AND :endDate")
    long countByStatusAndResolvedAtBetween(
        @Param("status") TicketStatus status, 
        @Param("startDate") LocalDateTime startDate, 
        @Param("endDate") LocalDateTime endDate
    );
    
    @Query("""
        SELECT FUNCTION('date', t.createdAt) as date, COUNT(t) 
        FROM Ticket t 
        WHERE t.createdAt BETWEEN :startDate AND :endDate 
        GROUP BY FUNCTION('date', t.createdAt)
    """)
    List<Object[]> countCreatedByDay(
        @Param("startDate") LocalDateTime startDate, 
        @Param("endDate") LocalDateTime endDate
    );
    
    @Query("""
        SELECT FUNCTION('date', t.resolvedAt) as date, COUNT(t) 
        FROM Ticket t 
        WHERE t.status = 'RESOLVED' 
        AND t.resolvedAt BETWEEN :startDate AND :endDate 
        GROUP BY FUNCTION('date', t.resolvedAt)
    """)
    List<Object[]> countResolvedByDay(
        @Param("startDate") LocalDateTime startDate, 
        @Param("endDate") LocalDateTime endDate
    );
    
    @Query("""
        SELECT FUNCTION('date', t.closedAt) as date, COUNT(t) 
        FROM Ticket t 
        WHERE t.status = 'CLOSED' 
        AND t.closedAt BETWEEN :startDate AND :endDate 
        GROUP BY FUNCTION('date', t.closedAt)
    """)
    List<Object[]> countClosedByDay(
        @Param("startDate") LocalDateTime startDate, 
        @Param("endDate") LocalDateTime endDate
    );
    
    @Query("SELECT EXTRACT(HOUR FROM t.createdAt) as hour, COUNT(t) FROM Ticket t GROUP BY EXTRACT(HOUR FROM t.createdAt)")
    List<Object[]> countByHourOfDay();
    
    @Query("SELECT EXTRACT(DOW FROM t.createdAt) as dayOfWeek, COUNT(t) FROM Ticket t GROUP BY EXTRACT(DOW FROM t.createdAt)")
    List<Object[]> countByDayOfWeek();
    
    @Query("SELECT t.createdBy, COUNT(t) FROM Ticket t GROUP BY t.createdBy ORDER BY COUNT(t) DESC")
    Page<Object[]> findTopSubmitters(Pageable pageable);
    
    @Query("SELECT t.status, AVG(EXTRACT(EPOCH FROM (CURRENT_TIMESTAMP - t.createdAt))/86400.0) FROM Ticket t GROUP BY t.status")
    List<Object[]> findAverageAgeByStatus();
    
    @Query("SELECT FUNCTION('to_char', t.createdAt, 'YYYY-MM-DD'), COUNT(t) FROM Ticket t GROUP BY FUNCTION('to_char', t.createdAt, 'YYYY-MM-DD')")
    List<Object[]> countByDay();
    
    @Query("SELECT FUNCTION('to_char', t.createdAt, 'IYYY-IW'), COUNT(t) FROM Ticket t GROUP BY FUNCTION('to_char', t.createdAt, 'IYYY-IW')")
    List<Object[]> countByWeek();
    
    @Query("SELECT FUNCTION('to_char', t.createdAt, 'YYYY-MM'), COUNT(t) FROM Ticket t GROUP BY FUNCTION('to_char', t.createdAt, 'YYYY-MM')")
    List<Object[]> countByMonth();
    
    @Query("SELECT CONCAT(EXTRACT(YEAR FROM t.createdAt), '-Q', EXTRACT(QUARTER FROM t.createdAt)), COUNT(t) FROM Ticket t GROUP BY CONCAT(EXTRACT(YEAR FROM t.createdAt), '-Q', EXTRACT(QUARTER FROM t.createdAt))")
    List<Object[]> countByQuarter();
    
    @Query("SELECT EXTRACT(YEAR FROM t.createdAt), COUNT(t) FROM Ticket t GROUP BY EXTRACT(YEAR FROM t.createdAt)")
    List<Object[]> countByYear();
    
    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.createdAt < :date")
    long countByCreatedAtBefore(@Param("date") LocalDateTime date);
    
    @Query("SELECT EXTRACT(EPOCH FROM (t.resolvedAt - t.createdAt))/3600.0 FROM Ticket t WHERE t.id = :ticketId")
    Optional<Double> findResolutionTime(@Param("ticketId") String ticketId);
    
    /**
     * Calculates the average response time in hours for tickets assigned to a specific user
     * @param userId The ID of the user
     * @return Average response time in hours, or null if no data available
     */
    @Query("SELECT AVG(TIMESTAMPDIFF(HOUR, t.createdAt, t.updatedAt)) " +
           "FROM Ticket t " +
           "WHERE t.assignedTo.id = :userId " +
           "AND t.status = 'CLOSED' " +
           "AND t.createdAt IS NOT NULL " +
           "AND t.updatedAt > t.createdAt")
    Double findAverageResponseTimeByUser(@Param("userId") UUID userId);
    
    /**
     * Counts the number of tickets assigned to a user that are not in a closed state
     */
    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.assignedTo = :user AND t.status <> 'CLOSED'")
    long countByAssignedToAndStatusNot(@Param("user") User user, @Param("status") TicketStatus status);
}
