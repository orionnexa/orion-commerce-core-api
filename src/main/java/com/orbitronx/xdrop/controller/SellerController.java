package com.orbitronx.xdrop.controller;

import com.orbitronx.xdrop.dto.ApiResponse;
import com.orbitronx.xdrop.dto.CreateProductRequest;
import com.orbitronx.xdrop.dto.OrderDto;
import com.orbitronx.xdrop.dto.ProductDto;
import com.orbitronx.xdrop.model.User;
import com.orbitronx.xdrop.repository.UserRepository;
import com.orbitronx.xdrop.service.OrderService;
import com.orbitronx.xdrop.service.ProductService;
import com.orbitronx.xdrop.service.SellerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/seller")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasRole('SELLER') or hasRole('ADMIN')")
public class SellerController {

    private final ProductService productService;
    private final OrderService orderService;
    private final SellerService sellerService;
    private final UserRepository userRepository;

    private User resolveUser(UserDetails userDetails) {
        return userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found"));
    }

    /**
     * GET /api/seller/products
     * Get all products belonging to the authenticated seller.
     */
    @GetMapping("/products")
    public ResponseEntity<ApiResponse<List<ProductDto>>> getSellerProducts(
            @AuthenticationPrincipal UserDetails userDetails) {
        User seller = resolveUser(userDetails);
        List<ProductDto> products = productService.getSellerProducts(seller.getId());
        return ResponseEntity.ok(ApiResponse.success("Seller products retrieved", products));
    }

    /**
     * POST /api/seller/products
     * Create a new product listing.
     */
    @PostMapping("/products")
    public ResponseEntity<ApiResponse<ProductDto>> createProduct(
            @Valid @RequestBody CreateProductRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        User seller = resolveUser(userDetails);
        ProductDto product = productService.createProduct(request, seller.getId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Product created successfully", product));
    }

    /**
     * PUT /api/seller/products/{id}
     * Update an existing product listing.
     */
    @PutMapping("/products/{id}")
    public ResponseEntity<ApiResponse<ProductDto>> updateProduct(
            @PathVariable Long id,
            @RequestBody CreateProductRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        User seller = resolveUser(userDetails);
        ProductDto product = productService.updateProduct(id, request, seller.getId());
        return ResponseEntity.ok(ApiResponse.success("Product updated successfully", product));
    }

    /**
     * DELETE /api/seller/products/{id}
     * Delete a product listing.
     */
    @DeleteMapping("/products/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        User seller = resolveUser(userDetails);
        productService.deleteProduct(id, seller.getId());
        return ResponseEntity.ok(ApiResponse.success("Product deleted successfully"));
    }

    /**
     * GET /api/seller/orders
     * Get all incoming orders for the seller's products.
     */
    @GetMapping("/orders")
    public ResponseEntity<ApiResponse<List<OrderDto>>> getSellerOrders(
            @AuthenticationPrincipal UserDetails userDetails) {
        User seller = resolveUser(userDetails);
        List<OrderDto> orders = orderService.getSellerOrders(seller.getId());
        return ResponseEntity.ok(ApiResponse.success("Seller orders retrieved", orders));
    }

    /**
     * GET /api/seller/stats
     * Get revenue, order count, and product count for the seller.
     */
    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSellerStats(
            @AuthenticationPrincipal UserDetails userDetails) {
        User seller = resolveUser(userDetails);
        Map<String, Object> stats = sellerService.getSellerStats(seller.getId());
        return ResponseEntity.ok(ApiResponse.success("Seller stats retrieved", stats));
    }
}
