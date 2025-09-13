package com.intelliroute.ticket.service.impl;

import com.intelliroute.common.dto.TicketDto;
import com.intelliroute.common.enums.TicketPriority;
import com.intelliroute.common.enums.TicketStatus;
import com.intelliroute.common.exception.BadRequestException;
import com.intelliroute.common.exception.ResourceNotFoundException;
import com.intelliroute.common.model.Department;
import com.intelliroute.common.model.Ticket;
import com.intelliroute.common.model.User;
import com.intelliroute.common.model.RoutingHistory;
import com.intelliroute.ticket.config.CacheConfig;
import com.intelliroute.ticket.repository.DepartmentRepository;
import com.intelliroute.ticket.repository.TicketRepository;
import com.intelliroute.ticket.repository.UserRepository;
import com.intelliroute.ticket.service.TicketService;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@Transactional
@org.springframework.cache.annotation.CacheConfig(cacheNames = CacheConfig.TICKET_CACHE)
public class TicketServiceImpl 
        extends BaseServiceImpl<TicketDto, Ticket, UUID> 
        implements TicketService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;

    public TicketServiceImpl(
            TicketRepository ticketRepository,
            UserRepository userRepository,
            DepartmentRepository departmentRepository,
            ModelMapper modelMapper) {
        super(
            ticketRepository, 
            modelMapper, 
            Ticket.class, 
            TicketDto.class, 
            "Ticket"
        );
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
    }

    @Override
    @Transactional
    public TicketDto create(TicketDto dto) {
        // Validate requester exists
        User requester = userRepository.findById(UUID.fromString(dto.getCreatedBy().getId()))
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", dto.getCreatedBy().getId()));
        
        // If assigned to a user, validate user exists and is active
        User assignedTo = null;
        if (dto.getAssignedTo() != null && dto.getAssignedTo().getId() != null) {
            assignedTo = userRepository.findByIdAndIsActiveTrue(UUID.fromString(dto.getAssignedTo().getId()))
                    .orElseThrow(() -> new ResourceNotFoundException("User", "id", dto.getAssignedTo().getId()));
        }
        
        // If assigned to a department, validate department exists
        Department department = null;
        if (dto.getDepartment() != null && dto.getDepartment().getId() != null) {
            department = departmentRepository.findById(UUID.fromString(dto.getDepartment().getId()))
                    .orElseThrow(() -> new ResourceNotFoundException("Department", "id", dto.getDepartment().getId()));
        }
        
        // Create ticket
        Ticket ticket = toEntity(dto);
        ticket.setCreatedBy(requester);
        ticket.setAssignedTo(assignedTo);
        ticket.setDepartment(department);
        
        // Set default status if not provided
        if (ticket.getStatus() == null) {
            ticket.setStatus(TicketStatus.OPEN);
        }
        
        // Set default priority if not provided
        if (ticket.getPriority() == null) {
            ticket.setPriority(TicketPriority.MEDIUM);
        }
        
        // Save ticket
        Ticket savedTicket = ticketRepository.save(ticket);
        
        // Add initial routing history
        RoutingHistory history = new RoutingHistory();
        history.setTicket(savedTicket);
        history.setChangedBy(requester);
        history.setFromStatus(null);
        history.setToStatus(savedTicket.getStatus());
        history.setComment("Ticket created");
        savedTicket.addRoutingHistory(history);
        
        return toDto(ticketRepository.save(savedTicket));
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(key = "'status:' + #status + ':' + #pageable.getPageNumber() + ':' + #pageable.getPageSize() + ':' + #pageable.getSort()")
    public Page<TicketDto> findByStatus(String status, Pageable pageable) {
        log.debug("Finding tickets by status: {}, page: {}, size: {}", 
                status, pageable.getPageNumber(), pageable.getPageSize());
        TicketStatus ticketStatus = TicketStatus.fromValue(status)
                .orElseThrow(() -> new BadRequestException("Invalid status: " + status));
        return toDtoPage(ticketRepository.findByStatus(ticketStatus, pageable));
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(key = "'priority:' + #priority + ':' + #pageable.getPageNumber() + ':' + #pageable.getPageSize() + ':' + #pageable.getSort()")
    public Page<TicketDto> findByPriority(String priority, Pageable pageable) {
        log.debug("Finding tickets by priority: {}, page: {}, size: {}", 
                priority, pageable.getPageNumber(), pageable.getPageSize());
        TicketPriority ticketPriority = TicketPriority.fromValue(priority)
                .orElseThrow(() -> new BadRequestException("Invalid priority: " + priority));
        return toDtoPage(ticketRepository.findByPriority(ticketPriority, pageable));
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(key = "'assignedTo:' + #userId + ':' + #pageable.getPageNumber() + ':' + #pageable.getPageSize() + ':' + #pageable.getSort()")
    public Page<TicketDto> findByAssignedTo(UUID userId, Pageable pageable) {
        log.debug("Finding tickets assigned to user: {}, page: {}, size: {}", 
                userId, pageable.getPageNumber(), pageable.getPageSize());
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User", "id", userId.toString());
        }
        return toDtoPage(ticketRepository.findByAssignedToId(userId, pageable));
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(key = "'createdBy:' + #userId + ':' + #pageable.getPageNumber() + ':' + #pageable.getPageSize() + ':' + #pageable.getSort()")
    public Page<TicketDto> findByCreatedBy(UUID userId, Pageable pageable) {
        log.debug("Finding tickets created by user: {}, page: {}, size: {}", 
                userId, pageable.getPageNumber(), pageable.getPageSize());
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User", "id", userId.toString());
        }
        return toDtoPage(ticketRepository.findByCreatedById(userId, pageable));
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(key = "'department:' + #departmentId + ':' + #pageable.getPageNumber() + ':' + #pageable.getPageSize() + ':' + #pageable.getSort()")
    public Page<TicketDto> findByDepartment(UUID departmentId, Pageable pageable) {
        log.debug("Finding tickets by department: {}, page: {}, size: {}", 
                departmentId, pageable.getPageNumber(), pageable.getPageSize());
        if (!departmentRepository.existsById(departmentId)) {
            throw new ResourceNotFoundException("Department", "id", departmentId.toString());
        }
        return toDtoPage(ticketRepository.findByDepartmentId(departmentId, pageable));
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(key = "'search:' + #query + ':' + #pageable.getPageNumber() + ':' + #pageable.getPageSize() + ':' + #pageable.getSort()")
    public Page<TicketDto> search(String query, Pageable pageable) {
        log.debug("Searching tickets with query: {}, page: {}, size: {}", 
                query, pageable.getPageNumber(), pageable.getPageSize());
        String searchQuery = "%" + query.toLowerCase() + "%";
        return toDtoPage(ticketRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                searchQuery, searchQuery, pageable));
    }

    @Override
    @Transactional
    public TicketDto updateStatus(UUID ticketId, String status, String comment) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", "id", ticketId.toString()));
        
        TicketStatus newStatus = TicketStatus.fromValue(status)
                .orElseThrow(() -> new BadRequestException("Invalid status: " + status));
        
        // Don't create history if status hasn't changed
        if (!ticket.getStatus().equals(newStatus)) {
            RoutingHistory history = new RoutingHistory();
            history.setTicket(ticket);
            history.setFromStatus(ticket.getStatus());
            history.setToStatus(newStatus);
            history.setComment(comment);
            ticket.addRoutingHistory(history);
            
            ticket.setStatus(newStatus);
            ticket.setUpdatedAt(LocalDateTime.now());
        }
        
        return toDto(ticketRepository.save(ticket));
    }

    @Override
    @Transactional
    @CachePut(key = "#ticketId", cacheNames = "#{target.getCacheName()}")
    public TicketDto assignToDepartment(UUID ticketId, UUID departmentId, String comment) {
        log.debug("Assigning ticket: {} to department: {}", ticketId, departmentId);
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", "id", ticketId));
                
        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", departmentId));
                
        // Only create history if department changes
        if (!department.equals(ticket.getDepartment())) {
            // Clear assigned user when changing department
            ticket.setAssignedTo(null);
            ticket.setDepartment(department);
            
            // Add routing history
            RoutingHistory history = new RoutingHistory();
            history.setTicket(ticket);
            history.setFromDepartment(ticket.getDepartment());
            history.setToDepartment(department);
            history.setComment(comment);
            ticket.addRoutingHistory(history);
            
            // Update ticket timestamps
            ticket.setUpdatedAt(LocalDateTime.now());
        }
        
        return toDto(ticketRepository.save(ticket));
    }

    @Override
    @Transactional
    public TicketDto assignToUser(UUID ticketId, UUID userId, String comment) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", "id", ticketId.toString()));
        
        User user = userRepository.findByIdAndIsActiveTrue(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId.toString()));
        
        // Only create history if assigned user changes
        if (!user.equals(ticket.getAssignedTo())) {
            // Update department if different
            if (ticket.getDepartment() == null || !ticket.getDepartment().equals(user.getDepartment())) {
                ticket.setDepartment(user.getDepartment());
            }
            
            User previousAssignee = ticket.getAssignedTo();
            ticket.setAssignedTo(user);
            
            // Add routing history
            RoutingHistory history = new RoutingHistory();
            history.setTicket(ticket);
            history.setFromAssignee(previousAssignee);
            history.setToAssignee(user);
            history.setComment(comment);
            ticket.addRoutingHistory(history);
            
            // Update ticket timestamps
            ticket.setUpdatedAt(LocalDateTime.now());
        }
        
        return toDto(ticketRepository.save(ticket));
    }
}
