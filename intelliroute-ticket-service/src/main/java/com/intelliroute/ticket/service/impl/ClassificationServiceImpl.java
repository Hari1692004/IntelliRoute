package com.intelliroute.ticket.service.impl;

import ai.djl.Model;
import ai.djl.inference.Predictor;
import ai.djl.modality.Classifications;
import ai.djl.modality.Classifications.Classification;
import ai.djl.translate.TranslateException;
import com.intelliroute.common.exception.ResourceNotFoundException;
import com.intelliroute.common.model.Department;
import com.intelliroute.common.model.Ticket;
import com.intelliroute.common.repository.DepartmentRepository;
import com.intelliroute.common.repository.TicketRepository;
import com.intelliroute.ticket.service.ClassificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClassificationServiceImpl implements ClassificationService {

    private final TicketRepository ticketRepository;
    private final DepartmentRepository departmentRepository;
    private final Model classificationModel;

    @Override
    @Async("taskExecutor")
    @Transactional(readOnly = true)
    public CompletableFuture<Department> classifyTicketAsync(UUID ticketId) {
        return CompletableFuture.completedFuture(classifyTicket(ticketId));
    }

    @Override
    @Transactional(readOnly = true)
    public Department classifyTicket(UUID ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", "id", ticketId.toString()));
        
        // Combine title and description for classification
        String text = (ticket.getTitle() + " " + ticket.getDescription()).trim();
        
        try (Predictor<String, Classifications> predictor = classificationModel.newPredictor()) {
            // Get department predictions
            Classifications classifications = predictor.predict(text);
            
            // Get the most likely department
            Optional<Classification> bestMatch = classifications.best();
            if (bestMatch.isPresent()) {
                String departmentName = bestMatch.get().getClassName();
                double probability = bestMatch.get().getProbability();
                
                log.debug("Suggested department '{}' with probability {}", departmentName, probability);
                
                // Only return if confidence is above threshold
                if (probability > 0.5) {
                    return departmentRepository.findByName(departmentName)
                            .orElseGet(() -> {
                                log.warn("Predicted department '{}' not found in database", departmentName);
                                return null;
                            });
                }
            }
        } catch (TranslateException | IOException e) {
            log.error("Error predicting department for ticket {}: {}", ticketId, e.getMessage(), e);
        }
        
        return null;
    }
}
