package com.oms.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

/**
 * Represents a single line item within an order.
 * <p>
 * OrderItem is a child entity owned by {@link Order} (cascade managed).
 * It should never be accessed or modified independently of its parent order.
 */
@Entity
@Table(name = "order_items", indexes = {
        @Index(name = "idx_order_items_order_id", columnList = "order_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItem extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Column(name = "item_name", nullable = false, length = 100)
    private String itemName;

    @Column(name = "quantity", nullable = false)
    private int quantity;

    /**
     * Returns the item name in lowercase for case-insensitive comparisons.
     */
    public String getNormalizedItemName() {
        return itemName != null ? itemName.trim().toLowerCase() : "";
    }
}
