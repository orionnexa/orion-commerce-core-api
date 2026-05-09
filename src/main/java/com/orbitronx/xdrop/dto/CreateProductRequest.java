package com.orbitronx.xdrop.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateProductRequest {

    @NotBlank(message = "Product name is required")
    private String name;

    private String description;

    @NotNull(message = "Price is required")
    @Min(value = 0, message = "Price must be non-negative")
    private Double price;

    private Double originalPrice;

    @NotBlank(message = "Category is required")
    private String category;

    private String videoUrl;

    private String thumbnailUrl;

    /**
     * Product status: ACTIVE, DRAFT, SOLD_OUT. Defaults to DRAFT if not provided.
     */
    private String status;
}
