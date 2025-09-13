package com.intelliroute.ticket.service;

import com.intelliroute.common.dto.TicketDto;
import com.intelliroute.common.model.Department;
import com.intelliroute.common.model.User;

import java.util.UUID;

public interface RoutingService {
    
    /**
     * Automatically routes a ticket to the most appropriate department based on its content
     * @param ticketId The ID of the ticket to route
     * @param comment Optional comment for the routing history
     * @return The updated ticket DTO
     */
    TicketDto autoRouteTicket(UUID ticketId, String comment);
    
    /**
     * Manually overrides the automatic routing and assigns to a specific department
     * @param ticketId The ID of the ticket to route
     * @param departmentId The ID of the target department
     * @param comment Reason for the manual override
     * @return The updated ticket DTO
     */
    TicketDto manualRouteToDepartment(UUID ticketId, UUID departmentId, String comment);
    
    /**
     * Manually assigns a ticket to a specific user
     * @param ticketId The ID of the ticket to assign
     * @param userId The ID of the user to assign to
     * @param comment Reason for the manual assignment
     * @return The updated ticket DTO
     */
    TicketDto manualAssignToUser(UUID ticketId, UUID userId, String comment);
    
    /**
     * Finds the most appropriate department for a ticket based on its content
     * @param ticketId The ID of the ticket to analyze
     * @return The suggested department, or null if no good match is found
     */
    Department suggestDepartment(UUID ticketId);
    
    /**
     * Finds the most appropriate user to assign a ticket to within a department
     * @param ticketId The ID of the ticket to analyze
     * @param departmentId The ID of the department to find a user in
     * @return The suggested user, or null if no good match is found
     */
    User suggestAssignee(UUID ticketId, UUID departmentId);
}
