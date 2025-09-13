package com.intelliroute.ticket.service;

import com.intelliroute.common.dto.TicketDto;
import com.intelliroute.common.model.Department;
import com.intelliroute.common.model.User;

import java.util.UUID;

/**
 * Service for managing ticket assignments and routing.
 */
public interface TicketAssignmentService {

    /**
     * Automatically assign a ticket to the most appropriate department and user.
     * @param ticketId The ID of the ticket to assign
     * @return The updated ticket DTO
     */
    TicketDto autoAssignTicket(UUID ticketId);
    
    /**
     * Manually assign a ticket to a specific department.
     * @param ticketId The ID of the ticket to assign
     * @param departmentId The ID of the department to assign to
     * @param comment Optional comment for the assignment
     * @return The updated ticket DTO
     */
    TicketDto assignToDepartment(UUID ticketId, UUID departmentId, String comment);
    
    /**
     * Manually assign a ticket to a specific user.
     * @param ticketId The ID of the ticket to assign
     * @param userId The ID of the user to assign to
     * @param comment Optional comment for the assignment
     * @return The updated ticket DTO
     */
    TicketDto assignToUser(UUID ticketId, UUID userId, String comment);
    
    /**
     * Reassign a ticket to a different department or user.
     * @param ticketId The ID of the ticket to reassign
     * @param departmentId The ID of the new department (can be null to keep current)
     * @param userId The ID of the new user (can be null to unassign from current user)
     * @param comment Optional comment for the reassignment
     * @return The updated ticket DTO
     */
    TicketDto reassignTicket(UUID ticketId, UUID departmentId, UUID userId, String comment);
    
    /**
     * Unassign a ticket from its current assignee.
     * @param ticketId The ID of the ticket to unassign
     * @param comment Optional comment for the unassignment
     * @return The updated ticket DTO
     */
    TicketDto unassignTicket(UUID ticketId, String comment);
    
    /**
     * Escalate a ticket to a higher level of support.
     * @param ticketId The ID of the ticket to escalate
     * @param comment Optional comment for the escalation
     * @return The updated ticket DTO
     */
    TicketDto escalateTicket(UUID ticketId, String comment);
    
    /**
     * Get the suggested department for a ticket.
     * @param ticketId The ID of the ticket to analyze
     * @return The suggested department, or null if no good match is found
     */
    Department getSuggestedDepartment(UUID ticketId);
    
    /**
     * Get the suggested user to assign a ticket to within a department.
     * @param ticketId The ID of the ticket to analyze
     * @param departmentId The ID of the department to find a user in
     * @return The suggested user, or null if no good match is found
     */
    User getSuggestedAssignee(UUID ticketId, UUID departmentId);
}
