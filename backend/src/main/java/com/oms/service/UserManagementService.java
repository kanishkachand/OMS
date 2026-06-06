package com.oms.service;

import com.oms.domain.entity.User;
import com.oms.domain.enums.UserRole;
import com.oms.dto.request.CreateUserRequest;
import com.oms.dto.request.ResetPasswordRequest;
import com.oms.dto.response.PagedResponse;
import com.oms.dto.response.UserResponse;
import com.oms.exception.DuplicateResourceException;
import com.oms.exception.ResourceNotFoundException;
import com.oms.mapper.UserMapper;
import com.oms.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Service for admin user management operations.
 * <p>
 * All methods in this service are restricted to ADMIN role
 * (enforced at the controller/security level).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserManagementService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    /**
     * Creates a new user account.
     *
     * @throws DuplicateResourceException if username or email already exists
     */
    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        // Check for duplicates
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("User", "username", request.getUsername());
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("User", "email", request.getEmail());
        }

        User user = User.builder()
                .username(request.getUsername().trim())
                .email(request.getEmail().trim().toLowerCase())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName().trim())
                .role(request.getRole())
                .active(true)
                .build();

        User savedUser = userRepository.save(user);
        log.info("User '{}' created with role '{}'", savedUser.getUsername(), savedUser.getRole());

        auditService.logAction("CREATE_USER", "USER", savedUser.getId(),
                "Created user: " + savedUser.getUsername() + " with role: " + savedUser.getRole());

        return userMapper.toResponse(savedUser);
    }

    /**
     * Lists all users with optional search and pagination.
     */
    @Transactional(readOnly = true)
    public PagedResponse<UserResponse> listUsers(String search, Pageable pageable) {
        Page<User> usersPage;

        if (search != null && !search.isBlank()) {
            usersPage = userRepository.findByFullNameContainingIgnoreCaseOrUsernameContainingIgnoreCase(
                    search, search, pageable);
        } else {
            usersPage = userRepository.findAll(pageable);
        }

        Page<UserResponse> responsePage = usersPage.map(userMapper::toResponse);
        return PagedResponse.of(responsePage);
    }

    /**
     * Gets a single user by ID.
     */
    @Transactional(readOnly = true)
    public UserResponse getUserById(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        return userMapper.toResponse(user);
    }

    /**
     * Toggles a user's active status (activate/deactivate).
     */
    @Transactional
    public UserResponse toggleUserActive(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        user.setActive(!user.isActive());
        User savedUser = userRepository.save(user);

        String action = savedUser.isActive() ? "ACTIVATE_USER" : "DEACTIVATE_USER";
        log.info("User '{}' {} by admin", savedUser.getUsername(),
                savedUser.isActive() ? "activated" : "deactivated");

        auditService.logAction(action, "USER", userId,
                "User " + (savedUser.isActive() ? "activated" : "deactivated"));

        return userMapper.toResponse(savedUser);
    }

    /**
     * Resets a user's password (admin operation).
     */
    @Transactional
    public void resetPassword(UUID userId, ResetPasswordRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        log.info("Password reset for user '{}'", user.getUsername());
        auditService.logAction("RESET_PASSWORD", "USER", userId,
                "Password reset for user: " + user.getUsername());
    }
}
