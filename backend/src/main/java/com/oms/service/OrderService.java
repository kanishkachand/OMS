package com.oms.service;

import com.oms.domain.entity.Order;
import com.oms.domain.entity.OrderItem;
import com.oms.domain.entity.User;
import com.oms.domain.enums.OrderStatus;
import com.oms.dto.request.*;
import com.oms.dto.response.*;
import com.oms.exception.ResourceNotFoundException;
import com.oms.mapper.OrderMapper;
import com.oms.repository.OrderRepository;
import com.oms.repository.UserRepository;
import com.oms.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Core service implementing all order business logic.
 * <p>
 * This service is the single source of truth for order operations.
 * All business rules, state transitions, and authorization checks
 * are enforced here — controllers are kept thin.
 *
 * <h3>Key Business Rules Enforced:</h3>
 * <ul>
 *   <li>Only creators can create/edit/submit their own orders</li>
 *   <li>Only DRAFT orders can be edited</li>
 *   <li>Submitted orders are immutable</li>
 *   <li>No duplicate item names across SUBMITTED orders (Rule 9)</li>
 *   <li>Orders cannot be submitted if expired</li>
 *   <li>State transitions follow the defined state machine</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final OrderMapper orderMapper;
    private final OrderValidationService validationService;
    private final AuditService auditService;

    // ─── Create ──────────────────────────────────────────────────────

    /**
     * Creates a new order in DRAFT status.
     */
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request, UserPrincipal currentUser) {
        // Validate no duplicate items within the order
        List<String> itemNames = request.getItems().stream()
                .map(CreateOrderRequest.OrderItemRequest::getItemName)
                .toList();
        validationService.validateNoDuplicateItemsWithinOrder(itemNames);

        // Create entity
        Order order = orderMapper.toEntity(request, currentUser.getId());

        // Record initial status
        order.addStatusHistoryEntry(null, OrderStatus.DRAFT, currentUser.getId(), "Order created");

        Order savedOrder = orderRepository.save(order);
        log.info("Order '{}' created by user '{}'", savedOrder.getId(), currentUser.getUsername());

        auditService.logAction("CREATE_ORDER", "ORDER", savedOrder.getId(),
                "Created draft order: " + savedOrder.getTitle());

        return buildDetailResponse(savedOrder);
    }

    // ─── Update ──────────────────────────────────────────────────────

    /**
     * Updates a draft order. Only the creator can edit their own draft orders.
     */
    @Transactional
    public OrderResponse updateOrder(UUID orderId, UpdateOrderRequest request, UserPrincipal currentUser) {
        Order order = findOrderOrThrow(orderId);

        // Validate ownership and editability
        validationService.validateOwnership(order, currentUser.getId());
        validationService.validateEditable(order);

        // Validate no duplicate items within the updated order
        List<String> itemNames = request.getItems().stream()
                .map(CreateOrderRequest.OrderItemRequest::getItemName)
                .toList();
        validationService.validateNoDuplicateItemsWithinOrder(itemNames);

        // Update fields
        order.setTitle(request.getTitle().trim());
        order.setDescription(request.getDescription() != null ? request.getDescription().trim() : null);
        order.setExpiryDate(request.getExpiryDate());

        // Replace items
        List<OrderItem> newItems = request.getItems().stream()
                .map(itemReq -> OrderItem.builder()
                        .order(order)
                        .itemName(itemReq.getItemName().trim())
                        .quantity(itemReq.getQuantity())
                        .build())
                .toList();
        order.replaceItems(new ArrayList<>(newItems));

        Order savedOrder = orderRepository.save(order);
        log.info("Order '{}' updated by user '{}'", orderId, currentUser.getUsername());

        auditService.logAction("UPDATE_ORDER", "ORDER", orderId,
                "Updated draft order: " + savedOrder.getTitle());

        return buildDetailResponse(savedOrder);
    }

    // ─── Submit ──────────────────────────────────────────────────────

    /**
     * Submits a draft order for purchaser review.
     * <p>
     * Validates: ownership, state transition, expiry, and cross-order item uniqueness.
     */
    @Transactional
    public OrderResponse submitOrder(UUID orderId, UserPrincipal currentUser) {
        Order order = findOrderOrThrow(orderId);

        // Full validation chain
        validationService.validateOwnership(order, currentUser.getId());
        validationService.validateStateTransition(order, OrderStatus.SUBMITTED);
        validationService.validateNotExpired(order);
        validationService.validateNoDuplicateItemsAcrossOrders(order);

        // Transition state
        OrderStatus fromStatus = order.getStatus();
        order.setStatus(OrderStatus.SUBMITTED);
        order.setSubmittedAt(LocalDateTime.now());
        order.addStatusHistoryEntry(fromStatus, OrderStatus.SUBMITTED,
                currentUser.getId(), "Order submitted for review");

        Order savedOrder = orderRepository.save(order);
        log.info("Order '{}' submitted by user '{}'", orderId, currentUser.getUsername());

        auditService.logAction("SUBMIT_ORDER", "ORDER", orderId,
                "Order submitted for purchaser review");

        return buildDetailResponse(savedOrder);
    }

    // ─── Complete ────────────────────────────────────────────────────

    /**
     * Completes a submitted order with a transaction reference (purchaser action).
     */
    @Transactional
    public OrderResponse completeOrder(UUID orderId, CompleteOrderRequest request,
                                        UserPrincipal currentUser) {
        Order order = findOrderOrThrow(orderId);

        validationService.validateStateTransition(order, OrderStatus.COMPLETED);

        OrderStatus fromStatus = order.getStatus();
        order.setStatus(OrderStatus.COMPLETED);
        order.setTransactionReference(request.getTransactionReference().trim());
        order.setCompletedAt(LocalDateTime.now());
        order.addStatusHistoryEntry(fromStatus, OrderStatus.COMPLETED,
                currentUser.getId(),
                "Order completed with reference: " + request.getTransactionReference());

        Order savedOrder = orderRepository.save(order);
        log.info("Order '{}' completed by purchaser '{}'", orderId, currentUser.getUsername());

        auditService.logAction("COMPLETE_ORDER", "ORDER", orderId,
                "Order completed with txn ref: " + request.getTransactionReference());

        return buildDetailResponse(savedOrder);
    }

    // ─── Reject ──────────────────────────────────────────────────────

    /**
     * Rejects a submitted order with a reason (purchaser action, terminal state).
     */
    @Transactional
    public OrderResponse rejectOrder(UUID orderId, RejectOrderRequest request,
                                      UserPrincipal currentUser) {
        Order order = findOrderOrThrow(orderId);

        validationService.validateStateTransition(order, OrderStatus.REJECTED);

        OrderStatus fromStatus = order.getStatus();
        order.setStatus(OrderStatus.REJECTED);
        order.setRejectionReason(request.getReason().trim());
        order.addStatusHistoryEntry(fromStatus, OrderStatus.REJECTED,
                currentUser.getId(), request.getReason().trim());

        Order savedOrder = orderRepository.save(order);
        log.info("Order '{}' rejected by purchaser '{}'", orderId, currentUser.getUsername());

        auditService.logAction("REJECT_ORDER", "ORDER", orderId,
                "Order rejected: " + request.getReason());

        return buildDetailResponse(savedOrder);
    }

    // ─── Return for Changes ──────────────────────────────────────────

    /**
     * Returns a submitted order to the creator for revisions (purchaser action).
     */
    @Transactional
    public OrderResponse returnOrder(UUID orderId, ReturnOrderRequest request,
                                      UserPrincipal currentUser) {
        Order order = findOrderOrThrow(orderId);

        validationService.validateStateTransition(order, OrderStatus.RETURNED_FOR_CHANGES);

        OrderStatus fromStatus = order.getStatus();
        order.setStatus(OrderStatus.RETURNED_FOR_CHANGES);
        order.setRejectionReason(request.getReason().trim());
        order.addStatusHistoryEntry(fromStatus, OrderStatus.RETURNED_FOR_CHANGES,
                currentUser.getId(), request.getReason().trim());

        Order savedOrder = orderRepository.save(order);
        log.info("Order '{}' returned for changes by purchaser '{}'", orderId, currentUser.getUsername());

        auditService.logAction("RETURN_ORDER", "ORDER", orderId,
                "Order returned for changes: " + request.getReason());

        return buildDetailResponse(savedOrder);
    }

    // ─── Reopen (move from RETURNED_FOR_CHANGES back to DRAFT) ──────

    /**
     * Reopens a returned order as a draft (creator action).
     */
    @Transactional
    public OrderResponse reopenOrder(UUID orderId, UserPrincipal currentUser) {
        Order order = findOrderOrThrow(orderId);

        validationService.validateOwnership(order, currentUser.getId());
        validationService.validateStateTransition(order, OrderStatus.DRAFT);

        OrderStatus fromStatus = order.getStatus();
        order.setStatus(OrderStatus.DRAFT);
        order.setRejectionReason(null); // Clear the return reason
        order.setSubmittedAt(null);
        order.addStatusHistoryEntry(fromStatus, OrderStatus.DRAFT,
                currentUser.getId(), "Order reopened for editing");

        Order savedOrder = orderRepository.save(order);
        log.info("Order '{}' reopened by creator '{}'", orderId, currentUser.getUsername());

        auditService.logAction("REOPEN_ORDER", "ORDER", orderId, "Order reopened as draft");

        return buildDetailResponse(savedOrder);
    }

    // ─── Delete ──────────────────────────────────────────────────────

    /**
     * Deletes a draft order. Only the creator can delete their own drafts.
     */
    @Transactional
    public void deleteOrder(UUID orderId, UserPrincipal currentUser) {
        Order order = findOrderOrThrow(orderId);

        validationService.validateOwnership(order, currentUser.getId());
        validationService.validateEditable(order);

        orderRepository.delete(order);
        log.info("Order '{}' deleted by creator '{}'", orderId, currentUser.getUsername());

        auditService.logAction("DELETE_ORDER", "ORDER", orderId, "Draft order deleted");
    }

    // ─── Read Operations ─────────────────────────────────────────────

    /**
     * Gets a single order by ID with full details.
     * <p>
     * Access control:
     * - Creators can view their own orders
     * - Purchasers can view SUBMITTED, COMPLETED, REJECTED, RETURNED orders
     * - Admins can view all orders
     */
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(UUID orderId, UserPrincipal currentUser) {
        Order order = findOrderOrThrow(orderId);

        // Access control based on role
        switch (currentUser.getRole()) {
            case CREATOR -> {
                if (!order.isOwnedBy(currentUser.getId())) {
                    throw new com.oms.exception.UnauthorizedAccessException(
                            "You can only view your own orders");
                }
            }
            case PURCHASER -> {
                // Purchasers should only see non-draft orders
                if (order.getStatus() == OrderStatus.DRAFT) {
                    throw new com.oms.exception.UnauthorizedAccessException(
                            "Purchasers cannot view draft orders");
                }
            }
            case ADMIN -> {
                // Admins can see everything
            }
        }

        return buildDetailResponse(order);
    }

    /**
     * Lists orders with role-based filtering, search, and pagination.
     */
    @Transactional(readOnly = true)
    public PagedResponse<OrderSummaryResponse> listOrders(
            OrderStatus status, String search, UserPrincipal currentUser, Pageable pageable) {

        Page<Order> ordersPage;

        switch (currentUser.getRole()) {
            case CREATOR -> ordersPage = orderRepository.findByCreatorWithFilters(
                    currentUser.getId(), status, search, pageable);

            case PURCHASER -> {
                List<OrderStatus> viewableStatuses = status != null
                        ? List.of(status)
                        : List.of(OrderStatus.SUBMITTED, OrderStatus.COMPLETED,
                                  OrderStatus.REJECTED, OrderStatus.RETURNED_FOR_CHANGES,
                                  OrderStatus.EXPIRED);
                ordersPage = orderRepository.findByStatusInWithSearch(
                        viewableStatuses, search, pageable);
            }

            case ADMIN -> ordersPage = orderRepository.findAllWithFilters(
                    status, search, pageable);

            default -> throw new IllegalStateException("Unknown role: " + currentUser.getRole());
        }

        Page<OrderSummaryResponse> responsePage = ordersPage.map(orderMapper::toSummaryResponse);
        return PagedResponse.of(responsePage);
    }

    /**
     * Gets the status history for an order.
     */
    @Transactional(readOnly = true)
    public List<OrderStatusHistoryResponse> getOrderHistory(UUID orderId, UserPrincipal currentUser) {
        // First verify access
        getOrderById(orderId, currentUser);

        Order order = findOrderOrThrow(orderId);
        Map<UUID, String> usernames = resolveUsernames(order);

        return order.getStatusHistory().stream()
                .map(h -> OrderStatusHistoryResponse.builder()
                        .id(h.getId())
                        .fromStatus(h.getFromStatus())
                        .toStatus(h.getToStatus())
                        .changedBy(h.getChangedBy())
                        .changedByUsername(usernames.getOrDefault(h.getChangedBy(), "System"))
                        .reason(h.getReason())
                        .createdAt(h.getCreatedAt())
                        .build())
                .toList();
    }

    // ─── Dashboard Statistics ────────────────────────────────────────

    /**
     * Returns dashboard statistics based on the user's role.
     */
    @Transactional(readOnly = true)
    public DashboardStatsResponse getDashboardStats(UserPrincipal currentUser) {
        DashboardStatsResponse.DashboardStatsResponseBuilder builder = DashboardStatsResponse.builder();

        switch (currentUser.getRole()) {
            case CREATOR -> {
                UUID userId = currentUser.getId();
                builder
                        .totalOrders(orderRepository.countByCreatorId(userId))
                        .draftOrders(orderRepository.countByCreatorIdAndStatus(userId, OrderStatus.DRAFT))
                        .submittedOrders(orderRepository.countByCreatorIdAndStatus(userId, OrderStatus.SUBMITTED))
                        .completedOrders(orderRepository.countByCreatorIdAndStatus(userId, OrderStatus.COMPLETED))
                        .rejectedOrders(orderRepository.countByCreatorIdAndStatus(userId, OrderStatus.REJECTED))
                        .returnedOrders(orderRepository.countByCreatorIdAndStatus(userId, OrderStatus.RETURNED_FOR_CHANGES))
                        .expiredOrders(orderRepository.countByCreatorIdAndStatus(userId, OrderStatus.EXPIRED));
            }
            case PURCHASER, ADMIN -> builder
                    .totalOrders(orderRepository.count())
                    .draftOrders(orderRepository.countByStatus(OrderStatus.DRAFT))
                    .submittedOrders(orderRepository.countByStatus(OrderStatus.SUBMITTED))
                    .completedOrders(orderRepository.countByStatus(OrderStatus.COMPLETED))
                    .rejectedOrders(orderRepository.countByStatus(OrderStatus.REJECTED))
                    .returnedOrders(orderRepository.countByStatus(OrderStatus.RETURNED_FOR_CHANGES))
                    .expiredOrders(orderRepository.countByStatus(OrderStatus.EXPIRED));
        }

        return builder.build();
    }

    // ─── Private Helpers ─────────────────────────────────────────────

    private Order findOrderOrThrow(UUID orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));
    }

    private OrderResponse buildDetailResponse(Order order) {
        Map<UUID, String> usernames = resolveUsernames(order);
        return orderMapper.toDetailResponse(order, usernames);
    }

    /**
     * Resolves user UUIDs to usernames for the order's status history.
     */
    private Map<UUID, String> resolveUsernames(Order order) {
        Set<UUID> userIds = new HashSet<>();
        userIds.add(order.getCreatorId());
        order.getStatusHistory().forEach(h -> userIds.add(h.getChangedBy()));

        return userRepository.findAllById(userIds).stream()
                .collect(Collectors.toMap(User::getId, User::getUsername));
    }
}
