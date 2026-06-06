package com.oms.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for returning an order to the creator for changes.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReturnOrderRequest {

    @NotBlank(message = "Reason for returning is required")
    @Size(min = 10, max = 500, message = "Reason must be between 10 and 500 characters")
    private String reason;
}
