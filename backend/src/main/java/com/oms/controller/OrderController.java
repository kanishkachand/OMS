package com.oms.controller;

import com.oms.domain.enums.OrderStatus;
import com.oms.dto.request.* ;
import com.oms.dto.response.* ;
import com.oms.security.UserPrincipal;
import com.oms.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @PreAuthorize("hasRole('CREATOR')")
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(
            @Valid @RequestBody CreateOrderRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        OrderResponse response = orderService.createOrder(request, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Order created", response));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('CREATOR')")
    public ResponseEntity<ApiResponse<OrderResponse>> updateOrder(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateOrderRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        OrderResponse response = orderService.updateOrder(id, request, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Order updated", response));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('CREATOR')")
    public ResponseEntity<ApiResponse<Void>> deleteOrder(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        orderService.deleteOrder(id, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Order deleted"));
    }

    @PostMapping("/{id}/submit")
    @PreAuthorize("hasRole('CREATOR')")
    public ResponseEntity<ApiResponse<OrderResponse>> submitOrder(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        OrderResponse response = orderService.submitOrder(id, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Order submitted", response));
    }

    @PostMapping("/{id}/reopen")
    @PreAuthorize("hasRole('CREATOR')")
    public ResponseEntity<ApiResponse<OrderResponse>> reopenOrder(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        OrderResponse response = orderService.reopenOrder(id, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Order reopened", response));
    }

    @PostMapping("/{id}/complete")
    @PreAuthorize("hasRole('PURCHASER')")
    public ResponseEntity<ApiResponse<OrderResponse>> completeOrder(
            @PathVariable UUID id,
            @Valid @RequestBody CompleteOrderRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        OrderResponse response = orderService.completeOrder(id, request, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Order completed", response));
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasRole('PURCHASER')")
    public ResponseEntity<ApiResponse<OrderResponse>> rejectOrder(
            @PathVariable UUID id,
            @Valid @RequestBody RejectOrderRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        OrderResponse response = orderService.rejectOrder(id, request, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Order rejected", response));
    }

    @PostMapping("/{id}/return")
    @PreAuthorize("hasRole('PURCHASER')")
    public ResponseEntity<ApiResponse<OrderResponse>> returnOrder(
            @PathVariable UUID id,
            @Valid @RequestBody ReturnOrderRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        OrderResponse response = orderService.returnOrder(id, request, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Order returned for changes", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<OrderSummaryResponse>>> listOrders(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20) Pageable pageable,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        PagedResponse<OrderSummaryResponse> response = orderService.listOrders(status, search, currentUser, pageable);
        return ResponseEntity.ok(ApiResponse.success("Orders fetched", response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        OrderResponse response = orderService.getOrderById(id, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Order details fetched", response));
    }

    @GetMapping("/{id}/history")
    public ResponseEntity<ApiResponse<List<OrderStatusHistoryResponse>>> getOrderHistory(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        List<OrderStatusHistoryResponse> response = orderService.getOrderHistory(id, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Order history fetched", response));
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<DashboardStatsResponse>> getDashboardStats(
            @AuthenticationPrincipal UserPrincipal currentUser) {
        DashboardStatsResponse response = orderService.getDashboardStats(currentUser);
        return ResponseEntity.ok(ApiResponse.success("Dashboard stats fetched", response));
    }
}
