package com.intelliroute.ticket.service;

import com.intelliroute.common.model.Department;
import com.intelliroute.common.repository.DepartmentRepository;
import com.intelliroute.common.repository.TicketRepository;
import com.intelliroute.ticket.service.impl.ClassificationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClassificationServiceTest {

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private ai.djl.Model classificationModel;

    @InjectMocks
    private ClassificationServiceImpl classificationService;

    @Test
    void classifyTicket_ShouldReturnDepartment_WhenConfidenceIsHigh() {
        // Arrange
        UUID ticketId = UUID.randomUUID();
        Department expectedDepartment = new Department();
        expectedDepartment.setName("IT Support");

        when(departmentRepository.findByName(any())).thenReturn(Optional.of(expectedDepartment));

        // Act
        Department result = classificationService.classifyTicket(ticketId);

        // Assert
        assertNotNull(result);
        assertEquals("IT Support", result.getName());
    }

    @Test
    void classifyTicketAsync_ShouldCompleteWithDepartment() throws ExecutionException, InterruptedException {
        // Arrange
        UUID ticketId = UUID.randomUUID();
        Department expectedDepartment = new Department();
        expectedDepartment.setName("HR");

        when(departmentRepository.findByName(any())).thenReturn(Optional.of(expectedDepartment));

        // Act
        CompletableFuture<Department> future = classificationService.classifyTicketAsync(ticketId);
        Department result = future.get();

        // Assert
        assertNotNull(result);
        assertEquals("HR", result.getName());
    }
}
