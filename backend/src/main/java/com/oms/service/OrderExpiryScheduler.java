package com.oms.service;

import com.oms.domain.entity.Order;
import com.oms.domain.enums.OrderStatus;
import com.oms.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Scheduled job that detects and expires SUBMITTED orders past their expiry date.
 * <p>
 * Runs daily at midnight. Expired orders are transitioned to the EXPIRED terminal
 * state, freeing their item names for new submissions.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderExpiryScheduler {

    private final OrderRepository orderRepository;
    private final AuditService auditService;

    /**
     * Runs daily at midnight to find and expire submitted orders.
     */
    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void expireSubmittedOrders() {
        log.info("Running order expiry check...");

        List<Order> expiredOrders = orderRepository.findByStatusAndExpiryDateBefore(
                OrderStatus.SUBMITTED, LocalDate.now());

        if (expiredOrders.isEmpty()) {
            log.info("No expired orders found.");
            return;
        }

        for (Order order : expiredOrders) {
            OrderStatus fromStatus = order.getStatus();
            order.setStatus(OrderStatus.EXPIRED);
            order.addStatusHistoryEntry(fromStatus, OrderStatus.EXPIRED,
                    order.getCreatorId(), "Order expired automatically (past expiry date)");

            orderRepository.save(order);

            auditService.logAction(null, "SYSTEM", "EXPIRE_ORDER",
                    "ORDER", order.getId(), "Order expired automatically");

            log.info("Order '{}' (title: '{}') expired automatically", order.getId(), order.getTitle());
        }

        log.info("Expired {} order(s).", expiredOrders.size());
    }
}
