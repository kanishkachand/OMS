package com.oms.domain.entity;

import com.oms.domain.enums.UserRole;
import jakarta.persistence.*;
import lombok.*;

/**
 * Represents a system user with role-based access.
 * <p>
 * Users are created exclusively by Admins (no self-registration).
 * The {@code active} flag allows soft-disabling accounts without deletion.
 */
@Entity
@Table(name = "users", uniqueConstraints = {
        @UniqueConstraint(name = "uk_users_username", columnNames = "username"),
        @UniqueConstraint(name = "uk_users_email", columnNames = "email")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User extends BaseEntity {

    @Column(name = "username", nullable = false, length = 50)
    private String username;

    @Column(name = "email", nullable = false, length = 100)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20)
    private UserRole role;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private boolean active = true;
}
