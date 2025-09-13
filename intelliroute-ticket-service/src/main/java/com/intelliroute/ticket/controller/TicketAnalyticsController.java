package com.intelliroute.ticket.controller;

import com.intelliroute.common.dto.ApiResponse;
import com.intelliroute.common.enums.TicketPriority;
import com.intelliroute.common.enums.TicketStatus;
import com.intelliroute.common.model.Department;
import com.intelliroute.common.model.User;
import com.intelliroute.ticket.service.TicketAnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/analytics/tickets")
@Tag(name = "Ticket Analytics", description = "APIs for ticket analytics and reporting")
@RequiredArgsConstructor
public class TicketAnalyticsController {

    private final TicketAnalyticsService analyticsService;

    @GetMapping("/count/by-status")
    @Operation(summary = "Get ticket count by status", description = "Returns a count of tickets grouped by their current status")
    public ResponseEntity<ApiResponse<Map<TicketStatus, Long>>> getTicketCountByStatus() {
        return ResponseEntity.ok(ApiResponse.success(analyticsService.getTicketCountByStatus(), "Ticket count by status retrieved successfully"));
    }

    @GetMapping("/count/by-priority")
    @Operation(summary = "Get ticket count by priority", description = "Returns a count of tickets grouped by their priority")
    public ResponseEntity<ApiResponse<Map<TicketPriority, Long>>> getTicketCountByPriority() {
        return ResponseEntity.ok(ApiResponse.success(analyticsService.getTicketCountByPriority(), "Ticket count by priority retrieved successfully"));
    }

    @GetMapping("/count/by-department")
    @Operation(summary = "Get ticket count by department", description = "Returns a count of tickets grouped by department")
    public ResponseEntity<ApiResponse<Map<Department, Long>>> getTicketCountByDepartment() {
        return ResponseEntity.ok(ApiResponse.success(analyticsService.getTicketCountByDepartment(), "Ticket count by department retrieved successfully"));
    }

    @GetMapping("/count/by-assignee")
    @Operation(summary = "Get ticket count by assignee", description = "Returns a count of tickets grouped by assignee")
    public ResponseEntity<ApiResponse<Map<User, Long>>> getTicketCountByAssignee() {
        return ResponseEntity.ok(ApiResponse.success(analyticsService.getTicketCountByAssignee(), "Ticket count by assignee retrieved successfully"));
    }

    @GetMapping("/metrics/average-resolution-time")
    @Operation(summary = "Get average resolution time", description = "Returns the average time taken to resolve tickets in hours")
    public ResponseEntity<ApiResponse<Double>> getAverageResolutionTime() {
        return ResponseEntity.ok(ApiResponse.success(analyticsService.getAverageResolutionTime(), "Average resolution time retrieved successfully"));
    }

    @GetMapping("/metrics/average-response-time")
    @Operation(summary = "Get average response time", description = "Returns the average time taken to first respond to tickets in hours")
    public ResponseEntity<ApiResponse<Double>> getAverageResponseTime() {
        return ResponseEntity.ok(ApiResponse.success(analyticsService.getAverageResponseTime(), "Average response time retrieved successfully"));
    }

    @GetMapping("/volume")
    @Operation(summary = "Get ticket volume by date range", 
              description = "Returns the number of tickets created and resolved within the specified date range")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getTicketVolume(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        long created = analyticsService.getTicketCountByDateRange(startDate, endDate);
        long resolved = analyticsService.getResolvedTicketCountByDateRange(startDate, endDate);
        
        return ResponseEntity.ok(ApiResponse.success(
            Map.of(
                "startDate", startDate,
                "endDate", endDate,
                "ticketsCreated", created,
                "ticketsResolved", resolved,
                "netChange", (created - resolved)
            ),
            "Ticket volume retrieved successfully"
        ));
    }

    @GetMapping("/daily-stats")
    @Operation(summary = "Get daily ticket statistics", 
              description = "Returns daily statistics for tickets created, resolved, and closed within the date range")
    public ResponseEntity<ApiResponse<Map<LocalDate, TicketAnalyticsService.TicketDailyStats>>> getDailyTicketStats(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        return ResponseEntity.ok(ApiResponse.success(
            analyticsService.getDailyTicketStats(startDate, endDate),
            "Daily ticket statistics retrieved successfully"
        ));
    }

    @GetMapping("/busy-hours")
    @Operation(summary = "Get busiest hours for ticket creation", 
              description = "Returns the distribution of ticket creation by hour of day")
    public ResponseEntity<ApiResponse<Map<Integer, Long>>> getBusiestHours() {
        return ResponseEntity.ok(ApiResponse.success(
            analyticsService.getBusiestHours(),
            "Busiest hours retrieved successfully"
        ));
    }

    @GetMapping("/busy-days")
    @Operation(summary = "Get busiest days for ticket creation", 
              description = "Returns the distribution of ticket creation by day of week")
    public ResponseEntity<ApiResponse<Map<Integer, Long>>> getBusiestDays() {
        return ResponseEntity.ok(ApiResponse.success(
            analyticsService.getBusiestDays(),
            "Busiest days retrieved successfully"
        ));
    }

    @GetMapping("/backlog")
    @Operation(summary = "Get ticket backlog over time", 
              description = "Returns the number of open tickets over the specified date range")
    public ResponseEntity<ApiResponse<Map<LocalDate, Long>>> getTicketBacklog(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        return ResponseEntity.ok(ApiResponse.success(
            analyticsService.getTicketBacklog(startDate, endDate),
            "Ticket backlog retrieved successfully"
        ));
    }

    @GetMapping("/aging")
    @Operation(summary = "Get ticket aging report", 
              description = "Returns the average age of tickets in each status")
    public ResponseEntity<ApiResponse<Map<TicketStatus, Double>>> getTicketAgingReport() {
        return ResponseEntity.ok(ApiResponse.success(
            analyticsService.getTicketAgingReport(),
            "Ticket aging report retrieved successfully"
        ));
    }

    @GetMapping("/top-submitters")
    @Operation(summary = "Get top ticket submitters", 
              description = "Returns the users who have submitted the most tickets")
    public ResponseEntity<ApiResponse<Map<User, Long>>> getTopSubmitters(
            @RequestParam(defaultValue = "10") int limit) {
        
        return ResponseEntity.ok(ApiResponse.success(
            analyticsService.getTopSubmitters(limit),
            "Top submitters retrieved successfully"
        ));
    }

    @GetMapping("/volume/{period}")
    @Operation(summary = "Get ticket volume by time period", 
              description = "Returns ticket counts grouped by the specified time period (day, week, month, quarter, year)")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getTicketVolumeByPeriod(
            @PathVariable String period) {
        
        return ResponseEntity.ok(ApiResponse.success(
            analyticsService.getTicketVolumeByPeriod(period),
            String.format("Ticket volume by %s retrieved successfully", period)
        ));
    }
}
