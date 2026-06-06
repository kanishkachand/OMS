package com.oms.service;

import com.oms.dto.request.LoginRequest;
import com.oms.dto.request.ChangePasswordRequest;
import com.oms.dto.response.AuthResponse;
import com.oms.dto.response.UserResponse;
import com.oms.mapper.UserMapper;
import com.oms.security.UserPrincipal;
import com.oms.security.jwt.JwtTokenProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

/**
 * Service handling authentication operations.
 * <p>
 * Delegates credential validation to Spring Security's AuthenticationManager
 * and uses JwtTokenProvider for token generation.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserMapper userMapper;
    private final AuditService auditService;
    private final com.oms.repository.UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Authenticates a user and returns JWT tokens.
     *
     * @param request login credentials
     * @return authentication response with tokens and user profile
     */
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();

        String accessToken = jwtTokenProvider.generateAccessToken(userPrincipal);
        String refreshToken = jwtTokenProvider.generateRefreshToken(userPrincipal);

        // Build user response
        var user = userRepository.findById(userPrincipal.getId()).orElseThrow();
        UserResponse userResponse = userMapper.toResponse(user);

        auditService.logAction("LOGIN", "USER", userPrincipal.getId(),
                "User logged in successfully");

        log.info("User '{}' logged in successfully", request.getUsername());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtTokenProvider.getAccessTokenExpiryMs() / 1000)
                .user(userResponse)
                .build();
    }

    /**
     * Refreshes the access token using a valid refresh token.
     */
    public AuthResponse refreshToken(String refreshToken) {
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new com.oms.exception.BusinessException(
                    "Invalid or expired refresh token",
                    "INVALID_REFRESH_TOKEN",
                    org.springframework.http.HttpStatus.UNAUTHORIZED
            ) {};
        }

        java.util.UUID userId = jwtTokenProvider.getUserIdFromToken(refreshToken);
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new com.oms.exception.ResourceNotFoundException("User", "id", userId));

        UserPrincipal userPrincipal = UserPrincipal.fromUser(user);
        String newAccessToken = jwtTokenProvider.generateAccessToken(userPrincipal);
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(userPrincipal);
        UserResponse userResponse = userMapper.toResponse(user);

        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtTokenProvider.getAccessTokenExpiryMs() / 1000)
                .user(userResponse)
                .build();
    }

    /**
     * Returns the profile of the currently authenticated user.
     */
    public UserResponse getCurrentUser(UserPrincipal currentUser) {
        var user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new com.oms.exception.ResourceNotFoundException(
                        "User", "id", currentUser.getId()));
        return userMapper.toResponse(user);
    }

    /**
     * Changes password for the currently authenticated user.
     */
    @Transactional
    public void changePassword(ChangePasswordRequest request, UserPrincipal currentUser) {
        var user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new com.oms.exception.ResourceNotFoundException(
                        "User", "id", currentUser.getId()));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new com.oms.exception.BusinessException(
                    "Current password does not match",
                    "INVALID_CURRENT_PASSWORD",
                    org.springframework.http.HttpStatus.BAD_REQUEST
            ) {};
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        auditService.logAction("CHANGE_PASSWORD", "USER", currentUser.getId(),
                "Password changed by user: " + user.getUsername());
        log.info("Password changed by user: {}", user.getUsername());
    }
}
