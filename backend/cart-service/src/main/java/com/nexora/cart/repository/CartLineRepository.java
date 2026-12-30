package com.nexora.cart.repository;

import com.nexora.cart.entity.CartLine;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CartLineRepository extends JpaRepository<CartLine, Long> {
    List<CartLine> findAllByUserIdOrderByCreatedAtAsc(String userId);
    Optional<CartLine> findByUserIdAndProductId(String userId, Long productId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select line from CartLine line where line.userId = :userId and line.productId = :productId")
    Optional<CartLine> lockByOwnerAndProduct(@Param("userId") String userId, @Param("productId") Long productId);
    void deleteByUserIdAndProductId(String userId, Long productId);
    void deleteAllByUserId(String userId);
}
