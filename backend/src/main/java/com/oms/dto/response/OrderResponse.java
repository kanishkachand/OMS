package com.oms.dto.response;

import com.oms.domain.enums.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Full order response DTO including items and status history.
 * <p>
 * Used for the order detail view. For list views, use {@link OrderSummaryResponse}.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {

    private UUID id;
    private String title;
    private String description;
    private OrderStatus status;
    private LocalDate expiryDate;
    private String rejectionReason;
    private String transactionReference;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime submittedAt;
    private LocalDateTime completedAt;

    // Creator info
    private UUID creatorId;
    private String creatorName;
    private String creatorUsername;

    // Items
    private List<OrderItemResponse> items;

    // Status history
    private List<OrderStatusHistoryResponse> statusHistory;

    /**
     * Nested DTO for order items.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderItemResponse {
        private UUID id;
        private String itemName;
        private int quantity;
    }
}
