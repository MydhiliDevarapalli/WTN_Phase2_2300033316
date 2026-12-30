package com.nexora.product.service;

import com.nexora.product.dto.CategoryResponse;
import com.nexora.product.dto.ProductResponse;
import com.nexora.product.entity.Product;
import com.nexora.product.repository.CategoryRepository;
import com.nexora.product.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.nexora.product.dto.ProductUpsertRequest;
import com.nexora.product.entity.Category;

@Service
@Transactional(readOnly = true)
public class ProductService {
    private final ProductRepository products;
    private final CategoryRepository categories;

    public ProductService(ProductRepository products, CategoryRepository categories) {
        this.products = products;
        this.categories = categories;
    }

    public Page<ProductResponse> findProducts(String search, Long categoryId,
                                               BigDecimal minPrice, BigDecimal maxPrice,
                                               Pageable pageable) {
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new IllegalArgumentException("minPrice must not exceed maxPrice");
        }
        Specification<Product> spec = (root, query, cb) -> cb.isTrue(root.get("active"));
        if (search != null && !search.isBlank()) {
            String term = "%" + search.trim().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.get("name")), term),
                    cb.like(cb.lower(root.get("brand")), term),
                    cb.like(cb.lower(root.get("description")), term)));
        }
        if (categoryId != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("category").get("id"), categoryId));
        }
        if (minPrice != null) {
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("price"), minPrice));
        }
        if (maxPrice != null) {
            spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("price"), maxPrice));
        }
        return products.findAll(spec, pageable).map(ProductResponse::from);
    }

    public ProductResponse findById(Long id) {
        Product product = products.findById(id).filter(Product::isActive)
                .orElseThrow(() -> new ProductNotFoundException(id));
        return ProductResponse.from(product);
    }

    public List<CategoryResponse> findCategories() {
        return categories.findAllByOrderByNameAsc().stream()
                .map(c -> new CategoryResponse(c.getId(), c.getName(), c.getSlug(), c.getImageUrl()))
                .toList();
    }

    public Page<ProductResponse> findAllForAdmin(Pageable pageable) {
        return products.findAll(pageable).map(ProductResponse::from);
    }

    @Transactional
    public ProductResponse create(ProductUpsertRequest request) {
        Category category = categories.findById(request.categoryId())
                .orElseThrow(() -> new IllegalArgumentException("Selected category does not exist"));
        return ProductResponse.from(products.saveAndFlush(Product.create(request, category)));
    }

    @Transactional
    public ProductResponse update(Long id, ProductUpsertRequest request) {
        Product product = products.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
        Category category = categories.findById(request.categoryId())
                .orElseThrow(() -> new IllegalArgumentException("Selected category does not exist"));
        product.apply(request, category);
        return ProductResponse.from(products.saveAndFlush(product));
    }

    @Transactional
    public void deactivate(Long id) {
        Product product = products.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
        product.deactivate();
        products.saveAndFlush(product);
    }
}
