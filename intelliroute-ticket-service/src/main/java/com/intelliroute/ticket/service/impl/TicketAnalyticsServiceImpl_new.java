package com.intelliroute.ticket.service.impl;

import com.intelliroute.common.enums.TicketPriority;
import com.intelliroute.common.enums.TicketStatus;
import com.intelliroute.common.model.Department;
import com.intelliroute.common.model.User;
import com.intelliroute.ticket.model.Ticket;
import com.intelliroute.ticket.model.TicketAudit;
import com.intelliroute.ticket.repository.TicketAuditRepository;
import com.intelliroute.ticket.repository.TicketRepository;
import com.intelliroute.ticket.service.TicketAnalyticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TicketAnalyticsServiceImpl implements TicketAnalyticsService {

    private final TicketRepository ticketRepository;
    private final TicketAuditRepository ticketAuditRepository;

    @Override
    @Transactional(readOnly = true)
    public Map<TicketStatus, Long> getTicketCountByStatus() {
        log.debug("Getting ticket count by status");
        try {
            return ticketRepository.countByStatus()
                    .stream()
                    .collect(Collectors.toMap(
                            tuple -> (TicketStatus) tuple[0],
                            tuple -> (Long) tuple[1],
                            (existing, replacement) -> existing,
                            LinkedHashMap::new
                    ));
        } catch (Exception e) {
            log.error("Error getting ticket count by status", e);
            return Collections.emptyMap();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Map<TicketPriority, Long> getTicketCountByPriority() {
        log.debug("Getting ticket count by priority");
        try {
            return ticketRepository.countByPriority()
                    .stream()
                    .collect(Collectors.toMap(
                            tuple -> (TicketPriority) tuple[0],
                            tuple -> (Long) tuple[1],
                            (existing, replacement) -> existing,
                            LinkedHashMap::new
                    ));
        } catch (Exception e) {
            log.error("Error getting ticket count by priority", e);
            return Collections.emptyMap();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Department, Long> getTicketCountByDepartment() {
        log.debug("Getting ticket count by department");
        return ticketRepository.countByDepartment()
                .stream()
                .collect(Collectors.toMap(
                        tuple -> (Department) tuple[0],
                        tuple -> (Long) tuple[1]
                ));
    }

    @Override
    @Transactional(readOnly = true)
    public Map<User, Long> getTicketCountByAssignee() {
        log.debug("Getting ticket count by assignee");
        return ticketRepository.countByAssignee()
                .stream()
                .collect(Collectors.toMap(
                        tuple -> (User) tuple[0],
                        tuple -> (Long) tuple[1]
                ));
    }

    @Override
    @Transactional(readOnly = true)
    public double getAverageResolutionTime() {
        log.debug("Calculating average resolution time");
        Double avgResolutionTime = ticketRepository.findAverageResolutionTime();
        return avgResolutionTime != null ? avgResolutionTime : 0.0;
    }

    @Override
    @Transactional(readOnly = true)
    public double getAverageResponseTime() {
        log.debug("Calculating average response time");
        Double avgResponseTime = ticketRepository.findAverageResponseTime();
        return avgResponseTime != null ? avgResponseTime : 0.0;
    }

    @Override
    @Transactional(readOnly = true)
    public long getTicketCountByDateRange(LocalDate startDate, LocalDate endDate) {
        log.debug("Getting ticket count from {} to {}", startDate, endDate);
        return ticketRepository.countByCreatedAtBetween(
                startDate.atStartOfDay(),
                endDate.plusDays(1).atStartOfDay()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public long getResolvedTicketCountByDateRange(LocalDate startDate, LocalDate endDate) {
        log.debug("Getting resolved ticket count from {} to {}", startDate, endDate);
        return ticketRepository.countByStatusAndResolvedAtBetween(
                TicketStatus.RESOLVED,
                startDate.atStartOfDay(),
                endDate.plusDays(1).atStartOfDay()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public double getFirstResponseTime(String ticketId) {
        log.debug("Getting first response time for ticket {}", ticketId);
        return ticketAuditRepository.findFirstResponseTime(ticketId)
                .orElse(-1.0);
    }

    @Override
    @Transactional(readOnly = true)
    public double getResolutionTime(String ticketId) {
        log.debug("Getting resolution time for ticket {}", ticketId);
        return ticketRepository.findResolutionTime(ticketId)
                .orElse(-1.0);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<LocalDate, TicketDailyStats> getDailyTicketStats(LocalDate startDate, LocalDate endDate) {
        log.debug("Getting daily ticket stats from {} to {}", startDate, endDate);
        
        // Get created counts by day
        Map<LocalDate, Long> createdByDay = ticketRepository.countCreatedByDay(startDate, endDate.plusDays(1));
        
        // Get resolved counts by day
        Map<LocalDate, Long> resolvedByDay = ticketRepository.countResolvedByDay(startDate, endDate.plusDays(1));
        
        // Get closed counts by day
        Map<LocalDate, Long> closedByDay = ticketRepository.countClosedByDay(startDate, endDate.plusDays(1));
        
        // Combine into daily stats
        Map<LocalDate, TicketDailyStats> result = new LinkedHashMap<>();
        
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            long created = createdByDay.getOrDefault(current, 0L);
            long resolved = resolvedByDay.getOrDefault(current, 0L);
            long closed = closedByDay.getOrDefault(current, 0L);
            
            result.put(current, new TicketDailyStats(created, resolved, closed));
            current = current.plusDays(1);
        }
        
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Integer, Long> getBusiestHours() {
        log.debug("Getting busiest hours");
        return ticketRepository.countByHourOfDay()
                .stream()
                .collect(Collectors.toMap(
                        tuple -> (Integer) tuple[0],
                        tuple -> (Long) tuple[1]
                ));
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Integer, Long> getBusiestDays() {
        log.debug("Getting busiest days");
        return ticketRepository.countByDayOfWeek()
                .stream()
                .collect(Collectors.toMap(
                        tuple -> (Integer) tuple[0],
                        tuple -> (Long) tuple[1]
                ));
    }

    @Override
    @Transactional(readOnly = true)
    public Map<LocalDate, Long> getTicketBacklog(LocalDate startDate, LocalDate endDate) {
        log.debug("Getting ticket backlog from {} to {}", startDate, endDate);
        
        // Get created and closed counts by day
        Map<LocalDate, Long> createdByDay = ticketRepository.countCreatedByDay(startDate, endDate.plusDays(1));
        Map<LocalDate, Long> closedByDay = ticketRepository.countClosedByDay(startDate, endDate.plusDays(1));
        
        // Calculate running total
        Map<LocalDate, Long> backlog = new LinkedHashMap<>();
        long runningTotal = ticketRepository.countByCreatedAtBefore(startDate.atStartOfDay());
        
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            long created = createdByDay.getOrDefault(current, 0L);
            long closed = closedByDay.getOrDefault(current, 0L);
            
            runningTotal += (created - closed);
            backlog.put(current, runningTotal);
            
            current = current.plusDays(1);
        }
        
        return backlog;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<TicketStatus, Double> getTicketAgingReport() {
        log.debug("Getting ticket aging report");
        return ticketRepository.findAverageAgeByStatus()
                .stream()
                .collect(Collectors.toMap(
                        tuple -> (TicketStatus) tuple[0],
                        tuple -> (Double) tuple[1]
                ));
    }

    @Override
    @Transactional(readOnly = true)
    public Map<User, Long> getTopSubmitters(int limit) {
        log.debug("Getting top {} submitters", limit);
        return ticketRepository.findTopSubmitters(PageRequest.of(0, limit))
                .stream()
                .collect(Collectors.toMap(
                        tuple -> (User) tuple[0],
                        tuple -> (Long) tuple[1]
                ));
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> getTicketVolumeByPeriod(String period) {
        log.debug("Getting ticket volume by {}", period);
        
        switch (period.toLowerCase()) {
            case "day":
                return ticketRepository.countByDay()
                        .stream()
                        .collect(Collectors.toMap(
                                tuple -> ((LocalDate) tuple[0]).toString(),
                                tuple -> (Long) tuple[1]
                        ));
                
            case "week":
                return ticketRepository.countByWeek()
                        .stream()
                        .collect(Collectors.toMap(
                                tuple -> tuple[0].toString(),
                                tuple -> (Long) tuple[1]
                        ));
                
            case "month":
                return ticketRepository.countByMonth()
                        .stream()
                        .collect(Collectors.toMap(
                                tuple -> ((YearMonth) tuple[0]).toString(),
                                tuple -> (Long) tuple[1]
                        ));
                
            case "quarter":
                return ticketRepository.countByQuarter()
                        .stream()
                        .collect(Collectors.toMap(
                                tuple -> tuple[0].toString(),
                                tuple -> (Long) tuple[1]
                        ));
                
            case "year":
                return ticketRepository.countByYear()
                        .stream()
                        .collect(Collectors.toMap(
                                tuple -> tuple[0].toString(),
                                tuple -> (Long) tuple[1]
                        ));
                
            default:
                throw new IllegalArgumentException("Invalid period. Must be one of: day, week, month, quarter, year");
        }
    }

    @Override
    @Transactional
    public void recordStatusChange(String ticketId, String oldStatus, String newStatus, LocalDateTime timestamp) {
        log.debug("Recording status change for ticket {}: {} -> {}", ticketId, oldStatus, newStatus);
        // In a real implementation, this would store the status change in a dedicated audit table
        log.info("Ticket {} status changed from {} to {} at {}", ticketId, oldStatus, newStatus, timestamp);
    }

    @Override
    @Transactional
    public void recordAssignmentChange(String ticketId, String oldAssigneeId, String newAssigneeId, LocalDateTime timestamp) {
        log.debug("Recording assignment change for ticket {}: {} -> {}", ticketId, oldAssigneeId, newAssigneeId);
        // In a real implementation, this would store the assignment change in a dedicated audit table
        log.info("Ticket {} assignment changed from {} to {} at {}", ticketId, oldAssigneeId, newAssigneeId, timestamp);
    }

    @Override
    @Transactional
    public void recordResponse(String ticketId, String responderId, LocalDateTime timestamp) {
        log.debug("Recording response for ticket {} by user {} at {}", ticketId, responderId, timestamp);
        // In a real implementation, this would store the response in a dedicated audit table
        log.info("Response recorded for ticket {} by user {} at {}", ticketId, responderId, timestamp);
    }
}
