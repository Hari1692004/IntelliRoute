package com.intelliroute.ticket.service.impl;

import ai.djl.Model;
import ai.djl.inference.Predictor;
import ai.djl.modality.Classifications;
import ai.djl.modality.Classifications.Classification;
import ai.djl.translate.TranslateException;
import com.intelliroute.common.enums.TicketPriority;
import com.intelliroute.common.exception.ResourceNotFoundException;
import com.intelliroute.common.model.Department;
import com.intelliroute.common.model.Ticket;
import com.intelliroute.common.model.User;
import com.intelliroute.common.repository.DepartmentRepository;
import com.intelliroute.common.repository.TicketRepository;
import com.intelliroute.common.repository.UserRepository;
import com.intelliroute.ticket.service.AIService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

@Slf4j
@Service
public class AIServiceImpl implements AIService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final Model classificationModel;
    private final Model keywordExtractionModel;

    @Autowired
    public AIServiceImpl(
            TicketRepository ticketRepository,
            UserRepository userRepository,
            DepartmentRepository departmentRepository,
            @Qualifier("classificationModel") Model classificationModel,
            @Qualifier("keywordExtractionModel") Model keywordExtractionModel) {
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.classificationModel = classificationModel;
        this.keywordExtractionModel = keywordExtractionModel;
    }

    @Override
    @Transactional(readOnly = true)
    public Department classifyTicket(Ticket ticket) {
        String text = (ticket.getTitle() + " " + ticket.getDescription()).trim();
        
        try (Predictor<String, Classifications> predictor = classificationModel.newPredictor()) {
            Classifications classifications = predictor.predict(text);
            
            // Get the most likely department
            Optional<Classification> bestMatch = classifications.best();
            if (bestMatch.isPresent()) {
                String departmentName = bestMatch.get().getClassName();
                double probability = bestMatch.get().getProbability();
                
                log.debug("Classified ticket '{}' to department '{}' with probability {}", 
                        ticket.getTitle(), departmentName, probability);
                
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
            log.error("Error classifying ticket: {}", e.getMessage(), e);
        }
        
        return null;
    }

    @Override
    @Async
    public CompletableFuture<Department> classifyTicketAsync(Ticket ticket) {
        return CompletableFuture.completedFuture(classifyTicket(ticket));
    }

    @Override
    @Transactional(readOnly = true)
    public Department suggestDepartment(UUID ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", "id", ticketId.toString()));
        
        return classifyTicket(ticket);
    }

    @Override
    @Async
    public CompletableFuture<Department> suggestDepartmentAsync(UUID ticketId) {
        return CompletableFuture.completedFuture(suggestDepartment(ticketId));
    }

    @Override
    @Transactional(readOnly = true)
    public User suggestAssignee(UUID ticketId, UUID departmentId) {
        // Get active users in the department
        List<User> departmentUsers = userRepository.findByDepartmentIdAndIsActiveTrue(departmentId);
        if (departmentUsers.isEmpty()) {
            return null;
        }
        
        // Simple round-robin assignment for now
        // In a real implementation, you might consider:
        // 1. Current workload of each user
        // 2. Skill matching with ticket requirements
        // 3. Availability/status of users
        
        // Find user with fewest assigned open tickets
        return departmentUsers.stream()
                .min(Comparator.comparingLong(user -> 
                        ticketRepository.countByAssignedToAndStatusNot(user, "CLOSED")))
                .orElse(null);
    }

    @Override
    @Async
    public CompletableFuture<User> suggestAssigneeAsync(UUID ticketId, UUID departmentId) {
        return CompletableFuture.completedFuture(suggestAssignee(ticketId, departmentId));
    }

    @Override
    public List<String> extractKeywords(Ticket ticket) {
        String text = (ticket.getTitle() + " " + ticket.getDescription()).trim();
        List<String> keywords = new ArrayList<>();
        
        try (Predictor<String, Classifications> predictor = keywordExtractionModel.newPredictor()) {
            Classifications classifications = predictor.predict(text);
            
            // Get top keywords with confidence above threshold
            keywords = classifications.items().stream()
                    .filter(c -> c.getProbability() > 0.3) // Adjust threshold as needed
                    .map(Classification::getClassName)
                    .collect(Collectors.toList());
            
            log.debug("Extracted {} keywords from ticket {}", keywords.size(), ticket.getId());
            
        } catch (TranslateException | IOException e) {
            log.error("Error extracting keywords: {}", e.getMessage(), e);
        }
        
        return keywords;
    }

    @Override
    @Async
    public CompletableFuture<List<String>> extractKeywordsAsync(Ticket ticket) {
        return CompletableFuture.completedFuture(extractKeywords(ticket));
    }

    @Override
    public String calculatePriority(Ticket ticket) {
        // Simple priority calculation based on content analysis
        // In a real implementation, you might consider:
        // 1. Keywords indicating urgency (e.g., "urgent", "blocker", "high priority")
        // 2. Number of users affected
        // 3. Business impact
        
        String text = (ticket.getTitle() + " " + ticket.getDescription()).toLowerCase();
        
        if (text.matches("(?i).*\\b(urgent|critical|blocking|severe|outage|down)\\b.*")) {
            return TicketPriority.HIGH.name();
        } else if (text.matches("(?i).*\\b(important|high priority|asap)\\b.*")) {
            return TicketPriority.HIGH.name();
        } else if (text.matches("(?i).*\\b(normal|medium|standard)\\b.*")) {
            return TicketPriority.MEDIUM.name();
        } else if (text.matches("(?i).*\\b(low|minor|nice to have|when possible)\\b.*")) {
            return TicketPriority.LOW.name();
        }
        
        // Default to medium priority
        return TicketPriority.MEDIUM.name();
    }

    @Override
    @Async
    public CompletableFuture<String> calculatePriorityAsync(Ticket ticket) {
        return CompletableFuture.completedFuture(calculatePriority(ticket));
    }

    // Helper method to calculate text similarity (cosine similarity)
    private double calculateSimilarity(String text1, String text2) {
        // Simple implementation - in a real application, you might use a more sophisticated approach
        // like TF-IDF or word embeddings
        
        if (text1 == null || text2 == null) {
            return 0.0;
        }
        
        Set<String> words1 = new HashSet<>(Arrays.asList(text1.toLowerCase().split("\\s+")));
        Set<String> words2 = new HashSet<>(Arrays.asList(text2.toLowerCase().split("\\s+")));
        
        // Calculate Jaccard similarity
        Set<String> intersection = new HashSet<>(words1);
        intersection.retainAll(words2);
        
        Set<String> union = new HashSet<>(words1);
        union.addAll(words2);
        
        return union.isEmpty() ? 0.0 : (double) intersection.size() / union.size();
    }
}
