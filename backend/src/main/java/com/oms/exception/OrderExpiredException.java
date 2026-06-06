package com.oms.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when an operation is attempted on an expired order.
 * <p>
 * For example, submitting an order whose expiry date has passed.
 */
public class OrderExpiredException extends BusinessException {

    public OrderExpiredException(String orderId) {
        super(
                String.format("Order '%s' has expired and cannot be submitted", orderId),
                "ORDER_EXPIRED",
                HttpStatus.BAD_REQUEST
        );
    }
}
