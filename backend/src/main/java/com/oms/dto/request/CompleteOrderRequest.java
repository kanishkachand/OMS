package com.oms.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for completing an order with a transaction reference.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompleteOrderRequest {

    @NotBlank(message = "Transaction reference is required")
    @Size(min = 5, max = 50, message = "Transaction reference must be between 5 and 50 characters")
    @Pattern(regexp = "^[a-zA-Z0-9\\-]+$",
            message = "Transaction reference must contain only alphanumeric characters and hyphens")
    private String transactionReference;
}
