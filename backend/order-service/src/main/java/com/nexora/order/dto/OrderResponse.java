package com.nexora.order.dto;

import com.nexora.order.entity.OrderLine;
import com.nexora.order.entity.OrderRecord;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderResponse(String id, String status, String paymentStatus, BigDecimal subtotal,
                            BigDecimal deliveryFee, BigDecimal total, String currency, Instant createdAt,
                            Address address, List<Item> items) {
    public record Address(String label, String recipientName, String phone, String line1, String line2,
                          String city, String region, String postalCode, String country) { }
    public record Item(Long productId, String name, String imageUrl, BigDecimal unitPrice,
                       int quantity, BigDecimal lineTotal) { }
    public static OrderResponse from(OrderRecord order, List<OrderLine> lines) {
        BigDecimal fee = order.getDeliveryFee() == null ? BigDecimal.ZERO : order.getDeliveryFee();
        return new OrderResponse(order.getId(), order.getStatus(), order.getPaymentStatus(), order.getTotal().subtract(fee),
                fee, order.getTotal(), order.getCurrency(), order.getCreatedAt(),
                order.getAddressLabel() == null ? null : new Address(order.getAddressLabel(), order.getRecipientName(),
                        order.getRecipientPhone(), order.getAddressLine1(), order.getAddressLine2(), order.getAddressCity(),
                        order.getAddressRegion(), order.getAddressPostalCode(), order.getAddressCountry()),
                lines.stream().map(line -> new Item(line.getProductId(),
                line.getProductName(), line.getImageUrl(), line.getUnitPrice(), line.getQuantity(), line.getLineTotal())).toList());
    }
}
