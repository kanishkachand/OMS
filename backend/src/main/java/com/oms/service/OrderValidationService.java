package com.oms.service;

import com.oms.domain.entity.Order;
import com.oms.domain.enums.OrderStatus;
import com.oms.exception.DuplicateItemException;
import com.oms.exception.InvalidOrderStateException;
import com.oms.exception.OrderExpiredException;
import com.oms.exception.UnauthorizedAccessException;
import com.oms.repository.OrderItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/**
 * Dedicated validation service for order operations.
 * <p>
 * Separating validation from the main OrderService follows the
 * Single Responsibility Principle and keeps the OrderService focused
 * on orchestration rather than validation logic.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderValidationService {

    private final OrderItemRepository orderItemRepository;

    /**
     * Validates that a state transition is allowed by the state machine.
     *
     * @throws InvalidOrderStateException if the transition is not valid
     */
    public void validateStateTransition(Order order, OrderStatus targetStatus) {
        if (!order.getStatus().canTransitionTo(targetStatus)) {
            throw new InvalidOrderStateException(order.getStatus(), targetStatus);
        }
    }

    /**
     * Validates that the current user owns the order.
     *
     * @throws UnauthorizedAccessException if the user is not the owner
     */
    public void validateOwnership(Order order, UUID userId) {
        if (!order.isOwnedBy(userId)) {
            throw new UnauthorizedAccessException("You can only modify your own orders");
        }
    }

    /**
     * Validates that the order is in an editable state (DRAFT).
     *
     * @throws InvalidOrderStateException if the order is not editable
     */
    public void validateEditable(Order order) {
        if (!order.isEditable()) {
            throw new InvalidOrderStateException(
                    String.format("Order in '%s' status cannot be edited. Only DRAFT orders are editable.",
                            order.getStatus()));
        }
    }

    /**
     * Validates that the order has not expired before submission.
     *
     * @throws OrderExpiredException if the expiry date has passed
     */
    public void validateNotExpired(Order order) {
        if (order.isExpired()) {
            throw new OrderExpiredException(order.getId().toString());
        }
    }

    /**
     * Validates that no item names in this order conflict with items
     * in other currently SUBMITTED orders (Rule 9).
     * <p>
     * Uses case-insensitive comparison.
     *
     * @throws DuplicateItemException if conflicts are found
     */
    public void validateNoDuplicateItemsAcrossOrders(Order order) {
        List<String> normalizedItemNames = order.getItems().stream()
                .map(item -> item.getItemName().trim().toLowerCase())
                .toList();

        if (normalizedItemNames.isEmpty()) {
            return;
        }

        List<String> duplicates = orderItemRepository
                .findDuplicateItemNamesInSubmittedOrders(normalizedItemNames, order.getId());

        if (!duplicates.isEmpty()) {
            log.warn("Duplicate items found for order {}: {}", order.getId(), duplicates);
            throw new DuplicateItemException(duplicates);
        }
    }

    /**
     * Validates that there are no duplicate item names within the same order.
     *
     * @throws InvalidOrderStateException if duplicates exist within the order
     */
    public void validateNoDuplicateItemsWithinOrder(List<String> itemNames) {
        List<String> normalized = itemNames.stream()
                .map(name -> name.trim().toLowerCase())
                .toList();

        long uniqueCount = normalized.stream().distinct().count();
        if (uniqueCount < normalized.size()) {
            throw new InvalidOrderStateException(
                    "Order contains duplicate item names. Each item must have a unique name.");
        }
    }
}
