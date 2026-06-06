package com.oms.domain.entity;

import com.oms.domain.enums.OrderStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Aggregate root for the Order domain.
 * <p>
 * An Order represents a purchase request for office supplies, containing
 * multiple line items. It follows a strict lifecycle managed by the
 * {@link OrderStatus} state machine.
 * <p>
 * Key invariants:
 * <ul>
 *   <li>Only the creator can edit their own draft orders</li>
 *   <li>Submitted orders are immutable</li>
 *   <li>Items are cascade-managed (owned by the order)</li>
 * </ul>
 */
@Entity
@Table(name = "orders", indexes = {
        @Index(name = "idx_orders_creator_id", columnList = "creator_id"),
        @Index(name = "idx_orders_status", columnList = "status"),
        @Index(name = "idx_orders_expiry_date", columnList = "expiry_date")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order extends BaseEntity {

    @Column(name = "title", nullable = false, length = 100)
    private String title;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "creator_id", nullable = false)
    private UUID creatorId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creator_id", insertable = false, updatable = false)
    private User creator;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    @Builder.Default
    private OrderStatus status = OrderStatus.DRAFT;

    @Column(name = "expiry_date", nullable = false)
    private LocalDate expiryDate;

    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    @Column(name = "transaction_reference", length = 50)
    private String transactionReference;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<OrderItem> items = new ArrayList<>();

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("createdAt ASC")
    @Builder.Default
    private List<OrderStatusHistory> statusHistory = new ArrayList<>();

    // ─── Domain Methods ──────────────────────────────────────────────

    /**
     * Checks if the given user is the owner (creator) of this order.
     */
    public boolean isOwnedBy(UUID userId) {
        return this.creatorId.equals(userId);
    }

    /**
     * Checks if this order can be edited (only DRAFT orders are editable).
     */
    public boolean isEditable() {
        return this.status.isEditable();
    }

    /**
     * Checks if the order has expired based on its expiry date.
     */
    public boolean isExpired() {
        return this.expiryDate != null && this.expiryDate.isBefore(LocalDate.now());
    }

    /**
     * Replaces all order items with the given list.
     * Maintains the bidirectional relationship.
     */
    public void replaceItems(List<OrderItem> newItems) {
        this.items.clear();
        if (newItems != null) {
            newItems.forEach(item -> {
                item.setOrder(this);
                this.items.add(item);
            });
        }
    }

    /**
     * Records a status transition in the order's history.
     */
    public void addStatusHistoryEntry(OrderStatus fromStatus, OrderStatus toStatus,
                                       UUID changedBy, String reason) {
        OrderStatusHistory entry = OrderStatusHistory.builder()
                .order(this)
                .fromStatus(fromStatus)
                .toStatus(toStatus)
                .changedBy(changedBy)
                .reason(reason)
                .build();
        this.statusHistory.add(entry);
    }
}
