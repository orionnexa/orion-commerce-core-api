package com.orbitronx.xdrop.service;

import com.orbitronx.xdrop.dto.CreateProductRequest;
import com.orbitronx.xdrop.dto.ProductDto;
import com.orbitronx.xdrop.exception.ResourceNotFoundException;
import com.orbitronx.xdrop.model.Product;
import com.orbitronx.xdrop.model.User;
import com.orbitronx.xdrop.repository.ProductRepository;
import com.orbitronx.xdrop.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public Page<ProductDto> getFeed(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "likes"));
        return productRepository.findByStatus("ACTIVE", pageable)
                .map(this::toDto);
    }

    @Transactional(readOnly = true)
    public Page<ProductDto> search(String query, String category, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "rating"));
        Page<Product> results;

        boolean hasQuery = query != null && !query.isBlank();
        boolean hasCategory = category != null && !category.isBlank();

        if (hasQuery && hasCategory) {
            results = productRepository.searchByQueryAndCategory(query, category, pageable);
        } else if (hasQuery) {
            results = productRepository.searchByQuery(query, pageable);
        } else if (hasCategory) {
            results = productRepository.findByCategoryAndStatus(category, "ACTIVE", pageable);
        } else {
            results = productRepository.findByStatus("ACTIVE", pageable);
        }

        return results.map(this::toDto);
    }

    @Transactional(readOnly = true)
    public ProductDto getById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
        return toDto(product);
    }

    @Transactional
    public ProductDto likeProduct(Long productId, Long userId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));
        product.setLikes(product.getLikes() + 1);
        product.setUpdatedAt(LocalDateTime.now());
        return toDto(productRepository.save(product));
    }

    @Transactional(readOnly = true)
    public List<String> getCategories() {
        return productRepository.findDistinctCategories();
    }

    // --- Seller operations ---

    @Transactional(readOnly = true)
    public List<ProductDto> getSellerProducts(Long sellerId) {
        return productRepository.findBySellerId(sellerId)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public ProductDto createProduct(CreateProductRequest request, Long sellerId) {
        User seller = userRepository.findById(sellerId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", sellerId));

        String status = (request.getStatus() != null && !request.getStatus().isBlank())
                ? request.getStatus().toUpperCase()
                : "DRAFT";

        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .originalPrice(request.getOriginalPrice())
                .category(request.getCategory())
                .videoUrl(request.getVideoUrl())
                .thumbnailUrl(request.getThumbnailUrl())
                .sellerId(sellerId)
                .sellerName(seller.getFullName())
                .sellerVerified(seller.isVerified())
                .rating(0.0)
                .reviewCount(0)
                .likes(0)
                .comments(0)
                .status(status)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        return toDto(productRepository.save(product));
    }

    @Transactional
    public ProductDto updateProduct(Long productId, CreateProductRequest request, Long sellerId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        if (!product.getSellerId().equals(sellerId)) {
            throw new IllegalArgumentException("You do not own this product");
        }

        if (request.getName() != null && !request.getName().isBlank()) {
            product.setName(request.getName());
        }
        if (request.getDescription() != null) {
            product.setDescription(request.getDescription());
        }
        if (request.getPrice() != null) {
            product.setPrice(request.getPrice());
        }
        if (request.getOriginalPrice() != null) {
            product.setOriginalPrice(request.getOriginalPrice());
        }
        if (request.getCategory() != null && !request.getCategory().isBlank()) {
            product.setCategory(request.getCategory());
        }
        if (request.getVideoUrl() != null) {
            product.setVideoUrl(request.getVideoUrl());
        }
        if (request.getThumbnailUrl() != null) {
            product.setThumbnailUrl(request.getThumbnailUrl());
        }
        if (request.getStatus() != null && !request.getStatus().isBlank()) {
            product.setStatus(request.getStatus().toUpperCase());
        }
        product.setUpdatedAt(LocalDateTime.now());

        return toDto(productRepository.save(product));
    }

    @Transactional
    public void deleteProduct(Long productId, Long sellerId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        if (!product.getSellerId().equals(sellerId)) {
            throw new IllegalArgumentException("You do not own this product");
        }

        productRepository.delete(product);
        log.debug("Deleted product {} by seller {}", productId, sellerId);
    }

    // --- Internal helpers ---

    public ProductDto toDto(Product product) {
        return ProductDto.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .originalPrice(product.getOriginalPrice())
                .category(product.getCategory())
                .videoUrl(product.getVideoUrl())
                .thumbnailUrl(product.getThumbnailUrl())
                .sellerId(product.getSellerId())
                .sellerName(product.getSellerName())
                .sellerVerified(product.isSellerVerified())
                .rating(product.getRating())
                .reviewCount(product.getReviewCount())
                .likes(product.getLikes())
                .comments(product.getComments())
                .status(product.getStatus())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }

    @Transactional(readOnly = true)
    public List<Product> getAllActiveProducts(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "likes"));
        return productRepository.findByStatus("ACTIVE", pageable).getContent();
    }

    @Transactional(readOnly = true)
    public long countActiveProducts() {
        return productRepository.findByStatus("ACTIVE",
                PageRequest.of(0, Integer.MAX_VALUE)).getTotalElements();
    }
}
