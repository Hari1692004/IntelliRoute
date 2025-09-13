package com.intelliroute.ticket.service.impl;

import com.intelliroute.common.dto.TicketDto;
import com.intelliroute.common.enums.TicketStatus;
import com.intelliroute.common.exception.BadRequestException;
import com.intelliroute.common.exception.ResourceNotFoundException;
import com.intelliroute.common.model.Comment;
import com.intelliroute.common.model.Ticket;
import com.intelliroute.common.model.RoutingHistory;
import com.intelliroute.common.model.User;
import com.intelliroute.common.repository.CommentRepository;
import com.intelliroute.common.repository.TicketRepository;
import com.intelliroute.ticket.service.TicketAssignmentService;
import com.intelliroute.ticket.service.TicketService;
import com.intelliroute.ticket.service.TicketWorkflowService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
@Service
@RequiredArgsConstructor
public class TicketWorkflowServiceImpl implements TicketWorkflowService {

    private final TicketService ticketService;
    private final TicketAssignmentService assignmentService;
    private final TicketRepository ticketRepository;
    private final CommentRepository commentRepository;

    // Define valid status transitions
    private static final Map<TicketStatus, Set<TicketStatus>> VALID_TRANSITIONS = new EnumMap<>(TicketStatus.class);
    
    static {
        // NEW can transition to OPEN, IN_PROGRESS, or CANCELLED
        VALID_TRANSITIONS.put(TicketStatus.NEW, EnumSet.of(
                TicketStatus.OPEN,
                TicketStatus.IN_PROGRESS,
                TicketStatus.CANCELLED
        ));
        
        // OPEN can transition to IN_PROGRESS, ON_HOLD, or CANCELLED
        VALID_TRANSITIONS.put(TicketStatus.OPEN, EnumSet.of(
                TicketStatus.IN_PROGRESS,
                TicketStatus.ON_HOLD,
                TicketStatus.CANCELLED
        ));
        
        // IN_PROGRESS can transition to RESOLVED, ON_HOLD, or CANCELLED
        VALID_TRANSITIONS.put(TicketStatus.IN_PROGRESS, EnumSet.of(
                TicketStatus.RESOLVED,
                TicketStatus.ON_HOLD,
                TicketStatus.CANCELLED
        ));
        
        // ON_HOLD can transition to IN_PROGRESS or CANCELLED
        VALID_TRANSITIONS.put(TicketStatus.ON_HOLD, EnumSet.of(
                TicketStatus.IN_PROGRESS,
                TicketStatus.CANCELLED
        ));
        
        // RESOLVED can transition to REOPENED or CLOSED
        VALID_TRANSITIONS.put(TicketStatus.RESOLVED, EnumSet.of(
                TicketStatus.REOPENED,
                TicketStatus.CLOSED
        ));
        
        // REOPENED can transition to IN_PROGRESS or CANCELLED
        VALID_TRANSITIONS.put(TicketStatus.REOPENED, EnumSet.of(
                TicketStatus.IN_PROGRESS,
                TicketStatus.CANCELLED
        ));
        
        // CANCELLED and CLOSED are terminal states with no valid transitions
        VALID_TRANSITIONS.put(TicketStatus.CANCELLED, EnumSet.noneOf(TicketStatus.class));
        VALID_TRANSITIONS.put(TicketStatus.CLOSED, EnumSet.noneOf(TicketStatus.class));
    }

    @Override
    @Transactional
    public TicketDto updateStatus(UUID ticketId, String status, String comment) {
        log.info("Updating status of ticket {} to {}", ticketId, status);
        
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", "id", ticketId.toString()));
        
        TicketStatus currentStatus = ticket.getStatus();
        TicketStatus newStatus = TicketStatus.fromValue(status)
                .orElseThrow(() -> new BadRequestException("Invalid status: " + status));
        
        // Validate the transition
        if (!isValidTransition(currentStatus, newStatus)) {
            throw new BadRequestException(String.format(
                    "Invalid status transition from %s to %s", currentStatus, newStatus));
        }
        
        // Update the status
        TicketStatus previousStatus = ticket.getStatus();
        ticket.setStatus(newStatus);
        
        // Add routing history
        addStatusChangeHistory(ticket, previousStatus, newStatus, comment);
        
        // Update timestamps
        ticket.setUpdatedAt(LocalDateTime.now());
        
        // If resolving or closing, set resolved/closed timestamps
        if (newStatus == TicketStatus.RESOLVED) {
            ticket.setResolvedAt(LocalDateTime.now());
        } else if (newStatus == TicketStatus.CLOSED) {
            if (ticket.getResolvedAt() == null) {
                ticket.setResolvedAt(LocalDateTime.now());
            }
            ticket.setClosedAt(LocalDateTime.now());
        }
        
        return ticketService.getById(ticketRepository.save(ticket).getId());
    }

    @Override
    @Transactional
    public TicketDto reopenTicket(UUID ticketId, String comment) {
        log.info("Reopening ticket {}", ticketId);
        
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", "id", ticketId.toString()));
        
        // Only allow reopening from CLOSED or RESOLVED states
        if (ticket.getStatus() != TicketStatus.CLOSED && ticket.getStatus() != TicketStatus.RESOLVED) {
            throw new BadRequestException("Ticket must be in CLOSED or RESOLVED state to be reopened");
        }
        
        // Update status to REOPENED
        TicketStatus previousStatus = ticket.getStatus();
        ticket.setStatus(TicketStatus.REOPENED);
        
        // Add routing history
        addStatusChangeHistory(ticket, previousStatus, TicketStatus.REOPENED, 
                comment != null ? comment : "Ticket reopened");
        
        // Update timestamps
        ticket.setUpdatedAt(LocalDateTime.now());
        ticket.setReopenedAt(LocalDateTime.now());
        ticket.setResolvedAt(null);
        ticket.setClosedAt(null);
        
        return ticketService.getById(ticketRepository.save(ticket).getId());
    }

    @Override
    @Transactional
    public TicketDto closeTicket(UUID ticketId, String resolution, String comment) {
        log.info("Closing ticket {}", ticketId);
        
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", "id", ticketId.toString()));
        
        // Only allow closing from RESOLVED state
        if (ticket.getStatus() != TicketStatus.RESOLVED) {
            throw new BadRequestException("Ticket must be in RESOLVED state to be closed");
        }
        
        // Update status to CLOSED
        TicketStatus previousStatus = ticket.getStatus();
        ticket.setStatus(TicketStatus.CLOSED);
        ticket.setResolution(resolution);
        
        // Add routing history
        addStatusChangeHistory(ticket, previousStatus, TicketStatus.CLOSED, 
                comment != null ? comment : "Ticket closed");
        
        // Update timestamps
        ticket.setUpdatedAt(LocalDateTime.now());
        ticket.setClosedAt(LocalDateTime.now());
        
        return ticketService.getById(ticketRepository.save(ticket).getId());
    }

    @Override
    @Transactional
    public TicketDto resolveTicket(UUID ticketId, String resolution, String comment) {
        log.info("Resolving ticket {}", ticketId);
        
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", "id", ticketId.toString()));
        
        // Only allow resolving from IN_PROGRESS or REOPENED states
        if (ticket.getStatus() != TicketStatus.IN_PROGRESS && ticket.getStatus() != TicketStatus.REOPENED) {
            throw new BadRequestException("Ticket must be in IN_PROGRESS or REOPENED state to be resolved");
        }
        
        // Update status to RESOLVED
        TicketStatus previousStatus = ticket.getStatus();
        ticket.setStatus(TicketStatus.RESOLVED);
        ticket.setResolution(resolution);
        
        // Add routing history
        addStatusChangeHistory(ticket, previousStatus, TicketStatus.RESOLVED, 
                comment != null ? comment : "Ticket resolved");
        
        // Update timestamps
        ticket.setUpdatedAt(LocalDateTime.now());
        ticket.setResolvedAt(LocalDateTime.now());
        
        return ticketService.getById(ticketRepository.save(ticket).getId());
    }

    @Override
    @Transactional
    public TicketDto putOnHold(UUID ticketId, String reason, String comment) {
        log.info("Putting ticket {} on hold", ticketId);
        
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", "id", ticketId.toString()));
        
        // Only allow putting on hold from OPEN or IN_PROGRESS states
        if (ticket.getStatus() != TicketStatus.OPEN && ticket.getStatus() != TicketStatus.IN_PROGRESS) {
            throw new BadRequestException("Ticket must be in OPEN or IN_PROGRESS state to be put on hold");
        }
        
        // Update status to ON_HOLD
        TicketStatus previousStatus = ticket.getStatus();
        ticket.setStatus(TicketStatus.ON_HOLD);
        
        // Add routing history
        String historyComment = "Ticket put on hold";
        if (reason != null) {
            historyComment += ": " + reason;
        }
        if (comment != null) {
            historyComment += " - " + comment;
        }
        
        addStatusChangeHistory(ticket, previousStatus, TicketStatus.ON_HOLD, historyComment);
        
        // Update timestamps
        ticket.setUpdatedAt(LocalDateTime.now());
        
        return ticketService.getById(ticketRepository.save(ticket).getId());
    }

    @Override
    @Transactional
    public TicketDto reassignTicket(UUID ticketId, UUID departmentId, UUID userId, String comment) {
        log.info("Reassigning ticket {}", ticketId);
        return assignmentService.reassignTicket(ticketId, departmentId, userId, comment);
    }

    @Override
    @Transactional
    public TicketDto addComment(UUID ticketId, String comment, boolean isInternal) {
        log.info("Adding {} comment to ticket {}", isInternal ? "internal" : "public", ticketId);
        
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", "id", ticketId.toString()));
        
        // Create and save the comment
        Comment newComment = new Comment();
        newComment.setTicket(ticket);
        newComment.setContent(comment);
        newComment.setInternal(isInternal);
        newComment.setCreatedAt(LocalDateTime.now());
        
        // In a real implementation, you would set the author from the current security context
        // newComment.setCreatedBy(currentUser);
        
        commentRepository.save(newComment);
        
        // Update the ticket's updatedAt timestamp
        ticket.setUpdatedAt(LocalDateTime.now());
        ticketRepository.save(ticket);
        
        return ticketService.getById(ticketId);
    }

    @Override
    @Transactional(readOnly = true)
    public TicketStatus[] getNextValidStatuses(UUID ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", "id", ticketId.toString()));
        
        Set<TicketStatus> nextStatuses = VALID_TRANSITIONS.get(ticket.getStatus());
        return nextStatuses.toArray(new TicketStatus[0]);
    }

    @Override
    public boolean isValidTransition(TicketStatus currentStatus, TicketStatus newStatus) {
        return VALID_TRANSITIONS.getOrDefault(currentStatus, Collections.emptySet())
                .contains(newStatus);
    }
    
    // Helper methods
    
    private void addStatusChangeHistory(Ticket ticket, TicketStatus fromStatus, 
                                      TicketStatus toStatus, String comment) {
        RoutingHistory history = new RoutingHistory();
        history.setTicket(ticket);
        history.setFromStatus(fromStatus);
        history.setToStatus(toStatus);
        history.setComment(comment);
        ticket.addRoutingHistory(history);
    }
}
