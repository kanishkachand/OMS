package com.oms.mapper;

import com.oms.domain.entity.User;
import com.oms.dto.response.UserResponse;
import org.springframework.stereotype.Component;

/**
 * Maps between User domain entities and DTOs.
 */
@Component
public class UserMapper {

    /**
     * Converts a User entity to a UserResponse DTO.
     * Intentionally excludes the password hash.
     */
    public UserResponse toResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole())
                .active(user.isActive())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
