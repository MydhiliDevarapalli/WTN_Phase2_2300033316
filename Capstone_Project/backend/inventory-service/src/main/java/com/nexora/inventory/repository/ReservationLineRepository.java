package com.nexora.inventory.repository;

import com.nexora.inventory.entity.ReservationLine;
import com.nexora.inventory.entity.ReservationLineId;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservationLineRepository extends JpaRepository<ReservationLine, ReservationLineId> {
    List<ReservationLine> findAllByReservationIdOrderByProductIdAsc(String reservationId);
}
