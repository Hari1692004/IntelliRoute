package com.intelliroute.ticket.service;

import com.intelliroute.common.model.Department;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Service for asynchronously classifying tickets and suggesting departments.
 */
public interface ClassificationService {
    
    /**
     * Asynchronously classifies a ticket and suggests the most appropriate department.
     * 
     * @param ticketId The ID of the ticket to classify
     * @return A CompletableFuture that will be completed with the suggested department
     */
    CompletableFuture<Department> classifyTicketAsync(UUID ticketId);
    
    /**
     * Classifies a ticket and suggests the most appropriate department.
     * 
     * @param ticketId The ID of the ticket to classify
     * @return The suggested department, or null if no department could be determined
     */
    Department classifyTicket(UUID ticketId);
}
