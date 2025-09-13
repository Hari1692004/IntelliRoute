package com.intelliroute.ticket.service.impl;

import ai.djl.modality.Classifications;
import ai.djl.modality.Classifications.Classification;
import ai.djl.translate.TranslateException;
import com.intelliroute.common.constants.TicketStatus;
import com.intelliroute.common.dto.TicketDto;
import com.intelliroute.common.model.Department;
import com.intelliroute.common.model.Ticket;
import com.intelliroute.common.model.User;
import com.intelliroute.common.repository.DepartmentRepository;
import com.intelliroute.common.repository.TicketRepository;
import com.intelliroute.common.repository.UserRepository;
import com.intelliroute.ticket.service.TicketService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoutingServiceImplTest {

    @Mock
    private TicketService ticketService;
    
    @Mock
    private TicketRepository ticketRepository;
    
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private DepartmentRepository departmentRepository;
    
    @Mock
    private ai.djl.Model classificationModel;
    
    @Mock
    private ai.djl.inference.Predictor<String, Classifications> predictor;
    
    @InjectMocks
    private RoutingServiceImpl routingService;
    
    private UUID ticketId;
    private UUID departmentId;
    private UUID userId;
    private Department department;
    private User user;
    private Ticket ticket;
    
    @BeforeEach
    void setUp() {
        ticketId = UUID.randomUUID();
        departmentId = UUID.randomUUID();
        userId = UUID.randomUUID();
        
        department = new Department();
        department.setId(departmentId);
        department.setName("IT Support");
        
        user = new User();
        user.setId(userId);
        user.setFullName("John Doe");
        user.setActive(true);
        user.setAvailable(true);
        user.setSkills(Set.of("java", "spring", "troubleshooting"));
        
        ticket = new Ticket();
        ticket.setId(ticketId);
        ticket.setTitle("Spring Boot Application Not Starting");
        ticket.setDescription("My Spring Boot application fails to start with a BeanCreationException");
        ticket.setStatus(TicketStatus.OPEN);
    }
    
    @Test
    void autoRouteTicket_ShouldRouteToCorrectDepartment() throws Exception {
        // Mock department prediction
        Classifications classifications = new Classifications("department", 
            List.of(new Classification("IT Support", 0.9)));
        when(classificationModel.newPredictor()).thenReturn(predictor);
        when(predictor.predict(anyString())).thenReturn(classifications);
        
        // Mock repository responses
        when(ticketRepository.findById(ticketId)).thenReturn(Optional.of(ticket));
        when(departmentRepository.findByName("IT Support")).thenReturn(Optional.of(department));
        when(userRepository.findByDepartmentIdAndIsActiveTrue(departmentId)).thenReturn(List.of(user));
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        // Execute
        TicketDto result = routingService.autoRouteTicket(ticketId, "Automated routing");
        
        // Verify
        assertNotNull(result);
        verify(ticketRepository, times(2)).save(any(Ticket.class));
        verify(ticketService).getById(ticketId);
    }
    
    @Test
    void suggestDepartment_ShouldReturnDepartmentWithHighConfidence() throws Exception {
        // Setup test data
        String ticketText = "Network connectivity issues in the office";
        ticket.setTitle("Network issues");
        ticket.setDescription("Can't connect to the office network");
        
        // Mock prediction
        Classifications classifications = new Classifications("department", 
            List.of(
                new Classification("IT Support", 0.85),
                new Classification("Facilities", 0.15)
            ));
        when(classificationModel.newPredictor()).thenReturn(predictor);
        when(predictor.predict(anyString())).thenReturn(classifications);
        when(ticketRepository.findById(ticketId)).thenReturn(Optional.of(ticket));
        when(departmentRepository.findByName("IT Support")).thenReturn(Optional.of(department));
        
        // Execute
        Department result = routingService.suggestDepartment(ticketId);
        
        // Verify
        assertNotNull(result);
        assertEquals("IT Support", result.getName());
    }
    
    @Test
    void suggestAssignee_ShouldReturnUserWithBestMatch() {
        // Setup test data
        User user1 = new User();
        user1.setId(UUID.randomUUID());
        user1.setFullName("Alice");
        user1.setSkills(Set.of("networking", "wifi"));
        user1.setAvailable(true);
        
        User user2 = new User();
        user2.setId(UUID.randomUUID());
        user2.setFullName("Bob");
        user2.setSkills(Set.of("java", "spring"));
        user2.setAvailable(true);
        
        // Mock repository responses
        when(ticketRepository.findById(ticketId)).thenReturn(Optional.of(ticket));
        when(userRepository.findByDepartmentIdAndIsActiveTrue(departmentId))
            .thenReturn(List.of(user1, user2));
        when(ticketRepository.countByAssignedToAndStatusNot(any(), any()))
            .thenReturn(2L); // Same workload for both
        when(ticketRepository.findAverageResponseTimeByUser(any())).thenReturn(2.5); // Same response time
        
        // Execute
        User result = routingService.suggestAssignee(ticketId, departmentId);
        
        // Verify - should pick Bob because of better skill match with the ticket
        assertNotNull(result);
        assertEquals("Bob", result.getFullName());
    }
    
    @Test
    void suggestDepartmentAsync_ShouldReturnFutureDepartment() throws Exception {
        // Setup test data
        Classifications classifications = new Classifications("department", 
            List.of(new Classification("IT Support", 0.9)));
        when(classificationModel.newPredictor()).thenReturn(predictor);
        when(predictor.predict(anyString())).thenReturn(classifications);
        when(ticketRepository.findById(ticketId)).thenReturn(Optional.of(ticket));
        when(departmentRepository.findByName("IT Support")).thenReturn(Optional.of(department));
        
        // Execute
        Future<Department> future = routingService.suggestDepartmentAsync(ticketId);
        
        // Verify
        assertNotNull(future);
        assertTrue(future.isDone());
        assertEquals("IT Support", future.get().getName());
    }
    
    @Test
    void suggestAssigneeAsync_ShouldReturnCompletableFuture() throws Exception {
        // Setup test data
        when(ticketRepository.findById(ticketId)).thenReturn(Optional.of(ticket));
        when(userRepository.findByDepartmentIdAndIsActiveTrue(departmentId)).thenReturn(List.of(user));
        when(ticketRepository.countByAssignedToAndStatusNot(any(), any())).thenReturn(1L);
        when(ticketRepository.findAverageResponseTimeByUser(any())).thenReturn(2.0);
        
        // Execute
        CompletableFuture<User> future = routingService.suggestAssigneeAsync(ticketId, departmentId);
        
        // Verify
        assertNotNull(future);
        assertTrue(future.isDone());
        assertNotNull(future.get());
    }
}
