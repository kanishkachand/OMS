package com.oms.exception;

import org.springframework.http.HttpStatus;

import java.util.List;

/**
 * Thrown when an order submission would create duplicate item names
 * across active (SUBMITTED) orders.
 * <p>
 * Carries the list of conflicting item names for clear error messaging.
 */
public class DuplicateItemException extends BusinessException {

    private final List<String> duplicateItems;

    public DuplicateItemException(List<String> duplicateItems) {
        super(
                String.format("The following items already exist in other submitted orders: %s",
                        String.join(", ", duplicateItems)),
                "DUPLICATE_ITEM",
                HttpStatus.CONFLICT
        );
        this.duplicateItems = duplicateItems;
    }

    public List<String> getDuplicateItems() {
        return duplicateItems;
    }
}
