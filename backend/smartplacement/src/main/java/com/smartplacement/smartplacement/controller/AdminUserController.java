package com.smartplacement.smartplacement.controller;

import com.smartplacement.smartplacement.dto.AdminUserResponse;
import com.smartplacement.smartplacement.dto.ApiResponse;
import com.smartplacement.smartplacement.dto.UpdateAccountStatusRequest;
import com.smartplacement.smartplacement.service.AdminUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/users")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@PreAuthorize("hasAnyRole('ADMIN', 'TPO_ADMIN')")
public class AdminUserController {

    private final AdminUserService adminUserService;

    // GET /api/v1/admin/users
    @GetMapping
    public ResponseEntity<ApiResponse<List<AdminUserResponse>>> getAllUsers() {
        List<AdminUserResponse> users = adminUserService.getAllUsers();
        return ResponseEntity.ok(ApiResponse.success("Users fetched successfully", users));
    }

    // GET /api/v1/admin/users/{userId}
    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<AdminUserResponse>> getUserById(@PathVariable Long userId) {
        AdminUserResponse user = adminUserService.getUserById(userId);
        return ResponseEntity.ok(ApiResponse.success("User fetched successfully", user));
    }

    // PATCH /api/v1/admin/users/{userId}/status (FR-10: ACTIVE, SUSPENDED, DEACTIVATED)
    @PatchMapping("/{userId}/status")
    public ResponseEntity<ApiResponse<AdminUserResponse>> updateAccountStatus(
            @PathVariable Long userId,
            @Valid @RequestBody UpdateAccountStatusRequest request
    ) {
        AdminUserResponse updated = adminUserService.updateAccountStatus(userId, request.getStatus());
        return ResponseEntity.ok(ApiResponse.success(
                "Account status updated to " + updated.getAccountStatus(), updated
        ));
    }

    // PATCH /api/v1/admin/users/{userId}/role?role=TPO_ADMIN (FR-151)
    @PatchMapping("/{userId}/role")
    public ResponseEntity<ApiResponse<AdminUserResponse>> updateUserRole(
            @PathVariable Long userId,
            @RequestParam String role
    ) {
        AdminUserResponse updated = adminUserService.updateUserRole(userId, role);
        return ResponseEntity.ok(ApiResponse.success(
                "User role updated to " + updated.getRole(), updated
        ));
    }
}
