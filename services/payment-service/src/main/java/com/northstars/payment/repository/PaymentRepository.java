package com.northstars.payment.repository;

import com.northstars.payment.domain.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, UUID> {

    // Find payment by booking ID
    Optional<Payment> findByBookingId(UUID bookingId);

    // Find all payments for a booking
    List<Payment> findAllByBookingId(UUID bookingId);

    // Find payments by status
    List<Payment> findByStatus(String status);

    // Check if a payment exists for a booking
    boolean existsByBookingId(UUID bookingId);
}
