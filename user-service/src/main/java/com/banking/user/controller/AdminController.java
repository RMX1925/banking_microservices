package com.banking.user.controller;

import com.banking.user.dto.UserRegistrationDto;
import com.banking.user.dto.UserResponseDto;
import com.banking.user.entity.User;
import com.banking.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users/admin")
@RequiredArgsConstructor
@Tag(name = "Admin User Management", description = "Administrative operations for user management")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserService userService;

    @GetMapping("/users")
    @Operation(summary = "Get all users with pagination", description = "Retrieve all users with pagination and sorting (Admin only)")
    @ApiResponse(responseCode = "200", description = "Users retrieved successfully")
    @ApiResponse(responseCode = "403", description = "Access denied - Admin role required")
    public ResponseEntity<Page<UserResponseDto>> getAllUsersPaginated(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort field") @RequestParam(defaultValue = "id") String sortBy,
            @Parameter(description = "Sort direction") @RequestParam(defaultValue = "asc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<UserResponseDto> users = userService.getAllUsersPaginated(pageable);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/users/search")
    @Operation(summary = "Search users by criteria", description = "Search users using various criteria")
    public ResponseEntity<List<UserResponseDto>> searchUsers(
            @Parameter(description = "Username pattern") @RequestParam(required = false) String username,
            @Parameter(description = "Email pattern") @RequestParam(required = false) String email,
            @Parameter(description = "User status") @RequestParam(required = false) User.UserStatus status,
            @Parameter(description = "User role") @RequestParam(required = false) User.UserRole role) {

        List<UserResponseDto> users = userService.searchUsers(username, email, status, role);
        return ResponseEntity.ok(users);
    }

    @PutMapping("/users/{userId}/status")
    @Operation(summary = "Update user status", description = "Update user account status (suspend, activate, etc.)")
    public ResponseEntity<UserResponseDto> updateUserStatus(
            @Parameter(description = "User ID") @PathVariable Long userId,
            @Parameter(description = "New status") @RequestParam User.UserStatus status) {

        UserResponseDto updatedUser = userService.updateUserStatus(userId, status);
        return ResponseEntity.ok(updatedUser);
    }

    @PutMapping("/users/{userId}/role")
    @Operation(summary = "Update user role", description = "Update user role (promote to admin, demote to customer)")
    public ResponseEntity<UserResponseDto> updateUserRole(
            @Parameter(description = "User ID") @PathVariable Long userId,
            @Parameter(description = "New role") @RequestParam User.UserRole role) {

        UserResponseDto updatedUser = userService.updateUserRole(userId, role);
        return ResponseEntity.ok(updatedUser);
    }

    @PostMapping("/users")
    @Operation(summary = "Create user (Admin)", description = "Create a new user account as admin")
    public ResponseEntity<UserResponseDto> createUserAsAdmin(@Valid @RequestBody UserRegistrationDto registrationDto) {
        UserResponseDto createdUser = userService.createUserAsAdmin(registrationDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
    }

    @DeleteMapping("/users/{userId}")
    @Operation(summary = "Deactivate user", description = "Soft delete user account (set status to INACTIVE)")
    public ResponseEntity<Void> deactivateUser(@Parameter(description = "User ID") @PathVariable Long userId) {
        userService.deactivateUser(userId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/users/{userId}/unlock")
    @Operation(summary = "Unlock user account", description = "Unlock a suspended or locked user account")
    public ResponseEntity<UserResponseDto> unlockUserAccount(
            @Parameter(description = "User ID") @PathVariable Long userId) {
        UserResponseDto unlockedUser = userService.unlockUserAccount(userId);
        return ResponseEntity.ok(unlockedUser);
    }

    @GetMapping("/dashboard/stats")
    @Operation(summary = "Get admin dashboard statistics", description = "Retrieve comprehensive system statistics for admin dashboard")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        Map<String, Object> stats = userService.getAdminDashboardStats();
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/users/recent")
    @Operation(summary = "Get recently registered users", description = "Get list of recently registered users")
    public ResponseEntity<List<UserResponseDto>> getRecentUsers(
            @Parameter(description = "Number of recent users to retrieve") @RequestParam(defaultValue = "10") int limit) {

        List<UserResponseDto> recentUsers = userService.getRecentUsers(limit);
        return ResponseEntity.ok(recentUsers);
    }

    @GetMapping("/users/by-role/{role}")
    @Operation(summary = "Get users by role", description = "Get all users with specific role")
    public ResponseEntity<List<UserResponseDto>> getUsersByRole(
            @Parameter(description = "User role") @PathVariable User.UserRole role) {

        List<UserResponseDto> users = userService.getUsersByRole(role);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/users/by-status/{status}")
    @Operation(summary = "Get users by status", description = "Get all users with specific status")
    public ResponseEntity<List<UserResponseDto>> getUsersByStatus(
            @Parameter(description = "User status") @PathVariable User.UserStatus status) {

        List<UserResponseDto> users = userService.getUsersByStatus(status);
        return ResponseEntity.ok(users);
    }

    @PostMapping("/users/{userId}/reset-password")
    @Operation(summary = "Reset user password", description = "Generate new temporary password for user")
    public ResponseEntity<Map<String, String>> resetUserPassword(
            @Parameter(description = "User ID") @PathVariable Long userId) {
        String tempPassword = userService.resetUserPassword(userId);
        return ResponseEntity.ok(Map.of("temporaryPassword", tempPassword, "message", "Password reset successfully"));
    }
}
