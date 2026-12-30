package com.nexora.payment.repository;

import com.nexora.payment.entity.PaymentAttempt;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentAttemptRepository extends JpaRepository<PaymentAttempt, String> {
    Optional<PaymentAttempt> findByOrderIdAndUserId(String orderId, String userId);
    Optional<PaymentAttempt> findByStripeSessionId(String sessionId);
    Optional<PaymentAttempt> findByStripeSessionIdAndUserId(String sessionId, String userId);
}
