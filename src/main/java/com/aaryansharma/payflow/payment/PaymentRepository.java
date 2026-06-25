package com.aaryansharma.payflow.payment;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {

    Optional<Payment> findByIdempotencyKey(String idempotencyKey);

    long countByCustomerIdAndCreatedAtAfter(String customerId, Instant after);
}
