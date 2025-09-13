package com.intelliroute.ticket.repository;

import com.intelliroute.common.model.RoutingHistory;
import com.intelliroute.common.model.Ticket;
import com.intelliroute.common.repository.BaseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface RoutingHistoryRepository extends BaseRepository<RoutingHistory> {
    
    @Query("SELECT rh FROM RoutingHistory rh " +
           "JOIN FETCH rh.ticket t " +
           "LEFT JOIN FETCH rh.fromDepartment " +
           "LEFT JOIN FETCH rh.toDepartment " +
           "LEFT JOIN FETCH rh.assignedTo " +
           "WHERE t.id = :ticketId " +
           "ORDER BY rh.createdAt DESC")
    Page<RoutingHistory> findByTicketId(@Param("ticketId") UUID ticketId, Pageable pageable);
    
    @Query("SELECT rh FROM RoutingHistory rh " +
           "JOIN FETCH rh.ticket t " +
           "LEFT JOIN FETCH rh.fromDepartment " +
           "LEFT JOIN FETCH rh.toDepartment " +
           "LEFT JOIN FETCH rh.assignedTo " +
           "WHERE t.id = :ticketId " +
           "ORDER BY rh.createdAt DESC")
    Page<RoutingHistory> findLatestByTicketId(@Param("ticketId") UUID ticketId, Pageable pageable);
    
    @Query("SELECT rh FROM RoutingHistory rh " +
           "JOIN FETCH rh.ticket t " +
           "WHERE t.assignedDepartment.id = :departmentId " +
           "ORDER BY rh.createdAt DESC")
    Page<RoutingHistory> findByDepartmentId(@Param("departmentId") UUID departmentId, Pageable pageable);
    
    @Query("SELECT rh FROM RoutingHistory rh " +
           "JOIN FETCH rh.ticket t " +
           "WHERE rh.assignedTo.id = :userId " +
           "ORDER BY rh.createdAt DESC")
    Page<RoutingHistory> findByAssignedTo(@Param("userId") UUID userId, Pageable pageable);
    
    @Query("SELECT COUNT(rh) > 0 FROM RoutingHistory rh " +
           "WHERE rh.ticket = :ticket " +
           "AND rh.toDepartment.id = :departmentId " +
           "AND rh.assignedTo = :assignedTo")
    boolean existsByTicketAndDepartmentAndAssignee(
            @Param("ticket") Ticket ticket,
            @Param("departmentId") UUID departmentId,
            @Param("assignedTo") UUID assignedTo
    );
}
