package com.smartplacement.smartplacement.service;

import com.smartplacement.smartplacement.dto.AdminUserResponse;
import com.smartplacement.smartplacement.entity.User;
import com.smartplacement.smartplacement.exception.BadRequestException;
import com.smartplacement.smartplacement.exception.ResourceNotFoundException;
import com.smartplacement.smartplacement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AdminUserService {

    private static final Set<String> VALID_STATUSES = Set.of("ACTIVE", "SUSPENDED", "DEACTIVATED");
    private static final Set<String> VALID_ROLES = Set.of("STUDENT", "RECRUITER", "TPO_ADMIN", "ADMIN");

    private final UserRepository userRepository;
    private final RefreshTokenService refreshTokenService;

    public List<AdminUserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public AdminUserResponse getUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        return toResponse(user);
    }

    @Transactional
    public AdminUserResponse updateAccountStatus(Long userId, String status) {
        String normalizedStatus = status != null ? status.trim().toUpperCase() : "";
        if (!VALID_STATUSES.contains(normalizedStatus)) {
            throw new BadRequestException(
                    "Invalid account status: " + status + ". Allowed values: ACTIVE, SUSPENDED, DEACTIVATED"
            );
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        user.setAccountStatus(normalizedStatus);
        User savedUser = userRepository.save(user);

        // Immediately revoke active refresh tokens when suspending or deactivating
        if ("SUSPENDED".equals(normalizedStatus) || "DEACTIVATED".equals(normalizedStatus)) {
            refreshTokenService.deleteByUserId(savedUser.getId());
        }

        return toResponse(savedUser);
    }

    @Transactional
    public AdminUserResponse updateUserRole(Long userId, String role) {
        String normalizedRole = role != null ? role.trim().toUpperCase() : "";
        if (!VALID_ROLES.contains(normalizedRole)) {
            throw new BadRequestException(
                    "Invalid role: " + role + ". Allowed values: STUDENT, RECRUITER, TPO_ADMIN, ADMIN"
            );
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        user.setRole(normalizedRole);
        User savedUser = userRepository.save(user);

        // Revoke old refresh tokens so user re-authenticates with updated role claims
        refreshTokenService.deleteByUserId(savedUser.getId());

        return toResponse(savedUser);
    }

    private AdminUserResponse toResponse(User user) {
        return AdminUserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .phone(user.getPhone())
                .role(user.getRole())
                .emailVerified(Boolean.TRUE.equals(user.getEmailVerified()))
                .accountStatus(user.getAccountStatus() != null ? user.getAccountStatus() : "ACTIVE")
                .createdAt(user.getCreatedAt())
                .build();
    }
}
