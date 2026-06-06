package com.oms.exception;

import com.oms.domain.enums.OrderStatus;
import org.springframework.http.HttpStatus;

/**
 * Thrown when an invalid state transition is attempted on an order.
 * <p>
 * Examples: trying to submit a completed order, trying to complete a draft order.
 */
public class InvalidOrderStateException extends BusinessException {

    public InvalidOrderStateException(OrderStatus currentStatus, OrderStatus targetStatus) {
        super(
                String.format("Cannot transition order from '%s' to '%s'", currentStatus, targetStatus),
                "INVALID_ORDER_STATE",
                HttpStatus.BAD_REQUEST
        );
    }

    public InvalidOrderStateException(String message) {
        super(message, "INVALID_ORDER_STATE", HttpStatus.BAD_REQUEST);
    }
}
