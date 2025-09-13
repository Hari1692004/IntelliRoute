package com.intelliroute.ticket.service;

import com.intelliroute.common.enums.TicketPriority;
import com.intelliroute.common.enums.TicketStatus;
import com.intelliroute.common.model.Department;
import com.intelliroute.common.model.User;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Service for generating analytics and reports on tickets.
 */
public interface TicketAnalyticsService {

    /**
     * Get ticket statistics by status.
     * @return A map of status to ticket count
     */
    Map<TicketStatus, Long> getTicketCountByStatus();
    
    /**
     * Get ticket statistics by priority.
     * @return A map of priority to ticket count
     */
    Map<TicketPriority, Long> getTicketCountByPriority();
    
    /**
     * Get ticket statistics by department.
     * @return A map of department to ticket count
     */
    Map<Department, Long> getTicketCountByDepartment();
    
    /**
     * Get ticket statistics by assignee.
     * @return A map of user to ticket count
     */
    Map<User, Long> getTicketCountByAssignee();
    
    /**
     * Get the average time to resolution for resolved/closed tickets.
     * @return Average time to resolution in hours
     */
    double getAverageResolutionTime();
    
    /**
     * Get the average response time for tickets.
     * @return Average response time in hours
     */
    double getAverageResponseTime();
    
    /**
     * Get the number of tickets created within a date range.
     * @param startDate Start date (inclusive)
     * @param endDate End date (inclusive)
     * @return Number of tickets created in the date range
     */
    long getTicketCountByDateRange(LocalDate startDate, LocalDate endDate);
    
    /**
     * Get the number of tickets resolved within a date range.
     * @param startDate Start date (inclusive)
     * @param endDate End date (inclusive)
     * @return Number of tickets resolved in the date range
     */
    long getResolvedTicketCountByDateRange(LocalDate startDate, LocalDate endDate);
    
    /**
     * Get the first response time for a ticket.
     * @param ticketId The ID of the ticket
     * @return Time to first response in hours, or -1 if no response yet
     */
    double getFirstResponseTime(String ticketId);
    
    /**
     * Get the resolution time for a ticket.
     * @param ticketId The ID of the ticket
     * @return Time to resolution in hours, or -1 if not resolved
     */
    double getResolutionTime(String ticketId);
    
    /**
     * Get the number of tickets created, resolved, and closed by day for a date range.
     * @param startDate Start date (inclusive)
     * @param endDate End date (inclusive)
     * @return A map of date to ticket statistics for that date
     */
    Map<LocalDate, TicketDailyStats> getDailyTicketStats(LocalDate startDate, LocalDate endDate);
    
    /**
     * Get the busiest times of day for ticket creation.
     * @return A map of hour (0-23) to number of tickets created
     */
    Map<Integer, Long> getBusiestHours();
    
    /**
     * Get the busiest days of the week for ticket creation.
     * @return A map of day of week (1-7) to number of tickets created
     */
    Map<Integer, Long> getBusiestDays();
    
    /**
     * Get the ticket backlog (number of open tickets) over time.
     * @param startDate Start date (inclusive)
     * @param endDate End date (inclusive)
     * @return A map of date to number of open tickets on that date
     */
    Map<LocalDate, Long> getTicketBacklog(LocalDate startDate, LocalDate endDate);
    
    /**
     * Get the ticket aging report (how long tickets have been in each status).
     * @return A map of status to average age in days
     */
    Map<TicketStatus, Double> getTicketAgingReport();
    
    /**
     * Get the top ticket submitters.
     * @param limit Maximum number of submitters to return
     * @return A map of user to number of tickets submitted
     */
    Map<User, Long> getTopSubmitters(int limit);
    
    /**
     * Get the ticket volume by time period.
     * @param period Time period (e.g., "day", "week", "month", "quarter", "year")
     * @return A map of period to ticket count
     */
    Map<String, Long> getTicketVolumeByPeriod(String period);
    
    /**
     * Record a ticket status change for analytics.
     * @param ticketId The ID of the ticket
     * @param oldStatus The previous status
     * @param newStatus The new status
     * @param timestamp When the status changed
     */
    void recordStatusChange(String ticketId, String oldStatus, String newStatus, LocalDateTime timestamp);
    
    /**
     * Record a ticket assignment for analytics.
     * @param ticketId The ID of the ticket
     * @param oldAssigneeId The previous assignee ID (may be null)
     * @param newAssigneeId The new assignee ID (may be null)
     * @param timestamp When the assignment changed
     */
    void recordAssignmentChange(String ticketId, String oldAssigneeId, String newAssigneeId, LocalDateTime timestamp);
    
    /**
     * Record a ticket response for analytics.
     * @param ticketId The ID of the ticket
     * @param responderId The ID of the user who responded
     * @param timestamp When the response was made
     */
    void recordResponse(String ticketId, String responderId, LocalDateTime timestamp);
    
    /**
     * Data class for daily ticket statistics.
     */
    class TicketDailyStats {
        private final long created;
        private final long resolved;
        private final long closed;
        
        public TicketDailyStats(long created, long resolved, long closed) {
            this.created = created;
            this.resolved = resolved;
            this.closed = closed;
        }
        
        public long getCreated() {
            return created;
        }
        
        public long getResolved() {
            return resolved;
        }
        
        public long getClosed() {
            return closed;
        }
        
        public long getNetChange() {
            return created - resolved - closed;
        }
    }
}
