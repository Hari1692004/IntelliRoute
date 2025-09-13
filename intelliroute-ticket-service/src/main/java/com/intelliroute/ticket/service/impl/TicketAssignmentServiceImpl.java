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
import com.intelliroute.ticket.service.AIService;
import com.intelliroute.ticket.service.TicketAssignmentService;
import com.intelliroute.ticket.service.TicketService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TicketAssignmentServiceImpl implements TicketAssignmentService {

    private final TicketService ticketService;
    private final AIService aiService;
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;

    @Override
    @Transactional
    public TicketDto autoAssignTicket(UUID ticketId) {
        log.info("Initiating auto-assignment for ticket: {}", ticketId);
        
        // Get the ticket with the latest data
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", "id", ticketId.toString()));
        
        // Don't auto-assign closed or resolved tickets
        if (ticket.getStatus() == TicketStatus.CLOSED || ticket.getStatus() == TicketStatus.RESOLVED) {
            log.debug("Skipping auto-assignment for {} ticket: {}", ticket.getStatus(), ticketId);
            return ticketService.getById(ticketId);
        }
        
        // Step 1: Determine the best department
        Department suggestedDept = aiService.suggestDepartment(ticketId);
        if (suggestedDept == null) {
            log.warn("Could not determine appropriate department for ticket: {}", ticketId);
            return ticketService.getById(ticketId);
        }
        
        // Update department if different
        if (!suggestedDept.equals(ticket.getDepartment())) {
            ticket = updateDepartment(ticket, suggestedDept, "Auto-assigned to department");
        }
        
        // Step 2: Find the best user in the department
        User suggestedUser = aiService.suggestAssignee(ticketId, suggestedDept.getId());
        if (suggestedUser != null) {
            // Only update if different from current assignee
            if (!suggestedUser.equals(ticket.getAssignedTo())) {
                ticket = assignToUser(ticket, suggestedUser, "Auto-assigned to user");
            }
        } else {
            log.warn("Could not find suitable assignee in department {} for ticket: {}", 
                    suggestedDept.getName(), ticketId);
        }
        
        return ticketService.getById(ticketId);
    }

    @Override
    @Transactional
    public TicketDto assignToDepartment(UUID ticketId, UUID departmentId, String comment) {
        log.info("Assigning ticket {} to department {}", ticketId, departmentId);
        
        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", departmentId.toString()));
        
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", "id", ticketId.toString()));
        
        // Only update if department is different
        if (!department.equals(ticket.getDepartment())) {
            ticket = updateDepartment(ticket, department, 
                    comment != null ? comment : "Manually assigned to department");
            
            // If assigned to a user in a different department, unassign
            if (ticket.getAssignedTo() != null && 
                !department.equals(ticket.getAssignedTo().getDepartment())) {
                ticket = clearAssignment(ticket, "Unassigned due to department change");
            }
        }
        
        return ticketService.getById(ticketId);
    }

    @Override
    @Transactional
    public TicketDto assignToUser(UUID ticketId, UUID userId, String comment) {
        log.info("Assigning ticket {} to user {}", ticketId, userId);
        
        User user = userRepository.findByIdAndIsActiveTrue(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId.toString()));
        
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", "id", ticketId.toString()));
        
        // Only update if user is different
        if (!user.equals(ticket.getAssignedTo())) {
            // Update department if different
            if (!user.getDepartment().equals(ticket.getDepartment())) {
                ticket = updateDepartment(ticket, user.getDepartment(), 
                        "Updated department to match assigned user's department");
            }
            
            ticket = assignToUser(ticket, user, 
                    comment != null ? comment : "Manually assigned to user");
        }
        
        return ticketService.getById(ticketId);
    }

    @Override
    @Transactional
    public TicketDto reassignTicket(UUID ticketId, UUID departmentId, UUID userId, String comment) {
        log.info("Reassigning ticket {} to department {} and user {}", ticketId, departmentId, userId);
        
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", "id", ticketId.toString()));
        
        // Update department if provided and different
        if (departmentId != null) {
            Department department = departmentRepository.findById(departmentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Department", "id", departmentId.toString()));
            
            if (!department.equals(ticket.getDepartment())) {
                ticket = updateDepartment(ticket, department, 
                        comment != null ? comment : "Department reassigned");
                
                // If user is in a different department, unassign
                if (ticket.getAssignedTo() != null && 
                    !department.equals(ticket.getAssignedTo().getDepartment())) {
                    ticket = clearAssignment(ticket, "Unassigned due to department change");
                }
            }
        }
        
        // Update user assignment if provided
        if (userId != null) {
            User user = userRepository.findByIdAndIsActiveTrue(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId.toString()));
            
            // Update department if different
            if (ticket.getDepartment() == null || 
                !user.getDepartment().equals(ticket.getDepartment())) {
                ticket = updateDepartment(ticket, user.getDepartment(), 
                        "Updated department to match assigned user's department");
            }
            
            ticket = assignToUser(ticket, user, 
                    comment != null ? comment : "Reassigned to user");
        } else if (departmentId != null) {
            // If only department was updated, clear user assignment
            ticket = clearAssignment(ticket, "Cleared assignment due to department change");
        }
        
        return ticketService.getById(ticketId);
    }

    @Override
    @Transactional
    public TicketDto unassignTicket(UUID ticketId, String comment) {
        log.info("Unassigning ticket {}", ticketId);
        
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", "id", ticketId.toString()));
        
        if (ticket.getAssignedTo() != null) {
            ticket = clearAssignment(ticket, comment != null ? comment : "Unassigned from user");
        }
        
        return ticketService.getById(ticketId);
    }

    @Override
    @Transactional
    public TicketDto escalateTicket(UUID ticketId, String comment) {
        log.info("Escalating ticket {}", ticketId);
        
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", "id", ticketId.toString()));
        
        // Find the escalation path (e.g., next level support, management, etc.)
        // This is a simplified example - in a real implementation, you might have
        // more sophisticated escalation rules based on ticket type, department, etc.
        Department escalationDept = findEscalationDepartment(ticket);
        
        if (escalationDept != null && !escalationDept.equals(ticket.getDepartment())) {
            // Update department and clear assignment
            ticket = updateDepartment(ticket, escalationDept, 
                    comment != null ? "Escalated: " + comment : "Ticket escalated to higher level");
            
            if (ticket.getAssignedTo() != null) {
                ticket = clearAssignment(ticket, "Unassigned due to escalation");
            }
            
            // Find a suitable user in the escalation department
            User escalationUser = aiService.suggestAssignee(ticketId, escalationDept.getId());
            if (escalationUser != null) {
                ticket = assignToUser(ticket, escalationUser, "Assigned to escalation handler");
            }
        }
        
        return ticketService.getById(ticketId);
    }

    @Override
    @Transactional(readOnly = true)
    public Department getSuggestedDepartment(UUID ticketId) {
        return aiService.suggestDepartment(ticketId);
    }

    @Override
    @Transactional(readOnly = true)
    public User getSuggestedAssignee(UUID ticketId, UUID departmentId) {
        return aiService.suggestAssignee(ticketId, departmentId);
    }
    
    // Helper methods
    
    private Ticket updateDepartment(Ticket ticket, Department department, String comment) {
        Department previousDepartment = ticket.getDepartment();
        ticket.setDepartment(department);
        
        // Add routing history
        addRoutingHistory(ticket, previousDepartment, department, ticket.getAssignedTo(), 
                ticket.getAssignedTo(), comment);
        
        // Update timestamps
        ticket.setUpdatedAt(LocalDateTime.now());
        
        return ticketRepository.save(ticket);
    }
    
    private Ticket assignToUser(Ticket ticket, User user, String comment) {
        User previousAssignee = ticket.getAssignedTo();
        ticket.setAssignedTo(user);
        
        // If status is NEW or OPEN, update to IN_PROGRESS
        if (ticket.getStatus() == TicketStatus.OPEN || ticket.getStatus() == TicketStatus.NEW) {
            ticket.setStatus(TicketStatus.IN_PROGRESS);
        }
        
        // Add routing history
        addRoutingHistory(ticket, ticket.getDepartment(), ticket.getDepartment(), 
                previousAssignee, user, comment);
        
        // Update timestamps
        ticket.setUpdatedAt(LocalDateTime.now());
        
        return ticketRepository.save(ticket);
    }
    
    private Ticket clearAssignment(Ticket ticket, String comment) {
        User previousAssignee = ticket.getAssignedTo();
        ticket.setAssignedTo(null);
        
        // Add routing history
        addRoutingHistory(ticket, ticket.getDepartment(), ticket.getDepartment(), 
                previousAssignee, null, comment);
        
        // Update timestamps
        ticket.setUpdatedAt(LocalDateTime.now());
        
        return ticketRepository.save(ticket);
    }
    
    private void addRoutingHistory(Ticket ticket, Department fromDept, Department toDept, 
                                 User fromUser, User toUser, String comment) {
        RoutingHistory history = new RoutingHistory();
        history.setTicket(ticket);
        history.setFromDepartment(fromDept);
        history.setToDepartment(toDept);
        history.setFromAssignee(fromUser);
        history.setToAssignee(toUser);
        history.setComment(comment);
        ticket.addRoutingHistory(history);
    }
    
    private Department findEscalationDepartment(Ticket ticket) {
        // In a real implementation, this would use more sophisticated logic
        // to determine the appropriate escalation path
        return departmentRepository.findByName("Escalation")
                .orElseGet(() -> departmentRepository.findByName("Management")
                        .orElse(null));
    }
}
