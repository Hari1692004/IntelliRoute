package com.intelliroute.ticket.controller;

import com.intelliroute.common.controller.BaseController;
import com.intelliroute.common.dto.ApiResponse;
import com.intelliroute.common.dto.DepartmentRequestDto;
import com.intelliroute.common.dto.DepartmentResponseDto;
import com.intelliroute.ticket.service.DepartmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/departments")
@Tag(name = "Department Management", description = "APIs for managing departments")
public class DepartmentController extends BaseController<DepartmentResponseDto, UUID> {

    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        super(departmentService, "Department");
        this.departmentService = departmentService;
    }

    @PostMapping
    @Operation(summary = "Create a new department", description = "Creates a new department")
    public ResponseEntity<ApiResponse<DepartmentResponseDto>> createDepartment(
            @Valid @RequestBody DepartmentRequestDto request) {
        return super.create((DepartmentRequestDto) request);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get department by ID", description = "Retrieves a department by its unique identifier")
    public ResponseEntity<ApiResponse<DepartmentResponseDto>> getDepartment(@PathVariable UUID id) {
        return super.getById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update department", description = "Updates an existing department")
    public ResponseEntity<ApiResponse<DepartmentResponseDto>> updateDepartment(
            @PathVariable UUID id,
            @Valid @RequestBody DepartmentRequestDto request) {
        return super.update(id, (DepartmentRequestDto) request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete department", description = "Deactivates a department")
    public ResponseEntity<ApiResponse<Void>> deleteDepartment(@PathVariable UUID id) {
        departmentService.deactivate(id);
        return ResponseEntity.ok(
                ApiResponse.success(null, "Department deactivated successfully")
        );
    }

    @GetMapping
    @Operation(summary = "Get all departments", description = "Retrieves a paginated list of all departments")
    public ResponseEntity<ApiResponse<Page<DepartmentResponseDto>>> getAllDepartments(Pageable pageable) {
        return super.getAll(pageable);
    }

    @GetMapping("/active")
    @Operation(summary = "Get all active departments", 
              description = "Retrieves a list of all active departments")
    public ResponseEntity<ApiResponse<Page<DepartmentResponseDto>>> getActiveDepartments(Pageable pageable) {
        Page<DepartmentResponseDto> departments = departmentService.findActive(pageable);
        return ResponseEntity.ok(ApiResponse.success(departments, "Active departments retrieved successfully"));
    }

    @GetMapping("/search")
    @Operation(summary = "Search departments", 
              description = "Searches departments by name or description")
    public ResponseEntity<ApiResponse<Page<DepartmentResponseDto>>> searchDepartments(
            @RequestParam String query,
            Pageable pageable) {
        Page<DepartmentResponseDto> departments = departmentService.search(query, pageable);
        return ResponseEntity.ok(ApiResponse.success(departments, "Departments retrieved successfully"));
    }

    @GetMapping("/parent/{parentId}")
    @Operation(summary = "Get sub-departments", 
              description = "Retrieves all sub-departments of a parent department")
    public ResponseEntity<ApiResponse<Page<DepartmentResponseDto>>> getSubDepartments(
            @PathVariable UUID parentId,
            Pageable pageable) {
        Page<DepartmentResponseDto> departments = departmentService.findByParentId(parentId, pageable);
        return ResponseEntity.ok(ApiResponse.success(departments, "Sub-departments retrieved successfully"));
    }

    @GetMapping("/tree")
    @Operation(summary = "Get department hierarchy", 
              description = "Retrieves the complete department hierarchy as a tree")
    public ResponseEntity<ApiResponse<DepartmentResponseDto>> getDepartmentHierarchy() {
        DepartmentResponseDto hierarchy = departmentService.getDepartmentHierarchy();
        return ResponseEntity.ok(ApiResponse.success(hierarchy, "Department hierarchy retrieved successfully"));
    }

    @PostMapping("/{id}/activate")
    @Operation(summary = "Activate department", 
              description = "Activates a previously deactivated department")
    public ResponseEntity<ApiResponse<DepartmentResponseDto>> activateDepartment(
            @PathVariable UUID id) {
        DepartmentResponseDto department = departmentService.activate(id);
        return ResponseEntity.ok(
                ApiResponse.success(department, "Department activated successfully")
        );
    }

    @PostMapping("/{id}/deactivate")
    @Operation(summary = "Deactivate department", 
              description = "Deactivates a department")
    public ResponseEntity<ApiResponse<DepartmentResponseDto>> deactivateDepartment(
            @PathVariable UUID id) {
        DepartmentResponseDto department = departmentService.deactivate(id);
        return ResponseEntity.ok(
                ApiResponse.success(department, "Department deactivated successfully")
        );
    }

    @GetMapping("/{id}/users")
    @Operation(summary = "Get department users", 
              description = "Retrieves all users belonging to a department")
    public ResponseEntity<ApiResponse<Page<Object>>> getDepartmentUsers(
            @PathVariable UUID id,
            Pageable pageable) {
        Page<Object> users = departmentService.findUsersByDepartment(id, pageable);
        return ResponseEntity.ok(ApiResponse.success(users, "Department users retrieved successfully"));
    }

    @GetMapping("/{id}/stats")
    @Operation(summary = "Get department statistics", 
              description = "Retrieves statistics for a department")
    public ResponseEntity<ApiResponse<Object>> getDepartmentStats(
            @PathVariable UUID id) {
        Object stats = departmentService.getDepartmentStats(id);
        return ResponseEntity.ok(ApiResponse.success(stats, "Department statistics retrieved successfully"));
    }
}
