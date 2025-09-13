package com.intelliroute.ticket.service.impl;

import com.intelliroute.common.dto.TicketDto;
import com.intelliroute.common.enums.TicketStatus;
import com.intelliroute.common.exception.ResourceNotFoundException;
import com.intelliroute.common.model.Department;
import com.intelliroute.common.model.Ticket;
import com.intelliroute.common.model.User;
import com.intelliroute.common.model.RoutingHistory;
import com.intelliroute.common.repository.DepartmentRepository;
import com.intelliroute.common.repository.TicketRepository;
import com.intelliroute.common.repository.UserRepository;
import com.intelliroute.ticket.service.ClassificationService;
import com.intelliroute.ticket.service.RoutingService;
import com.intelliroute.ticket.service.TicketService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;

@Slf4j
@Service
@RequiredArgsConstructor
public class RoutingServiceImpl implements RoutingService {

    private final TicketService ticketService;
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final ClassificationService classificationService;

    @Override
    @Transactional
    public TicketDto autoRouteTicket(UUID ticketId, String comment) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", "id", ticketId.toString()));
        
        // Don't route tickets that are already closed
        if (ticket.getStatus() == TicketStatus.CLOSED || ticket.getStatus() == TicketStatus.RESOLVED) {
            return ticketService.getById(ticketId);
        }
        
        // Find the most appropriate department
        Department suggestedDepartment = suggestDepartment(ticketId);
        if (suggestedDepartment == null) {
            log.warn("Could not determine appropriate department for ticket {}", ticketId);
            return ticketService.getById(ticketId);
        }
        
        // If ticket is already assigned to this department, no need to change
        if (suggestedDepartment.equals(ticket.getDepartment())) {
            log.debug("Ticket {} is already assigned to department {}", ticketId, suggestedDepartment.getName());
            return ticketService.getById(ticketId);
        }
        
        // Assign to department
        ticket = ticketRepository.save(updateTicketDepartment(ticket, suggestedDepartment, 
                comment != null ? comment : "Automatically routed to " + suggestedDepartment.getName()));
        
        // Find the most appropriate user in the department
        User suggestedUser = suggestAssignee(ticketId, suggestedDepartment.getId());
        if (suggestedUser != null) {
            ticket = ticketRepository.save(assignTicketToUser(ticket, suggestedUser, 
                    "Automatically assigned to " + suggestedUser.getFullName()));
        }
        
        return ticketService.getById(ticketId);
    }
    
    @Override
    @Transactional
    public TicketDto manualRouteToDepartment(UUID ticketId, UUID departmentId, String comment) {
        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", departmentId.toString()));
        
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", "id", ticketId.toString()));
        
        // Only update if department is different
        if (!department.equals(ticket.getDepartment())) {
            ticket = ticketRepository.save(updateTicketDepartment(ticket, department, 
                    comment != null ? comment : "Manually routed to " + department.getName()));
            
            // Clear assigned user when changing departments
            if (ticket.getAssignedTo() != null) {
                ticket = ticketRepository.save(clearTicketAssignment(ticket, 
                        "Cleared assignment due to department change"));
            }
        }
        
        return ticketService.getById(ticketId);
    }
    
    @Override
    @Transactional
    public TicketDto manualAssignToUser(UUID ticketId, UUID userId, String comment) {
        User user = userRepository.findByIdAndIsActiveTrue(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId.toString()));
        
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", "id", ticketId.toString()));
        
        // Only update if user is different
        if (!user.equals(ticket.getAssignedTo())) {
            // Update department if different
            if (ticket.getDepartment() == null || !ticket.getDepartment().equals(user.getDepartment())) {
                ticket = ticketRepository.save(updateTicketDepartment(ticket, user.getDepartment(), 
                        "Updated department to match assigned user's department"));
            }
            
            ticket = ticketRepository.save(assignTicketToUser(ticket, user, 
                    comment != null ? comment : "Manually assigned to " + user.getFullName()));
        }
        
        return ticketService.getById(ticketId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Department suggestDepartment(UUID ticketId) {
        return classificationService.classifyTicket(ticketId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public User suggestAssignee(UUID ticketId, UUID departmentId) {
        // Get the ticket to analyze its requirements
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", "id", ticketId.toString()));
                
        // Get active users in the department with their current workload
        List<User> departmentUsers = userRepository.findByDepartmentIdAndIsActiveTrue(departmentId);
        if (departmentUsers.isEmpty()) {
            return null;
        }
        
        // Get ticket keywords for skill matching
        Set<String> ticketKeywords = extractKeywords(ticket);
        
        // Score each user based on multiple factors
        return departmentUsers.stream()
                .filter(User::isAvailable) // Only consider available users
                .map(user -> {
                    // Calculate workload score (lower is better)
                    long openTickets = ticketRepository.countByAssignedToAndStatusNot(
                            user, TicketStatus.CLOSED);
                    double workloadScore = calculateWorkloadScore(openTickets);
                    
                    // Calculate skill match score (higher is better)
                    double skillMatchScore = calculateSkillMatchScore(user, ticketKeywords);
                    
                    // Calculate response time score (lower is better)
                    double responseTimeScore = calculateResponseTimeScore(user);
                    
                    // Calculate final score (weighted average)
                    double finalScore = (workloadScore * 0.4) + 
                                      (skillMatchScore * 0.4) + 
                                      (responseTimeScore * 0.2);
                    
                    return Map.entry(user, finalScore);
                })
                .max(Comparator.comparingDouble(Map.Entry::getValue))
                .map(Map.Entry::getKey)
                .orElseGet(() -> {
                    // Fallback to simple round-robin if no user scores well
                    return departmentUsers.stream()
                            .min(Comparator.comparingLong(user -> 
                                    ticketRepository.countByAssignedToAndStatusNot(user, TicketStatus.CLOSED)))
                            .orElse(null);
                });
    }
    
    /**
     * Extracts keywords from ticket for skill matching
     */
    private Set<String> extractKeywords(Ticket ticket) {
        // Simple keyword extraction - in a real implementation, consider using NLP
        Set<String> keywords = new HashSet<>();
        
        // Add words from title and description (basic implementation)
        String text = (ticket.getTitle() + " " + ticket.getDescription()).toLowerCase();
        text = text.replaceAll("[^a-z0-9 ]", ""); // Remove special chars
        
        // Add all words longer than 3 characters as keywords
        for (String word : text.split("\\s+")) {
            if (word.length() > 3) {
                keywords.add(word);
            }
        }
        
        return keywords;
    }
    
    /**
     * Calculates a workload score (0.0 to 1.0, higher is better)
     */
    private double calculateWorkloadScore(long openTickets) {
        // Sigmoid function to normalize the workload score
        // At 0 tickets: ~1.0, at 10 tickets: ~0.5, at 20+ tickets: approaches 0.0
        return 1.0 / (1.0 + Math.exp(0.5 * (openTickets - 5)));
    }
    
    /**
     * Calculates skill match score (0.0 to 1.0, higher is better)
     */
    private double calculateSkillMatchScore(User user, Set<String> ticketKeywords) {
        if (ticketKeywords.isEmpty() || user.getSkills() == null || user.getSkills().isEmpty()) {
            return 0.5; // Neutral score if no keywords or skills
        }
        
        // Count matching keywords
        long matches = user.getSkills().stream()
                .map(String::toLowerCase)
                .filter(ticketKeywords::contains)
                .count();
                
        // Normalize by number of keywords
        return Math.min(1.0, (double) matches / ticketKeywords.size());
    }
    
    /**
     * Calculates response time score (0.0 to 1.0, higher is better)
     */
    private double calculateResponseTimeScore(User user) {
        // Get average response time in hours for the user
        Double avgResponseTime = ticketRepository.findAverageResponseTimeByUser(user.getId());
        
        if (avgResponseTime == null) {
            return 0.5; // Neutral score if no historical data
        }
        
        // Convert to score (lower response time = higher score)
        // 1 hour -> ~0.9, 4 hours -> ~0.5, 8+ hours -> approaches 0.0
        return 1.0 / (1.0 + (avgResponseTime / 4.0));
    }
    
    @Async
    public CompletableFuture<Department> suggestDepartmentAsync(UUID ticketId) {
        return classificationService.classifyTicketAsync(ticketId);
    }
    
    @Async
    public CompletableFuture<User> suggestAssigneeAsync(UUID ticketId, UUID departmentId) {
        return CompletableFuture.completedFuture(suggestAssignee(ticketId, departmentId));
    }
    
    private Ticket updateTicketDepartment(Ticket ticket, Department department, String comment) {
        Department previousDepartment = ticket.getDepartment();
        ticket.setDepartment(department);
        
        // Add routing history
        RoutingHistory history = new RoutingHistory();
        history.setTicket(ticket);
        history.setFromDepartment(previousDepartment);
        history.setToDepartment(department);
        history.setComment(comment);
        ticket.addRoutingHistory(history);
        
        // Update timestamps
        ticket.setUpdatedAt(LocalDateTime.now());
        
        return ticket;
    }
    
    private Ticket assignTicketToUser(Ticket ticket, User user, String comment) {
        User previousAssignee = ticket.getAssignedTo();
        ticket.setAssignedTo(user);
        
        // If status is NEW or OPEN, update to IN_PROGRESS
        if (ticket.getStatus() == TicketStatus.OPEN || ticket.getStatus() == TicketStatus.NEW) {
            ticket.setStatus(TicketStatus.IN_PROGRESS);
        }
        
        // Add routing history
        RoutingHistory history = new RoutingHistory();
        history.setTicket(ticket);
        history.setFromAssignee(previousAssignee);
        history.setToAssignee(user);
        history.setComment(comment);
        ticket.addRoutingHistory(history);
        
        // Update timestamps
        ticket.setUpdatedAt(LocalDateTime.now());
        
        return ticket;
    }
    
    private Ticket clearTicketAssignment(Ticket ticket, String comment) {
        User previousAssignee = ticket.getAssignedTo();
        ticket.setAssignedTo(null);
        
        // Add routing history
        RoutingHistory history = new RoutingHistory();
        history.setTicket(ticket);
        history.setFromAssignee(previousAssignee);
        history.setComment(comment);
        ticket.addRoutingHistory(history);
        
        // Update timestamps
        ticket.setUpdatedAt(LocalDateTime.now());
        
        return ticket;
    }
}
