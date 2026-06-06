package com.oms.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Response DTO for dashboard statistics.
 * <p>
 * Provides role-specific counts for the dashboard overview cards.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsResponse {

    private long totalOrders;
    private long draftOrders;
    private long submittedOrders;
    private long completedOrders;
    private long rejectedOrders;
    private long returnedOrders;
    private long expiredOrders;

    /**
     * Additional statistics as key-value pairs for extensibility.
     */
    private Map<String, Object> additionalStats;
}
