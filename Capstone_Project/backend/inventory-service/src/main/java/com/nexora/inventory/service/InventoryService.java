package com.nexora.inventory.service;

import com.nexora.inventory.dto.ReservationLineRequest;
import com.nexora.inventory.dto.ReservationRequest;
import com.nexora.inventory.dto.ReservationResponse;
import com.nexora.inventory.entity.InventoryStock;
import com.nexora.inventory.entity.Reservation;
import com.nexora.inventory.entity.ReservationLine;
import com.nexora.inventory.repository.InventoryStockRepository;
import com.nexora.inventory.repository.ReservationLineRepository;
import com.nexora.inventory.repository.ReservationRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryService {
    private final InventoryStockRepository stock;
    private final ReservationRepository reservations;
    private final ReservationLineRepository lines;
    private final Duration holdDuration;

    public InventoryService(InventoryStockRepository stock, ReservationRepository reservations,
                            ReservationLineRepository lines,
                            @Value("${inventory.reservation-ttl-seconds:1980}") long ttlSeconds) {
        this.stock = stock; this.reservations = reservations; this.lines = lines;
        if (ttlSeconds <= 0) throw new IllegalStateException("Inventory reservation TTL must be positive");
        this.holdDuration = Duration.ofSeconds(ttlSeconds);
    }

    @Transactional
    public ReservationResponse reserve(String userId, ReservationRequest request) {
        if (!request.hasValidId()) throw new IllegalArgumentException("reservationId must be a UUID");
        Map<Long, Integer> quantities = normalize(request.lines());
        Reservation existing = reservations.lockById(request.reservationId()).orElse(null);
        if (existing != null) {
            if (!existing.getUserId().equals(userId)) throw new ReservationConflictException("Reservation belongs to another user");
            List<ReservationLineRequest> existingLines = lines.findAllByReservationIdOrderByProductIdAsc(existing.getId()).stream()
                    .map(line -> new ReservationLineRequest(line.getProductId(), line.getQuantity())).toList();
            if (!existingLines.equals(toLines(quantities))) throw new ReservationConflictException("Reservation id was already used for different items");
            if (!"RESERVED".equals(existing.getStatus())) throw new ReservationConflictException("Reservation is no longer active");
            if (!existing.getExpiresAt().isAfter(Instant.now())) {
                releaseLocked(existing);
                return response(existing, existingLines);
            }
            return response(existing, existingLines);
        }

        List<InventoryStock> locked = stock.lockAllByProductIds(new ArrayList<>(quantities.keySet()));
        if (locked.size() != quantities.size()) {
            Long missing = quantities.keySet().stream().filter(id -> locked.stream().noneMatch(row -> row.getProductId().equals(id))).findFirst().orElseThrow();
            throw new InsufficientInventoryException(missing);
        }
        for (InventoryStock row : locked) {
            int quantity = quantities.get(row.getProductId());
            if (row.getAvailableQuantity() < quantity) throw new InsufficientInventoryException(row.getProductId());
        }

        Instant now = Instant.now();
        Reservation reservation = new Reservation(request.reservationId(), userId, now, now.plus(holdDuration));
        reservations.save(reservation);
        List<ReservationLine> newLines = new ArrayList<>();
        for (InventoryStock row : locked) {
            int quantity = quantities.get(row.getProductId());
            row.reserve(quantity);
            newLines.add(new ReservationLine(request.reservationId(), row.getProductId(), quantity));
        }
        stock.saveAll(locked);
        lines.saveAll(newLines);
        return response(reservation, toLines(quantities));
    }

    @Transactional
    public ReservationResponse release(String userId, String reservationId) {
        Reservation reservation = reservations.lockById(reservationId)
                .orElseThrow(() -> new ReservationNotFoundException(reservationId));
        if (!reservation.getUserId().equals(userId)) throw new ReservationConflictException("Reservation belongs to another user");
        if ("COMMITTED".equals(reservation.getStatus())) throw new ReservationConflictException("Committed inventory cannot be released");
        if ("RELEASED".equals(reservation.getStatus())) {
            return response(reservation, lines.findAllByReservationIdOrderByProductIdAsc(reservationId).stream()
                    .map(line -> new ReservationLineRequest(line.getProductId(), line.getQuantity())).toList());
        }
        releaseLocked(reservation);
        return response(reservation, lines.findAllByReservationIdOrderByProductIdAsc(reservationId).stream()
                .map(line -> new ReservationLineRequest(line.getProductId(), line.getQuantity())).toList());
    }

    @Transactional
    public ReservationResponse releaseInternal(String reservationId) {
        Reservation reservation = reservations.lockById(reservationId)
                .orElseThrow(() -> new ReservationNotFoundException(reservationId));
        if ("COMMITTED".equals(reservation.getStatus())) throw new ReservationConflictException("Committed inventory cannot be released");
        if ("RESERVED".equals(reservation.getStatus())) releaseLocked(reservation);
        return reservationResponse(reservation);
    }

    @Transactional
    public ReservationResponse commitInternal(String reservationId) {
        Reservation reservation = reservations.lockById(reservationId)
                .orElseThrow(() -> new ReservationNotFoundException(reservationId));
        if ("COMMITTED".equals(reservation.getStatus())) return reservationResponse(reservation);
        if (!"RESERVED".equals(reservation.getStatus())) throw new ReservationConflictException("Released inventory cannot be committed");
        if (!reservation.getExpiresAt().isAfter(Instant.now())) {
            releaseLocked(reservation);
            return reservationResponse(reservation);
        }
        List<ReservationLine> reservationLines = lines.findAllByReservationIdOrderByProductIdAsc(reservationId);
        List<InventoryStock> locked = stock.lockAllByProductIds(reservationLines.stream().map(ReservationLine::getProductId).toList());
        if (locked.size() != reservationLines.size()) throw new ReservationConflictException("Reserved inventory rows are incomplete");
        Map<Long, Integer> quantities = new TreeMap<>();
        reservationLines.forEach(line -> quantities.put(line.getProductId(), line.getQuantity()));
        for (InventoryStock row : locked) row.commit(quantities.get(row.getProductId()));
        stock.saveAll(locked);
        reservation.commit();
        return response(reservation, reservationLines.stream().map(line -> new ReservationLineRequest(line.getProductId(), line.getQuantity())).toList());
    }

    @Scheduled(fixedDelayString = "${inventory.expiry-scan-ms:30000}")
    @Transactional
    public void releaseExpiredReservations() {
        for (Reservation reservation : reservations.findAllByStatusAndExpiresAtLessThanEqual("RESERVED", Instant.now())) {
            Reservation locked = reservations.lockById(reservation.getId()).orElse(null);
            if (locked != null && "RESERVED".equals(locked.getStatus()) && !locked.getExpiresAt().isAfter(Instant.now())) releaseLocked(locked);
        }
    }

    private void releaseLocked(Reservation reservation) {
        List<ReservationLine> reservationLines = lines.findAllByReservationIdOrderByProductIdAsc(reservation.getId());
        List<InventoryStock> locked = stock.lockAllByProductIds(reservationLines.stream().map(ReservationLine::getProductId).toList());
        Map<Long, Integer> byId = new TreeMap<>();
        reservationLines.forEach(line -> byId.put(line.getProductId(), line.getQuantity()));
        for (InventoryStock row : locked) row.release(byId.get(row.getProductId()));
        stock.saveAll(locked);
        reservation.release();
    }

    private Map<Long, Integer> normalize(List<ReservationLineRequest> requested) {
        if (requested == null || requested.isEmpty()) throw new IllegalArgumentException("At least one reservation line is required");
        Map<Long, Integer> quantities = new TreeMap<>();
        for (ReservationLineRequest line : requested) {
            if (line.productId() == null || line.productId() <= 0 || line.quantity() == null || line.quantity() <= 0)
                throw new IllegalArgumentException("Product ids and quantities must be positive");
            quantities.merge(line.productId(), line.quantity(), (left, right) -> {
                try { return Math.addExact(left, right); }
                catch (ArithmeticException exception) { throw new IllegalArgumentException("Combined reservation quantity is too large"); }
            });
        }
        return quantities;
    }

    private List<ReservationLineRequest> toLines(Map<Long, Integer> quantities) {
        return quantities.entrySet().stream().map(entry -> new ReservationLineRequest(entry.getKey(), entry.getValue())).toList();
    }

    private ReservationResponse response(Reservation reservation, List<ReservationLineRequest> reservationLines) {
        return new ReservationResponse(reservation.getId(), reservation.getStatus(), reservation.getExpiresAt(), reservationLines);
    }
    private ReservationResponse reservationResponse(Reservation reservation) {
        return response(reservation, lines.findAllByReservationIdOrderByProductIdAsc(reservation.getId()).stream()
                .map(line -> new ReservationLineRequest(line.getProductId(), line.getQuantity())).toList());
    }
}
