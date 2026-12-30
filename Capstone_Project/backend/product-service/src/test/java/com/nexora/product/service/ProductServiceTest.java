package com.nexora.product.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.nexora.product.dto.ProductUpsertRequest;
import com.nexora.product.entity.Category;
import com.nexora.product.entity.Product;
import com.nexora.product.repository.CategoryRepository;
import com.nexora.product.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ProductServiceTest {
    private ProductRepository products;
    private CategoryRepository categories;
    private ProductService service;

    @BeforeEach
    void setUp() {
        products = mock(ProductRepository.class);
        categories = mock(CategoryRepository.class);
        service = new ProductService(products, categories);
    }

    @Test
    void rejectsInvertedPriceRangeBeforeQueryingRepository() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> service.findProducts(null, null, new BigDecimal("20.00"),
                        new BigDecimal("10.00"), org.springframework.data.domain.PageRequest.of(0, 10)));

        assertEquals("minPrice must not exceed maxPrice", exception.getMessage());
        verifyNoInteractions(products);
    }

    @Test
    void returnsNotFoundForMissingProduct() {
        when(products.findById(400L)).thenReturn(Optional.empty());

        ProductNotFoundException exception = assertThrows(ProductNotFoundException.class,
                () -> service.findById(400L));

        assertEquals("Product 400 was not found", exception.getMessage());
    }

    @Test
    void createsValidatedAdminProductWithFreshReviewTotals() {
        Category category = mock(Category.class);
        when(category.getId()).thenReturn(5L);
        when(category.getName()).thenReturn("Everyday tech");
        when(category.getSlug()).thenReturn("everyday-tech");
        when(categories.findById(5L)).thenReturn(Optional.of(category));
        when(products.saveAndFlush(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));
        var request = new ProductUpsertRequest("Portable speaker", "Compact room sound", "NEXORA Sound",
                new BigDecimal("89.00"), 12, "https://example.test/speaker.jpg", 5L, true);

        var result = service.create(request);

        assertEquals("Portable speaker", result.name());
        assertEquals(new BigDecimal("89.00"), result.price());
        assertEquals(0, result.reviewCount());
        verify(products).saveAndFlush(any(Product.class));
    }
}
