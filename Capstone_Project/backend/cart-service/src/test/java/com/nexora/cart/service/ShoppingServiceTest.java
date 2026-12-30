package com.nexora.cart.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.nexora.cart.dto.ProductSnapshot;
import com.nexora.cart.repository.CartLineRepository;
import com.nexora.cart.repository.WishlistRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ShoppingServiceTest {
    private CartLineRepository cart;
    private WishlistRepository wishlist;
    private ProductClient products;
    private ShoppingService service;

    @BeforeEach
    void setUp() {
        cart = mock(CartLineRepository.class);
        wishlist = mock(WishlistRepository.class);
        products = mock(ProductClient.class);
        service = new ShoppingService(cart, wishlist, products);
    }

    @Test
    void addingMoreThanAvailableStockDoesNotWriteCartData() {
        ProductSnapshot product = new ProductSnapshot(9L, "Arc light", "A light", "NEXORA",
                new BigDecimal("148.00"), 2, "https://example.test/item.jpg", new BigDecimal("4.80"), 2, null);
        when(products.getProduct(9L)).thenReturn(product);

        assertThrows(InsufficientStockException.class, () -> service.add("user-1", 9L, 3));

        verify(products).getProduct(9L);
        verifyNoInteractions(cart, wishlist);
    }
}
