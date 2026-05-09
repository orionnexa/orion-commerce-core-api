package com.orbitronx.xdrop.service;

import com.orbitronx.xdrop.dto.CreateOrderRequest;
import com.orbitronx.xdrop.dto.OrderDto;
import com.orbitronx.xdrop.exception.ResourceNotFoundException;
import com.orbitronx.xdrop.model.Order;
import com.orbitronx.xdrop.model.OrderItem;
import com.orbitronx.xdrop.model.Product;
import com.orbitronx.xdrop.repository.OrderRepository;
import com.orbitronx.xdrop.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public List<OrderDto> getUserOrders(Long userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public OrderDto createOrder(CreateOrderRequest request, Long userId) {
        List<OrderItem> items = new ArrayList<>();
        double totalAmount = 0.0;

        for (CreateOrderRequest.OrderItemRequest itemRequest : request.getItems()) {
            Product product = productRepository.findById(itemRequest.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Product", "id", itemRequest.getProductId()));

            if ("SOLD_OUT".equals(product.getStatus())) {
                throw new IllegalStateException("Product '" + product.getName() + "' is sold out");
            }

            double lineTotal = product.getPrice() * itemRequest.getQuantity();
            totalAmount += lineTotal;

            items.add(OrderItem.builder()
                    .productId(product.getId())
                    .productName(product.getName())
                    .quantity(itemRequest.getQuantity())
                    .price(product.getPrice())
                    .build());
        }

        Order order = Order.builder()
                .userId(userId)
                .status("PENDING")
                .totalAmount(Math.round(totalAmount * 100.0) / 100.0)
                .shippingAddress(request.getShippingAddress())
                .paymentMethod(request.getPaymentMethod())
                .items(items)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Order saved = orderRepository.save(order);
        log.debug("Created order {} for user {}", saved.getId(), userId);
        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public OrderDto getOrderById(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        if (!order.getUserId().equals(userId)) {
            throw new IllegalArgumentException("Order does not belong to this user");
        }

        return toDto(order);
    }

    @Transactional
    public OrderDto cancelOrder(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        if (!order.getUserId().equals(userId)) {
            throw new IllegalArgumentException("Order does not belong to this user");
        }

        if ("SHIPPED".equals(order.getStatus()) || "DELIVERED".equals(order.getStatus())) {
            throw new IllegalStateException(
                    "Cannot cancel an order that has already been " + order.getStatus().toLowerCase());
        }

        if ("CANCELLED".equals(order.getStatus())) {
            throw new IllegalStateException("Order is already cancelled");
        }

        order.setStatus("CANCELLED");
        order.setUpdatedAt(LocalDateTime.now());
        return toDto(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public OrderDto getTrackingInfo(Long orderId, Long userId) {
        // Returns the order with status as tracking info.
        // In production this would integrate with a shipping provider API.
        return getOrderById(orderId, userId);
    }

    // --- Seller operations ---

    @Transactional(readOnly = true)
    public List<OrderDto> getSellerOrders(Long sellerId) {
        return orderRepository.findOrdersBySellerId(sellerId)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    // --- Mapping ---

    private OrderDto toDto(Order order) {
        List<OrderDto.OrderItemDto> itemDtos = order.getItems().stream()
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
