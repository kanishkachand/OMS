package com.oms.mapper;

import com.oms.domain.entity.Order;
import com.oms.domain.entity.OrderItem;
import com.oms.domain.entity.OrderStatusHistory;
import com.oms.domain.entity.User;
import com.oms.domain.enums.OrderStatus;
import com.oms.dto.request.CreateOrderRequest;
import com.oms.dto.response.OrderResponse;
import com.oms.dto.response.OrderStatusHistoryResponse;
import com.oms.dto.response.OrderSummaryResponse;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Maps between Order domain entities and DTOs.
 * <p>
 * Uses explicit manual mapping (no MapStruct) for full control and transparency.
 * Each method is a pure function with no side effects.
 */
@Component
public class OrderMapper {

    /**
     * Converts a CreateOrderRequest to an Order entity in DRAFT status.
     */
    public Order toEntity(CreateOrderRequest request, UUID creatorId) {
        Order order = Order.builder()
                .title(request.getTitle().trim())
                .description(request.getDescription() != null ? request.getDescription().trim() : null)
                .creatorId(creatorId)
                .status(OrderStatus.DRAFT)
                .expiryDate(request.getExpiryDate())
                .build();

        List<OrderItem> items = request.getItems().stream()
                .map(itemReq -> OrderItem.builder()
                        .order(order)
                        .itemName(itemReq.getItemName().trim())
                        .quantity(itemReq.getQuantity())
                        .build())
                .toList();

        order.setItems(new java.util.ArrayList<>(items));
        return order;
    }

    /**
     * Converts an Order entity to a full OrderResponse DTO.
     * Requires a map of user IDs to usernames for resolving status history actors.
     */
    public OrderResponse toDetailResponse(Order order, Map<UUID, String> usernames) {
        User creator = order.getCreator();

        return OrderResponse.builder()
                .id(order.getId())
                .title(order.getTitle())
                .description(order.getDescription())
                .status(order.getStatus())
                .expiryDate(order.getExpiryDate())
                .rejectionReason(order.getRejectionReason())
                .transactionReference(order.getTransactionReference())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .submittedAt(order.getSubmittedAt())
                .completedAt(order.getCompletedAt())
                .creatorId(order.getCreatorId())
                .creatorName(creator != null ? creator.getFullName() : null)
                .creatorUsername(creator != null ? creator.getUsername() : null)
                .items(order.getItems().stream()
                        .map(this::toItemResponse)
                        .toList())
                .statusHistory(order.getStatusHistory().stream()
                        .map(h -> toHistoryResponse(h, usernames))
                        .toList())
                .build();
    }

    /**
     * Converts an Order entity to a lightweight summary for list views.
     */
    public OrderSummaryResponse toSummaryResponse(Order order) {
        User creator = order.getCreator();

        return OrderSummaryResponse.builder()
                .id(order.getId())
                .title(order.getTitle())
                .status(order.getStatus())
                .expiryDate(order.getExpiryDate())
                .itemCount(order.getItems() != null ? order.getItems().size() : 0)
                .createdAt(order.getCreatedAt())
                .submittedAt(order.getSubmittedAt())
                .creatorName(creator != null ? creator.getFullName() : null)
                .creatorUsername(creator != null ? creator.getUsername() : null)
                .build();
    }

    private OrderResponse.OrderItemResponse toItemResponse(OrderItem item) {
        return OrderResponse.OrderItemResponse.builder()
                .id(item.getId())
                .itemName(item.getItemName())
                .quantity(item.getQuantity())
                .build();
    }

    private OrderStatusHistoryResponse toHistoryResponse(OrderStatusHistory history,
                                                          Map<UUID, String> usernames) {
        return OrderStatusHistoryResponse.builder()
                .id(history.getId())
                .fromStatus(history.getFromStatus())
                .toStatus(history.getToStatus())
                .changedBy(history.getChangedBy())
                .changedByUsername(usernames.getOrDefault(history.getChangedBy(), "System"))
                .reason(history.getReason())
                .createdAt(history.getCreatedAt())
                .build();
    }
}
