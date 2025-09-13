package com.intelliroute.ticket.service;

import com.intelliroute.common.dto.TicketDto;
import com.intelliroute.common.enums.TicketStatus;

import java.util.UUID;

/**
 * Service for managing ticket workflows and status transitions.
 */
public interface TicketWorkflowService {

    /**
     * Update the status of a ticket.
     * @param ticketId The ID of the ticket to update
     * @param status The new status
     * @param comment Optional comment for the status change
     * @return The updated ticket DTO
     */
    TicketDto updateStatus(UUID ticketId, String status, String comment);
    
    /**
     * Reopen a closed or resolved ticket.
     * @param ticketId The ID of the ticket to reopen
     * @param comment Optional comment for reopening
     * @return The updated ticket DTO
     */
    TicketDto reopenTicket(UUID ticketId, String comment);
    
    /**
     * Close a ticket.
     * @param ticketId The ID of the ticket to close
     * @param resolution Optional resolution details
     * @param comment Optional comment for closing
     * @return The updated ticket DTO
     */
    TicketDto closeTicket(UUID ticketId, String resolution, String comment);
    
    /**
     * Resolve a ticket.
     * @param ticketId The ID of the ticket to resolve
     * @param resolution Details of the resolution
     * @param comment Optional comment for resolution
     * @return The updated ticket DTO
     */
    TicketDto resolveTicket(UUID ticketId, String resolution, String comment);
    
    /**
     * Put a ticket on hold.
     * @param ticketId The ID of the ticket to put on hold
     * @param reason Reason for putting on hold
     * @param comment Optional comment
     * @return The updated ticket DTO
     */
    TicketDto putOnHold(UUID ticketId, String reason, String comment);
    
    /**
     * Reassign a ticket to a different department or user.
     * @param ticketId The ID of the ticket to reassign
     * @param departmentId The ID of the new department (null to keep current)
     * @param userId The ID of the new user (null to unassign)
     * @param comment Reason for reassignment
     * @return The updated ticket DTO
     */
    TicketDto reassignTicket(UUID ticketId, UUID departmentId, UUID userId, String comment);
    
    /**
     * Add a comment to a ticket.
     * @param ticketId The ID of the ticket to comment on
     * @param comment The comment text
     * @param isInternal Whether the comment is internal (not visible to requester)
     * @return The updated ticket DTO
     */
    TicketDto addComment(UUID ticketId, String comment, boolean isInternal);
    
    /**
     * Get the next valid statuses for a ticket based on its current state.
     * @param ticketId The ID of the ticket
     * @return Array of valid next statuses
     */
    TicketStatus[] getNextValidStatuses(UUID ticketId);
    
    /**
     * Check if a status transition is valid.
     * @param currentStatus The current status
     * @param newStatus The desired new status
     * @return true if the transition is valid, false otherwise
     */
    boolean isValidTransition(TicketStatus currentStatus, TicketStatus newStatus);
}
