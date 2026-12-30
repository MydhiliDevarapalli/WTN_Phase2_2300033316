package com.nexora.order.repository;

import com.nexora.order.entity.OrderRecord;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderRepository extends JpaRepository<OrderRecord, String> {
    Optional<OrderRecord> findByUserIdAndIdempotencyKey(String userId, String idempotencyKey);
    Optional<OrderRecord> findByIdAndUserId(String id, String userId);
    List<OrderRecord> findAllByUserIdOrderByCreatedAtDesc(String userId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select orderRecord from OrderRecord orderRecord where orderRecord.id = :id")
    Optional<OrderRecord> lockById(@Param("id") String id);
}
