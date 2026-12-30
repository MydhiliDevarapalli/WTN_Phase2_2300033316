package com.nexora.order.service;

import com.nexora.order.dto.CartSnapshot;
import com.nexora.order.dto.AddressSnapshot;
import com.nexora.order.dto.OrderResponse;
import com.nexora.order.dto.ReservationRequest;
import com.nexora.order.dto.ReservationResponse;
import com.nexora.order.dto.PaymentResultResponse;
import com.nexora.order.entity.OrderLine;
import com.nexora.order.entity.OrderRecord;
import com.nexora.order.repository.OrderRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
    private final RestClient cartClient;
    private final RestClient inventoryClient;
    private final RestClient authClient;
    private final OrderRepository orders;
    private final OrderPersistence persistence;
    private final String inventoryServiceKey;
    private final String internalApiKey;

    public OrderService(@Qualifier("cartClient") RestClient cartClient,
                        @Qualifier("inventoryClient") RestClient inventoryClient,
                        @Qualifier("authClient") RestClient authClient,
                        OrderRepository orders, OrderPersistence persistence,
                        @org.springframework.beans.factory.annotation.Value("${services.inventory.api-key}") String inventoryServiceKey,
                        @org.springframework.beans.factory.annotation.Value("${security.internal-api-key}") String internalApiKey) {
        this.cartClient = cartClient; this.inventoryClient = inventoryClient; this.authClient = authClient;
        this.orders = orders; this.persistence = persistence;
        this.inventoryServiceKey = inventoryServiceKey;
        this.internalApiKey = internalApiKey;
    }

    public OrderResponse checkout(String userId, String bearer, String idempotencyKey, String addressId) {
        try { UUID.fromString(idempotencyKey); }
        catch (RuntimeException exception) { throw new IllegalArgumentException("Idempotency-Key must be a UUID"); }
        var existing = orders.findByUserIdAndIdempotencyKey(userId, idempotencyKey);
        if (existing.isPresent()) return persistence.get(existing.get());
        AddressSnapshot address = authorizedGetAddress(bearer, addressId);
        CartSnapshot cart = authorizedGetCart(bearer);
        if (cart == null) throw new DownstreamServiceException("Cart service returned no cart data");
        if (cart.items() == null || cart.items().isEmpty()) throw new OrderConflictException("The cart is empty");
        for (var item : cart.items()) {
            if (item.product() == null || item.product().price() == null || item.product().id() == null || item.quantity() == null || item.quantity() <= 0)
                throw new OrderConflictException("Cart contains an invalid line");
        }
        BigDecimal subtotal = cart.items().stream().map(item -> item.product().price().multiply(BigDecimal.valueOf(item.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal deliveryFee = OrderPricing.deliveryFee(subtotal);
        BigDecimal total = subtotal.add(deliveryFee);
        List<ReservationRequest.Line> requested = cart.items().stream()
                .map(item -> new ReservationRequest.Line(item.product().id(), item.quantity())).toList();
        ReservationResponse reservation = reserve(bearer, new ReservationRequest(idempotencyKey, requested));
        if (reservation == null) throw new DownstreamServiceException("Inventory service returned no reservation data");
        if (!"RESERVED".equals(reservation.status())) throw new OrderConflictException("Inventory reservation expired; retry checkout");

        String orderId = UUID.randomUUID().toString();
        OrderRecord order = new OrderRecord(orderId, userId, idempotencyKey, idempotencyKey, total, deliveryFee, address);
        List<OrderLine> orderLines = cart.items().stream().map(item -> new OrderLine(orderId, item.product().id(),
                item.product().name(), item.product().imageUrl(), item.product().price(), item.quantity())).toList();
        try { return persistence.create(order, orderLines); }
        catch (RuntimeException exception) {
            var concurrent = orders.findByUserIdAndIdempotencyKey(userId, idempotencyKey);
            if (concurrent.isPresent()) return persistence.get(concurrent.get());
            try { release(bearer, idempotencyKey); }
            catch (RuntimeException compensationFailure) { log.error("Inventory release compensation failed for reservation {}", idempotencyKey); }
            throw exception;
        }
    }

    public OrderResponse findOne(String userId, String orderId) {
        return persistence.get(orders.findByIdAndUserId(orderId, userId).orElseThrow(() -> new OrderNotFoundException(orderId)));
    }

    public List<OrderResponse> findMine(String userId) {
        return orders.findAllByUserIdOrderByCreatedAtDesc(userId).stream().map(persistence::get).toList();
    }

    @Transactional
    public OrderResponse cancel(String userId, String orderId, String bearer) {
        OrderRecord order = orders.lockById(orderId).filter(record -> record.getUserId().equals(userId))
                .orElseThrow(() -> new OrderNotFoundException(orderId));
        OrderRecord cancelled = persistence.cancel(order);
        release(bearer, cancelled.getReservationId());
        return persistence.get(cancelled);
    }

    @Transactional
    public PaymentResultResponse applyPaymentResult(String orderId, boolean successful, boolean refundCompleted, String paymentIntentId) {
        if (successful && (paymentIntentId == null || paymentIntentId.isBlank()))
            throw new IllegalArgumentException("Successful payments require a payment intent reference");
        OrderRecord order = orders.lockById(orderId).orElseThrow(() -> new OrderNotFoundException(orderId));
        if (refundCompleted && "REFUND_PENDING".equals(order.getPaymentStatus())) {
            order.refundCompleted();
            orders.saveAndFlush(order);
            return new PaymentResultResponse(order.getStatus(), order.getPaymentStatus(), false);
        }
        if ("REFUNDED".equals(order.getPaymentStatus()))
            return new PaymentResultResponse(order.getStatus(), order.getPaymentStatus(), false);
        if (successful) {
            if ("PAID".equals(order.getPaymentStatus()))
                return new PaymentResultResponse(order.getStatus(), order.getPaymentStatus(), false);
            if ("REFUND_PENDING".equals(order.getPaymentStatus()))
                return new PaymentResultResponse(order.getStatus(), order.getPaymentStatus(), true);
            if (!"PENDING_PAYMENT".equals(order.getStatus())) {
                order.refundRequired(paymentIntentId);
                orders.saveAndFlush(order);
                return new PaymentResultResponse(order.getStatus(), order.getPaymentStatus(), true);
            }
            ReservationResponse committed = internalInventoryAction(order.getReservationId(), "commit");
            if (!"COMMITTED".equals(committed.status())) {
                order.refundRequired(paymentIntentId);
                orders.saveAndFlush(order);
                return new PaymentResultResponse(order.getStatus(), order.getPaymentStatus(), true);
            }
            order.paymentSucceeded(paymentIntentId);
            orders.saveAndFlush(order);
        } else if ("PENDING_PAYMENT".equals(order.getStatus())) {
            internalInventoryAction(order.getReservationId(), "release");
            order.paymentFailed();
            orders.saveAndFlush(order);
        }
        return new PaymentResultResponse(order.getStatus(), order.getPaymentStatus(), "REFUND_PENDING".equals(order.getPaymentStatus()));
    }

    private CartSnapshot authorizedGetCart(String bearer) {
        try { return cartClient.get().uri("/cart").header(HttpHeaders.AUTHORIZATION, bearer).retrieve().body(CartSnapshot.class); }
        catch (RestClientException exception) { throw new DownstreamServiceException("Cart service is temporarily unavailable"); }
    }
    private AddressSnapshot authorizedGetAddress(String bearer, String addressId) {
        try {
            AddressSnapshot address = authClient.get().uri("/auth/addresses/{id}", addressId)
                    .header(HttpHeaders.AUTHORIZATION, bearer).retrieve().body(AddressSnapshot.class);
            if (address == null) throw new DownstreamServiceException("Address service returned no address data");
            return address;
        }
        catch (RestClientResponseException exception) {
            if (exception.getStatusCode().value() == 404) throw new OrderConflictException("Selected delivery address is unavailable");
            throw new DownstreamServiceException("Address service is temporarily unavailable");
        } catch (RestClientException exception) { throw new DownstreamServiceException("Address service is temporarily unavailable"); }
    }
    private ReservationResponse reserve(String bearer, ReservationRequest request) {
        try { return inventoryClient.post().uri("/inventory/reservations").header(HttpHeaders.AUTHORIZATION, bearer).header("X-Service-Key", inventoryServiceKey).body(request).retrieve().body(ReservationResponse.class); }
        catch (RestClientResponseException exception) {
            if (exception.getStatusCode().value() == 409) throw new OrderConflictException("Inventory is no longer available for this cart");
            throw new DownstreamServiceException("Inventory reservation failed");
        } catch (RestClientException exception) { throw new DownstreamServiceException("Inventory reservation failed"); }
    }
    private void release(String bearer, String reservationId) {
        try { inventoryClient.post().uri("/inventory/reservations/{id}/release", reservationId).header(HttpHeaders.AUTHORIZATION, bearer).header("X-Service-Key", inventoryServiceKey).retrieve().toBodilessEntity(); }
        catch (RestClientException exception) { throw new DownstreamServiceException("Inventory release is pending automatic expiry"); }
    }
    private ReservationResponse internalInventoryAction(String reservationId, String action) {
        try {
            ReservationResponse result = inventoryClient.post().uri("/internal/inventory/reservations/{id}/{action}", reservationId, action)
                    .header("X-Service-Key", inventoryServiceKey).retrieve().body(ReservationResponse.class);
            if (result == null) throw new DownstreamServiceException("Inventory service returned no payment update");
            return result;
        }
        catch (RestClientException exception) { throw new DownstreamServiceException("Inventory payment update is temporarily unavailable"); }
    }
}
