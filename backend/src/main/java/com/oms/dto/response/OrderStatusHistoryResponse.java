package com.oms.dto.response;

import com.oms.domain.enums.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for a single status change in an order's history.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderStatusHistoryResponse {

    private UUID id;
    private OrderStatus fromStatus;
    private OrderStatus toStatus;
    private UUID changedBy;
    private String changedByUsername;
    private String reason;
    private LocalDateTime createdAt;
}
