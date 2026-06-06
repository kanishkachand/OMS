package com.oms.repository;

import com.oms.domain.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Data access for {@link OrderItem} entities.
 * <p>
 * While items are cascade-managed via the Order aggregate, this repository
 * provides the critical query for Rule 9: detecting duplicate item names
 * across active submitted orders.
 */
@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, UUID> {

    /**
     * Finds item names that already exist in SUBMITTED orders, excluding the given order.
     * Uses case-insensitive comparison via LOWER().
     *
     * @param itemNames      the normalized (lowercased) item names to check
     * @param excludeOrderId the order being submitted (should not conflict with itself)
     * @return list of conflicting item names (lowercased)
     */
    @Query("""
            SELECT DISTINCT LOWER(oi.itemName) FROM OrderItem oi
            JOIN oi.order o
            WHERE o.status = 'SUBMITTED'
            AND LOWER(oi.itemName) IN :itemNames
            AND o.id != :excludeOrderId
            """)
    List<String> findDuplicateItemNamesInSubmittedOrders(
            @Param("itemNames") List<String> itemNames,
            @Param("excludeOrderId") UUID excludeOrderId);

    List<OrderItem> findByOrderId(UUID orderId);
}
