package com.nexora.inventory.repository;

import com.nexora.inventory.entity.Reservation;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;

public interface ReservationRepository extends JpaRepository<Reservation, String> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select reservation from Reservation reservation where reservation.id = :id")
    Optional<Reservation> lockById(@Param("id") String id);
    List<Reservation> findAllByStatusAndExpiresAtLessThanEqual(String status, Instant time);
}
