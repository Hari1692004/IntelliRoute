package com.intelliroute.ticket.controller;

import com.intelliroute.common.controller.BaseController;
import com.intelliroute.common.dto.ApiResponse;
import com.intelliroute.common.dto.TicketRequestDto;
import com.intelliroute.common.dto.TicketResponseDto;
import com.intelliroute.common.enums.TicketPriority;
import com.intelliroute.common.enums.TicketStatus;
import com.intelliroute.ticket.service.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping(
    value = "/api/v1/tickets", 
    produces = MediaType.APPLICATION_JSON_VALUE
)
@Tag(
    name = "Ticket Management", 
    description = "APIs for creating, retrieving, updating, and managing support tickets"
)
public class TicketController extends BaseController<TicketResponseDto, UUID> {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        super(ticketService, "Ticket");
        this.ticketService = ticketService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
        summary = "Create a new ticket", 
        description = "Creates a new support ticket with the provided details"
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "201", 
            description = "Ticket created successfully",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ApiResponse.class),
                examples = @ExampleObject(
                    value = """
                    {
                      "success": true,
                      "message": "Ticket created successfully",
                      "data": {
                        "id": "550e8400-e29b-41d4-a716-446655440000",
                        "title": "Network connectivity issues",
                        "description": "Unable to connect to the office WiFi",
                        "status": "OPEN",
                        "priority": "MEDIUM",
                        "createdAt": "2025-01-01T10:00:00Z"
                      }
                    }
                    """
                )
            )
        ),
        @ApiResponse(
            responseCode = "400", 
            description = "Invalid input provided",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ApiResponse.class)
            )
        )
    })
    public ResponseEntity<ApiResponse<TicketResponseDto>> createTicket(
            @Validated(TicketRequestDto.CreateValidationGroup.class)
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Ticket creation request",
                required = true,
                content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = TicketRequestDto.class),
                    examples = @ExampleObject(
                        value = """
                        {
                          "title": "Network connectivity issues",
                          "description": "Unable to connect to the office WiFi",
                          "priority": "MEDIUM",
                          "createdBy": {
                            "id": "550e8400-e29b-41d4-a716-446655440000"
                          },
                          "department": {
                            "id": "550e8400-e29b-41d4-a716-446655440001"
                          }
                        }
                        """
                    )
                )
            )
            @RequestBody TicketRequestDto request) {
        return super.create(request);
    }

    @GetMapping("/{id}")
    @Operation(
        summary = "Get ticket by ID", 
        description = "Retrieves detailed information about a specific ticket by its unique identifier"
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200", 
            description = "Ticket retrieved successfully",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ApiResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "404", 
            description = "Ticket not found",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ApiResponse.class)
            )
        )
    })
    public ResponseEntity<ApiResponse<TicketResponseDto>> getTicket(
            @Parameter(
                name = "id",
                description = "Unique identifier of the ticket",
                required = true,
                example = "550e8400-e29b-41d4-a716-446655440000"
            )
            @PathVariable UUID id) {
        return super.getById(id);
    }

    @PutMapping(
        value = "/{id}",
        consumes = MediaType.APPLICATION_JSON_VALUE
    )
    @Operation(
        summary = "Update ticket", 
        description = "Updates an existing ticket with the provided details"
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200", 
            description = "Ticket updated successfully",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ApiResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "400", 
            description = "Invalid input provided",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ApiResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "404", 
            description = "Ticket not found",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ApiResponse.class)
            )
        )
    })
    public ResponseEntity<ApiResponse<TicketResponseDto>> updateTicket(
            @Parameter(
                name = "id",
                description = "Unique identifier of the ticket to update",
                required = true,
                example = "550e8400-e29b-41d4-a716-446655440000"
            )
            @PathVariable UUID id,
            @Validated(TicketRequestDto.UpdateValidationGroup.class)
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Ticket update request",
                required = true,
                content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = TicketRequestDto.class),
                    examples = @ExampleObject(
                        value = """
                        {
                          "title": "Updated ticket title",
                          "description": "Updated ticket description",
                          "status": "IN_PROGRESS",
                          "priority": "HIGH"
                        }
                        """
                    )
                )
            )
            @RequestBody TicketRequestDto request) {
        return super.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(
        summary = "Delete a ticket", 
        description = "Permanently deletes a ticket by its unique identifier"
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "204", 
            description = "Ticket deleted successfully"
        ),
        @ApiResponse(
            responseCode = "404", 
            description = "Ticket not found",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ApiResponse.class)
            )
        )
    })
    public ResponseEntity<ApiResponse<Void>> deleteTicket(
            @Parameter(
                name = "id",
                description = "Unique identifier of the ticket to delete",
                required = true,
                example = "550e8400-e29b-41d4-a716-446655440000"
            )
            @PathVariable UUID id) {
        return super.delete(id);
    }

    @GetMapping
    @Operation(
        summary = "Get all tickets with pagination", 
        description = "Retrieves a paginated and sorted list of tickets with filtering options"
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200", 
            description = "Tickets retrieved successfully",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ApiResponse.class)
            )
        )
    })
    public ResponseEntity<ApiResponse<Page<TicketResponseDto>>> getAllTickets(
            @ParameterObject
            @PageableDefault(
                size = 20, 
                sort = "createdAt", 
                direction = Sort.Direction.DESC
            ) 
            @Parameter(
                name = "page",
                description = "Page number (0-based)",
                example = "0"
            )
            @Parameter(
                name = "size",
                description = "Number of items per page",
                example = "20"
            )
            @Parameter(
                name = "sort",
                description = "Sorting criteria in the format: property,asc|desc. Multiple sort criteria are supported.",
                example = "createdAt,desc"
            )
            Pageable pageable) {
        return super.getAll(pageable);
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Get tickets by status", description = "Retrieves tickets filtered by status")
    public ResponseEntity<ApiResponse<Page<TicketResponseDto>>> getTicketsByStatus(
            @PathVariable TicketStatus status,
            Pageable pageable) {
        Page<TicketResponseDto> tickets = ticketService.findByStatus(status, pageable);
        return ResponseEntity.ok(ApiResponse.success(tickets, "Tickets retrieved successfully"));
    }

    @GetMapping("/assigned-to/{userId}")
    @Operation(summary = "Get tickets assigned to user", description = "Retrieves tickets assigned to a specific user")
    public ResponseEntity<ApiResponse<Page<TicketResponseDto>>> getTicketsAssignedTo(
            @PathVariable UUID userId,
            Pageable pageable) {
        Page<TicketResponseDto> tickets = ticketService.findByAssignedTo(userId, pageable);
        return ResponseEntity.ok(ApiResponse.success(tickets, "Tickets retrieved successfully"));
    }

    @GetMapping("/created-by/{userId}")
    @Operation(summary = "Get tickets created by user", description = "Retrieves tickets created by a specific user")
    public ResponseEntity<ApiResponse<Page<TicketResponseDto>>> getTicketsCreatedBy(
            @PathVariable UUID userId,
            Pageable pageable) {
        Page<TicketResponseDto> tickets = ticketService.findByCreatedBy(userId, pageable);
        return ResponseEntity.ok(ApiResponse.success(tickets, "Tickets retrieved successfully"));
    }

    @GetMapping("/department/{departmentId}")
    @Operation(summary = "Get tickets by department", description = "Retrieves tickets assigned to a specific department")
    public ResponseEntity<ApiResponse<Page<TicketResponseDto>>> getTicketsByDepartment(
            @PathVariable UUID departmentId,
            Pageable pageable) {
        Page<TicketResponseDto> tickets = ticketService.findByDepartment(departmentId, pageable);
        return ResponseEntity.ok(ApiResponse.success(tickets, "Tickets retrieved successfully"));
    }

    @PostMapping("/{id}/assign")
    @Operation(summary = "Assign ticket", description = "Assigns a ticket to a user")
    public ResponseEntity<ApiResponse<TicketResponseDto>> assignTicket(
            @PathVariable UUID id,
            @RequestParam UUID userId,
            @RequestParam(required = false) String comment) {
        TicketResponseDto ticket = ticketService.assignToUser(id, userId, comment);
        return ResponseEntity.ok(ApiResponse.success(ticket, "Ticket assigned successfully"));
    }

    @PostMapping("/{id}/status")
    @Operation(summary = "Update ticket status", description = "Updates the status of a ticket")
    public ResponseEntity<ApiResponse<TicketResponseDto>> updateTicketStatus(
            @PathVariable UUID id,
            @RequestParam TicketStatus status,
            @RequestParam(required = false) String comment) {
        TicketResponseDto ticket = ticketService.updateStatus(id, status, comment);
        return ResponseEntity.ok(ApiResponse.success(ticket, "Ticket status updated successfully"));
    }

    @PostMapping("/{id}/escalate")
    @Operation(summary = "Escalate ticket", description = "Escalates a ticket to a higher priority")
    public ResponseEntity<ApiResponse<TicketResponseDto>> escalateTicket(
            @PathVariable UUID id,
            @RequestParam(required = false) String comment) {
        TicketResponseDto ticket = ticketService.escalate(id, comment);
        return ResponseEntity.ok(ApiResponse.success(ticket, "Ticket escalated successfully"));
    }

    @PostMapping("/{id}/close")
    @Operation(summary = "Close ticket", description = "Closes a ticket with optional resolution")
    public ResponseEntity<ApiResponse<TicketResponseDto>> closeTicket(
            @PathVariable UUID id,
            @RequestParam(required = false) String resolution,
            @RequestParam(required = false) String comment) {
        TicketResponseDto ticket = ticketService.close(id, resolution, comment);
        return ResponseEntity.ok(ApiResponse.success(ticket, "Ticket closed successfully"));
    }
}
