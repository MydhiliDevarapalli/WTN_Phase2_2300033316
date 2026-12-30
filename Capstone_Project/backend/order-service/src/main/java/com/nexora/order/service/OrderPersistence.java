package com.nexora.order.service;

import com.nexora.order.dto.OrderResponse;
import com.nexora.order.entity.OrderLine;
import com.nexora.order.entity.OrderRecord;
import com.nexora.order.repository.OrderLineRepository;
import com.nexora.order.repository.OrderRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderPersistence {
    private final OrderRepository orders;
    private final OrderLineRepository lines;
    public OrderPersistence(OrderRepository orders, OrderLineRepository lines) { this.orders = orders; this.lines = lines; }

    @Transactional
    public OrderResponse create(OrderRecord order, List<OrderLine> orderLines) {
        orders.saveAndFlush(order);
        lines.saveAll(orderLines);
        return response(order);
    }
    @Transactional(readOnly = true)
    public OrderResponse get(OrderRecord order) { return response(order); }
    @Transactional
    public OrderRecord cancel(OrderRecord order) {
        if (!"PENDING_PAYMENT".equals(order.getStatus())) throw new OrderConflictException("Only pending-payment orders can be cancelled");
        order.cancel(); return orders.saveAndFlush(order);
    }
    private OrderResponse response(OrderRecord order) {
        return OrderResponse.from(order, lines.findAllByOrderIdOrderByIdAsc(order.getId()));
    }
}
