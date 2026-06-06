package com.oms.domain.enums;

/**
 * Defines the roles available in the system.
 * <p>
 * Each role maps to a specific set of permissions:
 * <ul>
 *   <li>{@code ADMIN} — Full system access, user management, audit logs</li>
 *   <li>{@code CREATOR} — Create, edit, and submit orders</li>
 *   <li>{@code PURCHASER} — Review, complete, and reject submitted orders</li>
 * </ul>
 */
public enum UserRole {

    ADMIN,
    CREATOR,
    PURCHASER;

    /**
     * Returns the Spring Security authority string for this role.
     * Prefixed with "ROLE_" as per Spring Security convention.
     */
    public String getAuthority() {
        return "ROLE_" + this.name();
    }
}
