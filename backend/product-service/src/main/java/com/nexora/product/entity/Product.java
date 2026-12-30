package com.nexora.product.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import com.nexora.product.dto.ProductUpsertRequest;

@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 180)
    private String name;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(length = 100)
    private String brand;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private Integer stock;

    @Column(nullable = false, length = 700)
    private String imageUrl;

    @Column(nullable = false, precision = 3, scale = 2)
    private BigDecimal rating;

    @Column(nullable = false)
    private Integer reviewCount;

    @Column(nullable = false)
    private boolean active;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected Product() { }

    public static Product create(ProductUpsertRequest request, Category category) {
        Product product = new Product();
        product.apply(request, category);
        product.rating = BigDecimal.ZERO;
        product.reviewCount = 0;
        product.createdAt = Instant.now();
        return product;
    }

    public void apply(ProductUpsertRequest request, Category category) {
        this.name = request.name().trim();
        this.description = request.description().trim();
        this.brand = request.brand() == null || request.brand().isBlank() ? null : request.brand().trim();
        this.price = request.price();
        this.stock = request.stock();
        this.imageUrl = request.imageUrl().trim();
        this.category = category;
        this.active = request.active();
    }

    public void deactivate() { this.active = false; }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getBrand() { return brand; }
    public BigDecimal getPrice() { return price; }
    public Integer getStock() { return stock; }
    public String getImageUrl() { return imageUrl; }
    public BigDecimal getRating() { return rating; }
    public Integer getReviewCount() { return reviewCount; }
    public Category getCategory() { return category; }
    public boolean isActive() { return active; }
}
