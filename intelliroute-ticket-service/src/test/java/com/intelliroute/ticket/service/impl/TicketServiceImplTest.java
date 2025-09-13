package com.intelliroute.ticket.service.impl;

import com.intelliroute.common.constants.TicketPriority;
import com.intelliroute.common.constants.TicketStatus;
import com.intelliroute.common.dto.TicketDto;
import com.intelliroute.common.exception.BadRequestException;
import com.intelliroute.common.exception.ResourceNotFoundException;
import com.intelliroute.common.model.Department;
import com.intelliroute.common.model.Ticket;
import com.intelliroute.common.model.User;
import com.intelliroute.common.repository.TicketRepository;
import com.intelliroute.common.repository.UserRepository;
import com.intelliroute.common.repository.DepartmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.*;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TicketServiceImplTest {

    @Mock
    private TicketRepository ticketRepository;
    
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private DepartmentRepository departmentRepository;
    
    @InjectMocks
    private TicketServiceImpl ticketService;
    
    private ModelMapper modelMapper = new ModelMapper();
    private Ticket ticket;
    private TicketDto ticketDto;
    private User user;
    private Department department;
    private UUID ticketId = UUID.randomUUID();
    private UUID userId = UUID.randomUUID();
    private UUID departmentId = UUID.randomUUID();
    
    @BeforeEach
    void setUp() {
        // Initialize ModelMapper with any custom configurations if needed
        ticketService = new TicketServiceImpl(
            ticketRepository, 
            userRepository, 
            departmentRepository, 
            modelMapper
        );
        
        // Setup test data
        user = new User();
        user.setId(userId);
        user.setFullName("John Doe");
        user.setEmail("john.doe@example.com");
        user.setActive(true);
        
        department = new Department();
        department.setId(departmentId);
        department.setName("IT Support");
        
        ticket = new Ticket();
        ticket.setId(ticketId);
        ticket.setTitle("Test Ticket");
        ticket.setDescription("Test Description");
        ticket.setStatus(TicketStatus.OPEN);
        ticket.setPriority(TicketPriority.MEDIUM);
        ticket.setCreatedBy(user);
        ticket.setCreatedAt(LocalDateTime.now());
        ticket.setDepartment(department);
        
        ticketDto = new TicketDto();
        ticketDto.setId(ticketId.toString());
        ticketDto.setTitle("Test Ticket");
        ticketDto.setDescription("Test Description");
        ticketDto.setStatus(TicketStatus.OPEN);
        ticketDto.setPriority(TicketPriority.MEDIUM);
        ticketDto.getCreatedBy().setId(userId.toString());
        ticketDto.getDepartment().setId(departmentId.toString());
    }
    
    @Test
    void create_ShouldCreateNewTicket() {
        // Arrange
        when(ticketRepository.save(any(Ticket.class))).thenReturn(ticket);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(departmentRepository.findById(departmentId)).thenReturn(Optional.of(department));
        
        // Act
        TicketDto result = ticketService.create(ticketDto);
        
        // Assert
        assertNotNull(result);
        assertEquals(ticketDto.getTitle(), result.getTitle());
        assertEquals(ticketDto.getDescription(), result.getDescription());
        assertEquals(TicketStatus.OPEN, result.getStatus());
        assertEquals(TicketPriority.MEDIUM, result.getPriority());
        verify(ticketRepository, times(2)).save(any(Ticket.class)); // Once for ticket, once for history
    }
    
    @Test
    void updateStatus_ShouldUpdateTicketStatus() {
        // Arrange
        Ticket updatedTicket = new Ticket();
        updatedTicket.setId(ticketId);
        updatedTicket.setStatus(TicketStatus.IN_PROGRESS);
        updatedTicket.setCreatedBy(user);
        updatedTicket.setDepartment(department);
        
        when(ticketRepository.findById(ticketId)).thenReturn(Optional.of(ticket));
        when(ticketRepository.save(any(Ticket.class))).thenReturn(updatedTicket);
        
        // Act
        TicketDto result = ticketService.updateStatus(ticketId, "IN_PROGRESS", "Working on it");
        
        // Assert
        assertNotNull(result);
        assertEquals(TicketStatus.IN_PROGRESS, result.getStatus());
        verify(ticketRepository).save(any(Ticket.class));
    }
    
    @Test
    void assignToDepartment_ShouldUpdateDepartment() {
        // Arrange
        UUID newDepartmentId = UUID.randomUUID();
        Department newDepartment = new Department();
        newDepartment.setId(newDepartmentId);
        newDepartment.setName("Networking");
        
        when(ticketRepository.findById(ticketId)).thenReturn(Optional.of(ticket));
        when(departmentRepository.findById(newDepartmentId)).thenReturn(Optional.of(newDepartment));
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        // Act
        TicketDto result = ticketService.assignToDepartment(ticketId, newDepartmentId, "Reassigned to Networking");
        
        // Assert
        assertNotNull(result);
        assertEquals(newDepartmentId.toString(), result.getDepartment().getId());
        assertNull(result.getAssignedTo()); // Should clear assigned user when department changes
        verify(ticketRepository).save(any(Ticket.class));
    }
    
    @Test
    void assignToUser_ShouldUpdateAssignedUser() {
        // Arrange
        UUID newUserId = UUID.randomUUID();
        User newUser = new User();
        newUser.setId(newUserId);
        newUser.setFullName("Jane Smith");
        newUser.setDepartment(department);
        newUser.setActive(true);
        
        when(ticketRepository.findById(ticketId)).thenReturn(Optional.of(ticket));
        when(userRepository.findByIdAndIsActiveTrue(newUserId)).thenReturn(Optional.of(newUser));
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        // Act
        TicketDto result = ticketService.assignToUser(ticketId, newUserId, "Assigned to Jane");
        
        // Assert
        assertNotNull(result);
        assertEquals(newUserId.toString(), result.getAssignedTo().getId());
        verify(ticketRepository).save(any(Ticket.class));
    }
    
    @Test
    void search_ShouldReturnMatchingTickets() {
        // Arrange
        String query = "test";
        Pageable pageable = PageRequest.of(0, 10, Sort.by("createdAt").descending());
        Page<Ticket> ticketPage = new PageImpl<>(Collections.singletonList(ticket), pageable, 1);
        
        when(ticketRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
            anyString(), anyString(), any(Pageable.class)))
            .thenReturn(ticketPage);
        
        // Act
        Page<TicketDto> result = ticketService.search(query, pageable);
        
        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(ticketRepository).findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
            anyString(), anyString(), any(Pageable.class));
    }
    
    @Test
    void findByStatus_ShouldReturnTicketsWithMatchingStatus() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<Ticket> ticketPage = new PageImpl<>(Collections.singletonList(ticket), pageable, 1);
        
        when(ticketRepository.findByStatus(TicketStatus.OPEN, pageable)).thenReturn(ticketPage);
        
        // Act
        Page<TicketDto> result = ticketService.findByStatus("OPEN", pageable);
        
        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(ticketRepository).findByStatus(TicketStatus.OPEN, pageable);
    }
    
    @Test
    void findByStatus_ShouldThrowBadRequest_WhenStatusIsInvalid() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        
        // Act & Assert
        assertThrows(BadRequestException.class, 
            () -> ticketService.findByStatus("INVALID_STATUS", pageable));
    }
    
    @Test
    void create_ShouldSetDefaultValues_WhenNotProvided() {
        // Arrange
        TicketDto newTicketDto = new TicketDto();
        newTicketDto.setTitle("New Ticket");
        newTicketDto.setDescription("Description");
        newTicketDto.getCreatedBy().setId(userId.toString());
        
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(invocation -> {
            Ticket savedTicket = invocation.getArgument(0);
            savedTicket.setId(UUID.randomUUID());
            return savedTicket;
        });
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(departmentRepository.findById(any())).thenReturn(Optional.of(department));
        
        // Act
        TicketDto result = ticketService.create(newTicketDto);
        
        // Assert
        assertNotNull(result);
        assertEquals(TicketStatus.OPEN, result.getStatus());
        assertEquals(TicketPriority.MEDIUM, result.getPriority());
        assertNotNull(result.getCreatedAt());
    }
}
