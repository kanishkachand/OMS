package com.oms.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when a user attempts an action they are not authorized to perform.
 * <p>
 * Distinct from authentication failures (401) — this is a 403 Forbidden
 * for cases like editing another creator's draft.
 */
public class UnauthorizedAccessException extends BusinessException {

    public UnauthorizedAccessException(String message) {
        super(message, "UNAUTHORIZED_ACCESS", HttpStatus.FORBIDDEN);
    }

    public UnauthorizedAccessException() {
        super("You are not authorized to perform this action", "UNAUTHORIZED_ACCESS", HttpStatus.FORBIDDEN);
    }
}
