package com.nexora.cart.service;

import com.nexora.cart.dto.CartItemResponse;
import com.nexora.cart.dto.CartResponse;
import com.nexora.cart.dto.ProductSnapshot;
import com.nexora.cart.entity.CartLine;
import com.nexora.cart.entity.WishlistEntry;
import com.nexora.cart.repository.CartLineRepository;
import com.nexora.cart.repository.WishlistRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ShoppingService {
    private final CartLineRepository cart;
    private final WishlistRepository wishlist;
    private final ProductClient products;

    public ShoppingService(CartLineRepository cart, WishlistRepository wishlist, ProductClient products) {
        this.cart = cart;
        this.wishlist = wishlist;
        this.products = products;
    }

    @Transactional(readOnly = true)
    public CartResponse getCart(String userId) {
        List<CartItemResponse> items = cart.findAllByUserIdOrderByCreatedAtAsc(userId).stream()
                .map(line -> item(products.getProduct(line.getProductId()), line.getQuantity())).toList();
        BigDecimal subtotal = items.stream().map(CartItemResponse::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CartResponse(items, subtotal);
    }

    @Transactional
    public CartResponse add(String userId, Long productId, int quantity) {
        ProductSnapshot product = products.getProduct(productId);
        checkStock(product, quantity);
        CartLine line = cart.lockByOwnerAndProduct(userId, productId).orElse(null);
        long next = (long) quantity + (line == null ? 0L : line.getQuantity());
        checkStock(product, next);
        try {
            if (line == null) cart.saveAndFlush(new CartLine(userId, productId, quantity));
            else { line.setQuantity(Math.toIntExact(next)); cart.saveAndFlush(line); }
        } catch (DataIntegrityViolationException exception) {
            throw new CartConflictException();
        }
        return getCart(userId);
    }

    @Transactional
    public CartResponse setQuantity(String userId, Long productId, int quantity) {
        ProductSnapshot product = products.getProduct(productId);
        checkStock(product, quantity);
        CartLine line = cart.lockByOwnerAndProduct(userId, productId)
                .orElseThrow(() -> new CartItemNotFoundException(productId));
        line.setQuantity(quantity);
        cart.saveAndFlush(line);
        return getCart(userId);
    }

    @Transactional
    public CartResponse remove(String userId, Long productId) {
        cart.deleteByUserIdAndProductId(userId, productId);
        return getCart(userId);
    }

    @Transactional
    public CartResponse clear(String userId) {
        cart.deleteAllByUserId(userId);
        return new CartResponse(List.of(), BigDecimal.ZERO);
    }

    @Transactional(readOnly = true)
    public List<ProductSnapshot> getWishlist(String userId) {
        return wishlist.findAllByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(item -> products.getProduct(item.getProductId())).toList();
    }

    @Transactional
    public List<ProductSnapshot> addToWishlist(String userId, Long productId) {
        products.getProduct(productId);
        wishlist.insertIfMissing(userId, productId);
        return getWishlist(userId);
    }

    @Transactional
    public List<ProductSnapshot> removeFromWishlist(String userId, Long productId) {
        wishlist.deleteByUserIdAndProductId(userId, productId);
        return getWishlist(userId);
    }

    private CartItemResponse item(ProductSnapshot product, int quantity) {
        return new CartItemResponse(product, quantity, product.price().multiply(BigDecimal.valueOf(quantity)));
    }

    private void checkStock(ProductSnapshot product, long quantity) {
        if (product.stock() == null || quantity > product.stock()) throw new InsufficientStockException();
    }
}
