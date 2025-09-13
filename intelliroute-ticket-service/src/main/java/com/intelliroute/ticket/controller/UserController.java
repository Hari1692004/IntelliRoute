package com.intelliroute.ticket.controller;

import com.intelliroute.common.controller.BaseController;
import com.intelliroute.common.dto.ApiResponse;
import com.intelliroute.common.dto.UserRequestDto;
import com.intelliroute.common.dto.UserResponseDto;
import com.intelliroute.ticket.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "User Management", description = "APIs for managing users")
public class UserController extends BaseController<UserResponseDto, UUID> {

    private final UserService userService;

    public UserController(UserService userService) {
        super(userService, "User");
        this.userService = userService;
    }

    @PostMapping
    @Operation(summary = "Create a new user", description = "Creates a new user account")
    public ResponseEntity<ApiResponse<UserResponseDto>> createUser(
            @Valid @RequestBody UserRequestDto request) {
        return super.create((UserRequestDto) request);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user by ID", description = "Retrieves a user by their unique identifier")
    public ResponseEntity<ApiResponse<UserResponseDto>> getUser(@PathVariable UUID id) {
        return super.getById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update user", description = "Updates an existing user's information")
    public ResponseEntity<ApiResponse<UserResponseDto>> updateUser(
            @PathVariable UUID id,
            @Valid @RequestBody UserRequestDto request) {
        return super.update(id, (UserRequestDto) request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete user", description = "Deactivates a user account")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable UUID id) {
        userService.deactivate(id);
        return ResponseEntity.ok(
                ApiResponse.success(null, "User deactivated successfully")
        );
    }

    @GetMapping
    @Operation(summary = "Get all users", description = "Retrieves a paginated list of all users")
    public ResponseEntity<ApiResponse<Page<UserResponseDto>>> getAllUsers(Pageable pageable) {
        return super.getAll(pageable);
    }

    @GetMapping("/search")
    @Operation(summary = "Search users", description = "Searches users by name, email, or employee ID")
    public ResponseEntity<ApiResponse<Page<UserResponseDto>>> searchUsers(
            @RequestParam String query,
            Pageable pageable) {
        Page<UserResponseDto> users = userService.search(query, pageable);
        return ResponseEntity.ok(ApiResponse.success(users, "Users retrieved successfully"));
    }

    @GetMapping("/department/{departmentId}")
    @Operation(summary = "Get users by department", 
              description = "Retrieves users belonging to a specific department")
    public ResponseEntity<ApiResponse<Page<UserResponseDto>>> getUsersByDepartment(
            @PathVariable UUID departmentId,
            Pageable pageable) {
        Page<UserResponseDto> users = userService.findByDepartment(departmentId, pageable);
        return ResponseEntity.ok(ApiResponse.success(users, "Users retrieved successfully"));
    }

    @GetMapping("/email/{email}")
    @Operation(summary = "Get user by email", 
              description = "Retrieves a user by their email address")
    public ResponseEntity<ApiResponse<UserResponseDto>> getUserByEmail(
            @PathVariable String email) {
        UserResponseDto user = userService.findByEmail(email);
        return ResponseEntity.ok(ApiResponse.success(user, "User retrieved successfully"));
    }

    @GetMapping("/employee-id/{employeeId}")
    @Operation(summary = "Get user by employee ID", 
              description = "Retrieves a user by their employee ID")
    public ResponseEntity<ApiResponse<UserResponseDto>> getUserByEmployeeId(
            @PathVariable String employeeId) {
        UserResponseDto user = userService.findByEmployeeId(employeeId);
        return ResponseEntity.ok(ApiResponse.success(user, "User retrieved successfully"));
    }

    @PostMapping("/{id}/activate")
    @Operation(summary = "Activate user", 
              description = "Activates a previously deactivated user account")
    public ResponseEntity<ApiResponse<UserResponseDto>> activateUser(
            @PathVariable UUID id) {
        UserResponseDto user = userService.activate(id);
        return ResponseEntity.ok(
                ApiResponse.success(user, "User activated successfully")
        );
    }

    @PostMapping("/{id}/deactivate")
    @Operation(summary = "Deactivate user", 
              description = "Deactivates a user account")
    public ResponseEntity<ApiResponse<UserResponseDto>> deactivateUser(
            @PathVariable UUID id) {
        UserResponseDto user = userService.deactivate(id);
        return ResponseEntity.ok(
                ApiResponse.success(user, "User deactivated successfully")
        );
    }
}
