package com.orbitronx.xdrop.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProductDto {

    private Long id;
    private String name;
    private String description;
    private Double price;
    private Double originalPrice;
    private String category;
    private String videoUrl;
    private String thumbnailUrl;
    private Long sellerId;
    private String sellerName;
    private boolean sellerVerified;
    private Double rating;
    private int reviewCount;
    private long likes;
    private int comments;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
