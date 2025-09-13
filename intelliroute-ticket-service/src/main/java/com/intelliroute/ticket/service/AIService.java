package com.intelliroute.ticket.service;

import com.intelliroute.common.model.Department;
import com.intelliroute.common.model.Ticket;
import com.intelliroute.common.model.User;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Service interface for AI-related operations in the ticket routing system.
 * Handles ticket classification, department suggestion, and user assignment.
 */
public interface AIService {
    
    /**
     * Classify a ticket to determine the most appropriate department.
     * @param ticket The ticket to classify
     * @return The suggested department, or null if no good match is found
     */
    Department classifyTicket(Ticket ticket);
    
    /**
     * Asynchronously classify a ticket to determine the most appropriate department.
     * @param ticket The ticket to classify
     * @return A CompletableFuture containing the suggested department
     */
    CompletableFuture<Department> classifyTicketAsync(Ticket ticket);
    
    /**
     * Suggest the most appropriate department for a ticket based on its content.
     * @param ticketId The ID of the ticket to analyze
     * @return The suggested department, or null if no good match is found
     */
    Department suggestDepartment(UUID ticketId);
    
    /**
     * Asynchronously suggest the most appropriate department for a ticket.
     * @param ticketId The ID of the ticket to analyze
     * @return A CompletableFuture containing the suggested department
     */
    CompletableFuture<Department> suggestDepartmentAsync(UUID ticketId);
    
    /**
     * Suggest the most appropriate user to assign a ticket to within a department.
     * @param ticketId The ID of the ticket to analyze
     * @param departmentId The ID of the department to find a user in
     * @return The suggested user, or null if no good match is found
     */
    User suggestAssignee(UUID ticketId, UUID departmentId);
    
    /**
     * Asynchronously suggest the most appropriate user to assign a ticket to.
     * @param ticketId The ID of the ticket to analyze
     * @param departmentId The ID of the department to find a user in
     * @return A CompletableFuture containing the suggested user
     */
    CompletableFuture<User> suggestAssigneeAsync(UUID ticketId, UUID departmentId);
    
    /**
     * Extract keywords from ticket content for better classification and search.
     * @param ticket The ticket to extract keywords from
     * @return A list of extracted keywords
     */
    List<String> extractKeywords(Ticket ticket);
    
    /**
     * Asynchronously extract keywords from ticket content.
     * @param ticket The ticket to extract keywords from
     * @return A CompletableFuture containing the list of extracted keywords
     */
    CompletableFuture<List<String>> extractKeywordsAsync(Ticket ticket);
    
    /**
     * Calculate the priority of a ticket based on its content and other factors.
     * @param ticket The ticket to analyze
     * @return The calculated priority (LOW, MEDIUM, HIGH, URGENT)
     */
    String calculatePriority(Ticket ticket);
    
    /**
     * Asynchronously calculate the priority of a ticket.
     * @param ticket The ticket to analyze
     * @return A CompletableFuture containing the calculated priority
     */
    CompletableFuture<String> calculatePriorityAsync(Ticket ticket);
}
