package com.orbitronx.xdrop.controller;

import com.orbitronx.xdrop.dto.ApiResponse;
import com.orbitronx.xdrop.dto.CreateOrderRequest;
import com.orbitronx.xdrop.dto.OrderDto;
import com.orbitronx.xdrop.model.User;
import com.orbitronx.xdrop.repository.UserRepository;
import com.orbitronx.xdrop.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Slf4j
public class OrderController {

    private final OrderService orderService;
    private final UserRepository userRepository;

    private User resolveUser(UserDetails userDetails) {
        return userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found"));
    }

    /**
     * GET /api/orders
     * Get all orders for the authenticated user.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<OrderDto>>> getUserOrders(
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = resolveUser(userDetails);
        List<OrderDto> orders = orderService.getUserOrders(user.getId());
        return ResponseEntity.ok(ApiResponse.success("Orders retrieved", orders));
    }

    /**
     * POST /api/orders
     * Create a new order for the authenticated user.
     */
    @PostMapping
    public ResponseEntity<ApiResponse<OrderDto>> createOrder(
            @Valid @RequestBody CreateOrderRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = resolveUser(userDetails);
        OrderDto order = orderService.createOrder(request, user.getId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Order created successfully", order));
    }

    /**
     * GET /api/orders/{id}
     * Get a specific order by ID (must belong to the authenticated user).
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OrderDto>> getOrder(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = resolveUser(userDetails);
        OrderDto order = orderService.getOrderById(id, user.getId());
        return ResponseEntity.ok(ApiResponse.success("Order retrieved", order));
    }

    /**
     * PUT /api/orders/{id}/cancel
     * Cancel an order (must be in PENDING or CONFIRMED status).
     */
    @PutMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<OrderDto>> cancelOrder(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = resolveUser(userDetails);
        OrderDto order = orderService.cancelOrder(id, user.getId());
        return ResponseEntity.ok(ApiResponse.success("Order cancelled", order));
    }

    /**
     * GET /api/orders/{id}/track
     * Get tracking information for an order.
     */
    @GetMapping("/{id}/track")
    public ResponseEntity<ApiResponse<Map<String, Object>>> trackOrder(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = resolveUser(userDetails);
        OrderDto order = orderService.getTrackingInfo(id, user.getId());

        Map<String, Object> tracking = Map.of(
                "orderId", order.getId(),
                "status", order.getStatus(),
                "shippingAddress", order.getShippingAddress() != null ? order.getShippingAddress() : "",
                "estimatedDelivery", resolveEstimatedDelivery(order.getStatus()),
                "trackingNumber", resolveTrackingNumber(order.getId(), order.getStatus()),
                "updatedAt", order.getUpdatedAt().toString()
        );

        return ResponseEntity.ok(ApiResponse.success("Tracking info retrieved", tracking));
    }

    private String resolveEstimatedDelivery(String status) {
        return switch (status) {
            case "PENDING" -> "Processing your order";
            case "CONFIRMED" -> "3-5 business days";
            case "SHIPPED" -> "1-2 business days";
            case "DELIVERED" -> "Delivered";
            case "CANCELLED" -> "Order cancelled";
            default -> "Unknown";
        };
    }

    private String resolveTrackingNumber(Long orderId, String status) {
        if ("SHIPPED".equals(status) || "DELIVERED".equals(status)) {
            return "XDROP" + String.format("%08d", orderId);
        }
        return "Not yet assigned";
    }
}
