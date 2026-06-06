package com.oms.repository;

import com.oms.domain.entity.Order;
import com.oms.domain.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Data access for {@link Order} entities.
 * <p>
 * Includes custom queries for:
 * <ul>
 *   <li>Role-based filtered listing</li>
 *   <li>Status-based filtering with search</li>
 *   <li>Expired order detection for the scheduler</li>
 *   <li>Dashboard statistics</li>
 * </ul>
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {

    // ─── Creator Queries ─────────────────────────────────────────────

    Page<Order> findByCreatorId(UUID creatorId, Pageable pageable);

    Page<Order> findByCreatorIdAndStatus(UUID creatorId, OrderStatus status, Pageable pageable);

    @Query("""
            SELECT o FROM Order o
            WHERE o.creatorId = :creatorId
            AND (:status IS NULL OR o.status = :status)
            AND (:search IS NULL OR LOWER(o.title) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<Order> findByCreatorWithFilters(
            @Param("creatorId") UUID creatorId,
            @Param("status") OrderStatus status,
            @Param("search") String search,
            Pageable pageable);

    // ─── Purchaser Queries ───────────────────────────────────────────

    @Query("""
            SELECT o FROM Order o
            WHERE o.status IN :statuses
            AND (:search IS NULL OR LOWER(o.title) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<Order> findByStatusInWithSearch(
            @Param("statuses") List<OrderStatus> statuses,
            @Param("search") String search,
            Pageable pageable);

    // ─── Admin Queries ───────────────────────────────────────────────

    @Query("""
            SELECT o FROM Order o
            WHERE (:status IS NULL OR o.status = :status)
            AND (:search IS NULL OR LOWER(o.title) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<Order> findAllWithFilters(
            @Param("status") OrderStatus status,
            @Param("search") String search,
            Pageable pageable);

    // ─── Expiry Queries ──────────────────────────────────────────────

    List<Order> findByStatusAndExpiryDateBefore(OrderStatus status, LocalDate date);

    // ─── Statistics ──────────────────────────────────────────────────

    long countByStatus(OrderStatus status);

    long countByCreatorId(UUID creatorId);

    long countByCreatorIdAndStatus(UUID creatorId, OrderStatus status);
}
