package com.nexora.order.repository;

import com.nexora.order.entity.OrderLine;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderLineRepository extends JpaRepository<OrderLine, Long> {
    List<OrderLine> findAllByOrderIdOrderByIdAsc(String orderId);
}
