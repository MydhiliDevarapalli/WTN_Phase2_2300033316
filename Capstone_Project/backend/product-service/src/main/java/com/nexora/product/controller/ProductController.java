package com.nexora.product.controller;

import com.nexora.product.dto.CategoryResponse;
import com.nexora.product.dto.ProductResponse;
import com.nexora.product.service.ProductService;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping
public class ProductController {
    private final ProductService service;

    public ProductController(ProductService service) { this.service = service; }

    @GetMapping("/products")
    public Page<ProductResponse> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) @Positive Long categoryId,
            @RequestParam(required = false) @DecimalMin("0.00") BigDecimal minPrice,
            @RequestParam(required = false) @DecimalMin("0.00") BigDecimal maxPrice,
            @PageableDefault(size = 24, sort = "createdAt") Pageable pageable) {
        return service.findProducts(search, categoryId, minPrice, maxPrice, pageable);
    }

    @GetMapping("/products/{id}")
    public ProductResponse byId(@PathVariable @Positive Long id) { return service.findById(id); }

    @GetMapping("/categories")
    public List<CategoryResponse> categories() { return service.findCategories(); }
}
