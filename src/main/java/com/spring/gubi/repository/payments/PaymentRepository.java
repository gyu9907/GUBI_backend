package com.spring.gubi.repository.payments;

import com.spring.gubi.domain.payments.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    @Query("SELECT COALESCE(MAX(p.attempt), 0) FROM Payment p WHERE p.order.id = :orderNo")
    int findMaxAttemptByOrderNo(Long orderNo);

    @Query("SELECT p FROM Payment p WHERE p.merchantUid = :merchantUid")
    Optional<Payment> findByMerchantUid(String merchantUid);
}
