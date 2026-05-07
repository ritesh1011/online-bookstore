package com.bookstore.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Book {
    private Long id;
    private String title;
    private String author;
    private String isbn;
    private Integer categoryId;
    private String categoryName;
    private String description;
    private BigDecimal price;
    private BigDecimal discountPct;
    private Integer stockQuantity;
    private String coverImageUrl;
    private String publisher;
    private Integer publishYear;
    private String language;
    private Integer pages;
    private BigDecimal rating;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public BigDecimal getDiscountedPrice() {
        if (discountPct == null || discountPct.compareTo(BigDecimal.ZERO) == 0) {
            return price;
        }
        BigDecimal discount = price.multiply(discountPct).divide(BigDecimal.valueOf(100));
        return price.subtract(discount).setScale(2, java.math.RoundingMode.HALF_UP);
    }
}
