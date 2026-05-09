package com.orbitronx.xdrop.controller;

import com.orbitronx.xdrop.dto.ApiResponse;
import com.orbitronx.xdrop.dto.ProductDto;
import com.orbitronx.xdrop.model.User;
import com.orbitronx.xdrop.repository.UserRepository;
import com.orbitronx.xdrop.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Slf4j
public class ProductController {

    private final ProductService productService;
    private final UserRepository userRepository;

    /**
     * GET /api/products/feed?page=0&size=20
     * Paginated product feed sorted by likes (public).
     */
    @GetMapping("/feed")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getFeed(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<ProductDto> result = productService.getFeed(page, size);
        Map<String, Object> data = Map.of(
                "products", result.getContent(),
                "totalElements", result.getTotalElements(),
                "totalPages", result.getTotalPages(),
                "page", result.getNumber(),
                "size", result.getSize()
        );
        return ResponseEntity.ok(ApiResponse.success("Feed retrieved", data));
    }

    /**
     * GET /api/products/search?q=&category=&page=0&size=20
     * Search products by query and/or category (public).
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Map<String, Object>>> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<ProductDto> result = productService.search(q, category, page, size);
        Map<String, Object> data = Map.of(
                "products", result.getContent(),
                "totalElements", result.getTotalElements(),
                "totalPages", result.getTotalPages(),
                "page", result.getNumber(),
                "size", result.getSize(),
                "query", q != null ? q : "",
                "category", category != null ? category : ""
        );
        return ResponseEntity.ok(ApiResponse.success("Search results retrieved", data));
    }

    /**
     * GET /api/products/categories
     * List all distinct product categories (public).
     */
    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<List<String>>> getCategories() {
        List<String> categories = productService.getCategories();
        return ResponseEntity.ok(ApiResponse.success("Categories retrieved", categories));
    }

    /**
     * GET /api/products/{id}
     * Get a single product by ID (public).
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductDto>> getProduct(@PathVariable Long id) {
        ProductDto product = productService.getById(id);
        return ResponseEntity.ok(ApiResponse.success("Product retrieved", product));
    }

    /**
     * POST /api/products/{id}/like
     * Like a product (authentication required).
     */
    @PostMapping("/{id}/like")
    public ResponseEntity<ApiResponse<ProductDto>> likeProduct(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new IllegalStateException("User not found"));
        ProductDto updated = productService.likeProduct(id, user.getId());
        return ResponseEntity.ok(ApiResponse.success("Product liked", updated));
    }
}
