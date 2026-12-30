package com.nexora.cart.repository;

import com.nexora.cart.entity.WishlistEntry;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WishlistRepository extends JpaRepository<WishlistEntry, Long> {
    List<WishlistEntry> findAllByUserIdOrderByCreatedAtDesc(String userId);
    Optional<WishlistEntry> findByUserIdAndProductId(String userId, Long productId);
    @Modifying
    @Query(value = "INSERT IGNORE INTO wishlist_items (user_id, product_id, created_at) VALUES (:userId, :productId, CURRENT_TIMESTAMP(6))", nativeQuery = true)
    int insertIfMissing(@Param("userId") String userId, @Param("productId") Long productId);
    void deleteByUserIdAndProductId(String userId, Long productId);
}
