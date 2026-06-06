package com.oms.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Standardized error response DTO returned by the API for all error cases.
 * <p>
 * Provides a consistent contract for frontend error handling.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {

    private boolean success;
    private String message;
    private String errorCode;
    private List<FieldError> errors;
    private LocalDateTime timestamp;

    /**
     * Represents a single field-level validation error.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FieldError {
        private String field;
        private String message;
        private Object rejectedValue;
    }

    /**
     * Factory method for simple error responses.
     */
    public static ErrorResponse of(String message, String errorCode) {
        return ErrorResponse.builder()
                .success(false)
                .message(message)
                .errorCode(errorCode)
                .timestamp(LocalDateTime.now())
                .build();
    }

    /**
     * Factory method for validation error responses with field details.
     */
    public static ErrorResponse ofValidation(String message, List<FieldError> fieldErrors) {
        return ErrorResponse.builder()
                .success(false)
                .message(message)
                .errorCode("VALIDATION_ERROR")
                .errors(fieldErrors)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
