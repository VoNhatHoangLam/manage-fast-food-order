package com.fastfood.model;

import java.math.BigDecimal;

public record Product(long id, long categoryId, String categoryName, String name, String description,
                      BigDecimal price, ProductStatus status, String imageUrl, String imageFile) {
    public long getId() { return id; }
    public long getCategoryId() { return categoryId; }
    public String getCategoryName() { return categoryName; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public ProductStatus getStatus() { return status; }
    public String getImageUrl() { return imageUrl; }
    public String getImageFile() { return imageFile; }
}
