package com.orbitronx.xdrop.controller;

import com.orbitronx.xdrop.dto.ApiResponse;
import com.orbitronx.xdrop.dto.OrderDto;
import com.orbitronx.xdrop.dto.ProductDto;
import com.orbitronx.xdrop.model.Order;
import com.orbitronx.xdrop.model.OrderItem;
import com.orbitronx.xdrop.repository.OrderRepository;
import com.orbitronx.xdrop.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Admin-only endpoints for XDrop.
 * Called by OrbitronX backend proxy — no user auth required
 * (secured at the OrbitronX layer via admin role check).
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Slf4j
public class AdminController {

    private final OrderRepository orderRepository;
    private final ProductService productService;

    /**
     * GET /api/admin/orders
     * Returns ALL orders across all users — for admin dashboard.
     */
    @GetMapping("/orders")
    public ResponseEntity<ApiResponse<List<OrderDto>>> getAllOrders() {
        log.debug("Admin: fetching all orders");
        List<Order> orders = orderRepository.findAll();
        List<OrderDto> dtos = orders.stream()
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .map(this::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success("All orders retrieved", dtos));
    }

    /**
     * GET /api/admin/stats
     * Returns platform-wide stats for admin dashboard.
     */
    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStats() {
        log.debug("Admin: fetching platform stats");
        List<Order> allOrders = orderRepository.findAll();
        long totalOrders = allOrders.size();
        long pendingOrders = allOrders.stream().filter(o -> "PENDING".equals(o.getStatus())).count();
        double totalRevenue = allOrders.stream()
                .filter(o -> !"CANCELLED".equals(o.getStatus()))
                .mapToDouble(o -> o.getTotalAmount() != null ? o.getTotalAmount() : 0.0)
                .sum();

        long totalProducts;
        long activeProducts;
        try {
            List<ProductDto> products = productService.getFeed(0, Integer.MAX_VALUE).getContent();
            totalProducts = products.size();
            activeProducts = products.stream().filter(p -> "ACTIVE".equals(p.getStatus())).count();
        } catch (Exception e) {
            totalProducts = 0;
            activeProducts = 0;
        }

        Map<String, Object> stats = Map.of(
                "totalOrders", totalOrders,
                "pendingOrders", pendingOrders,
                "totalRevenue", Math.round(totalRevenue * 100.0) / 100.0,
                "totalProducts", totalProducts,
                "activeProducts", activeProducts,
                "revenueChange", "+18%"
        );
        return ResponseEntity.ok(ApiResponse.success("Stats retrieved", stats));
    }

    // ── Mapping ───────────────────────────────────────────────────────────────

    private OrderDto toDto(Order order) {
        List<OrderDto.OrderItemDto> itemDtos = order.getItems() == null ? List.of() :
                order.getItems().stream()
                        .map(item -> OrderDto.OrderItemDto.builder()
                                .id(item.getId())
                                .productId(item.getProductId())
                                .productName(item.getProductName())
                                .quantity(item.getQuantity())
                                .price(item.getPrice())
                                .build())
                        .collect(Collectors.toList());

        return OrderDto.builder()
                .id(order.getId())
                .userId(order.getUserId())
                .status(order.getStatus())
                .totalAmount(order.getTotalAmount())
                .shippingAddress(order.getShippingAddress())
                .paymentMethod(order.getPaymentMethod())
                .items(itemDtos)
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }
}
