package com.intelliroute.ticket.integration;

import ai.djl.Model;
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
import com.intelliroute.ticket.service.RoutingService;
import com.intelliroute.ticket.service.TicketService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class RoutingServiceIntegrationTest {

    @Autowired
    private RoutingService routingService;
    
    @Autowired
    private TicketService ticketService;
    
    @Autowired
    private TicketRepository ticketRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private DepartmentRepository departmentRepository;
    
    @MockBean
    private Model classificationModel;
    
    @MockBean
    private ai.djl.inference.Predictor<String, Classifications> predictor;
    
    private User itSupportUser;
    private User networkAdminUser;
    private Department itDepartment;
    private Department networkDepartment;
    
    @BeforeEach
    void setUp() throws TranslateException {
        // Clear existing data
        ticketRepository.deleteAll();
        userRepository.deleteAll();
        departmentRepository.deleteAll();
        
        // Setup departments
        itDepartment = new Department();
        itDepartment.setName("IT Support");
        itDepartment = departmentRepository.save(itDepartment);
        
        networkDepartment = new Department();
        networkDepartment.setName("Network Admin");
        networkDepartment = departmentRepository.save(networkDepartment);
        
        // Setup users
        itSupportUser = new User();
        itSupportUser.setFullName("John Doe");
        itSupportUser.setEmail("john.doe@example.com");
        itSupportUser.setActive(true);
        itSupportUser.setAvailable(true);
        itSupportUser.setDepartment(itDepartment);
        itSupportUser.setSkills(Set.of("java", "spring", "troubleshooting"));
        itSupportUser = userRepository.save(itSupportUser);
        
        networkAdminUser = new User();
        networkAdminUser.setFullName("Jane Smith");
        networkAdminUser.setEmail("jane.smith@example.com");
        networkAdminUser.setActive(true);
        networkAdminUser.setAvailable(true);
        networkAdminUser.setDepartment(networkDepartment);
        networkAdminUser.setSkills(Set.of("networking", "security", "wifi"));
        networkAdminUser = userRepository.save(networkAdminUser);
        
        // Mock AI model responses
        when(classificationModel.newPredictor()).thenReturn(predictor);
    }
    
    @Test
    void autoRouteTicket_ShouldRouteToCorrectDepartmentAndUser() throws Exception {
        // Arrange - Mock AI classification for a network-related ticket
        Classifications networkClassifications = new Classifications("department", 
            List.of(
                new Classification("Network Admin", 0.85),
                new Classification("IT Support", 0.15)
            ));
        
        when(predictor.predict(anyString())).thenReturn(networkClassifications);
        
        // Create a ticket with network-related content
        TicketDto ticketDto = new TicketDto();
        ticketDto.setTitle("WiFi connectivity issues");
        ticketDto.setDescription("Cannot connect to the office WiFi network");
        ticketDto.getCreatedBy().setId(itSupportUser.getId().toString());
        
        // Act - Create and route the ticket
        TicketDto createdTicket = ticketService.create(ticketDto);
        TicketDto routedTicket = routingService.autoRouteTicket(
            UUID.fromString(createdTicket.getId()), 
            "Automated routing based on ticket content");
        
        // Assert
        assertNotNull(routedTicket);
        assertEquals("Network Admin", routedTicket.getDepartment().getName());
        assertEquals(networkAdminUser.getFullName(), routedTicket.getAssignedTo().getFullName());
        
        // Verify the ticket was saved with the correct assignment
        Optional<Ticket> savedTicket = ticketRepository.findById(UUID.fromString(routedTicket.getId()));
        assertTrue(savedTicket.isPresent());
        assertEquals(networkDepartment.getId(), savedTicket.get().getDepartment().getId());
        assertEquals(networkAdminUser.getId(), savedTicket.get().getAssignedTo().getId());
    }
    
    @Test
    void autoRouteTicket_ShouldHandleLowConfidencePredictions() throws Exception {
        // Arrange - Mock AI classification with low confidence
        Classifications lowConfidenceClassifications = new Classifications("department", 
            List.of(
                new Classification("HR", 0.4),
                new Classification("Finance", 0.35),
                new Classification("IT Support", 0.25)
            ));
        
        when(predictor.predict(anyString())).thenReturn(lowConfidenceClassifications);
        
        // Create a ticket with ambiguous content
        TicketDto ticketDto = new TicketDto();
        ticketDto.setTitle("Help needed");
        ticketDto.setDescription("I need assistance with something");
        ticketDto.getCreatedBy().setId(itSupportUser.getId().toString());
        
        // Act - Create and route the ticket
        TicketDto createdTicket = ticketService.create(ticketDto);
        TicketDto routedTicket = routingService.autoRouteTicket(
            UUID.fromString(createdTicket.getId()), 
            "Automated routing with low confidence");
        
        // Assert - Should route to the default department (first department in this case)
        assertNotNull(routedTicket);
        assertNotNull(routedTicket.getDepartment());
        
        // The ticket should be assigned to a user in the default department
        Optional<Ticket> savedTicket = ticketRepository.findById(UUID.fromString(routedTicket.getId()));
        assertTrue(savedTicket.isPresent());
        assertNotNull(savedTicket.get().getAssignedTo());
    }
    
    @Test
    void manualRouting_ShouldOverrideAutoRouting() throws Exception {
        // Arrange - Mock AI classification
        Classifications classifications = new Classifications("department", 
            List.of(new Classification("IT Support", 0.9)));
        
        when(predictor.predict(anyString())).thenReturn(classifications);
        
        // Create a ticket
        TicketDto ticketDto = new TicketDto();
        ticketDto.setTitle("Software installation");
        ticketDto.setDescription("Need help installing development tools");
        ticketDto.getCreatedBy().setId(itSupportUser.getId().toString());
        
        // Act - Create and manually route to Network department
        TicketDto createdTicket = ticketService.create(ticketDto);
        UUID ticketId = UUID.fromString(createdTicket.getId());
        
        // Manual routing to Network department
        TicketDto manuallyRouted = routingService.manualRouteToDepartment(
            ticketId, 
            networkDepartment.getId(), 
            "Manually routing to Network team");
        
        // Auto-assign should still work
        TicketDto assignedTicket = routingService.autoRouteTicket(ticketId, "Auto-assigning user");
        
        // Assert
        assertEquals("Network Admin", assignedTicket.getDepartment().getName());
        assertEquals(networkAdminUser.getFullName(), assignedTicket.getAssignedTo().getFullName());
    }
    
    @Test
    void loadBalancing_ShouldDistributeTicketsEvenly() throws Exception {
        // Create multiple users in the same department
        User user1 = createUser("Alice", "alice@example.com", itDepartment, Set.of("java", "spring"));
        User user2 = createUser("Bob", "bob@example.com", itDepartment, Set.of("python", "django"));
        User user3 = createUser("Charlie", "charlie@example.com", itDepartment, Set.of("javascript", "react"));
        
        // Mock AI classification for IT Support
        Classifications classifications = new Classifications("department", 
            List.of(new Classification("IT Support", 0.95)));
        when(predictor.predict(anyString())).thenReturn(classifications);
        
        // Create and route multiple tickets
        for (int i = 0; i < 6; i++) {
            TicketDto ticketDto = new TicketDto();
            ticketDto.setTitle("Test Ticket " + i);
            ticketDto.setDescription("This is test ticket " + i);
            ticketDto.getCreatedBy().setId(itSupportUser.getId().toString());
            
            TicketDto createdTicket = ticketService.create(ticketDto);
            routingService.autoRouteTicket(
                UUID.fromString(createdTicket.getId()), 
                "Auto-routing ticket " + i);
        }
        
        // Check distribution
        long aliceTickets = ticketRepository.countByAssignedTo(user1);
        long bobTickets = ticketRepository.countByAssignedTo(user2);
        long charlieTickets = ticketRepository.countByAssignedTo(user3);
        
        // Assert that tickets are distributed relatively evenly
        assertTrue(aliceTickets > 0 && aliceTickets <= 3);
        assertTrue(bobTickets > 0 && bobTickets <= 3);
        assertTrue(charlieTickets > 0 && charlieTickets <= 3);
        assertEquals(6, aliceTickets + bobTickets + charlieTickets);
    }
    
    private User createUser(String name, String email, Department department, Set<String> skills) {
        User user = new User();
        user.setFullName(name);
        user.setEmail(email);
        user.setActive(true);
        user.setAvailable(true);
        user.setDepartment(department);
        user.setSkills(skills);
        return userRepository.save(user);
    }
}
