package com.oms.dto.response;

import com.oms.domain.enums.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Lightweight order response DTO for list/table views.
 * <p>
 * Omits items and status history for performance. Includes item count instead.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderSummaryResponse {

    private UUID id;
    private String title;
    private OrderStatus status;
    private LocalDate expiryDate;
    private int itemCount;
    private LocalDateTime createdAt;
    private LocalDateTime submittedAt;

    // Creator info
    private String creatorName;
    private String creatorUsername;
}
