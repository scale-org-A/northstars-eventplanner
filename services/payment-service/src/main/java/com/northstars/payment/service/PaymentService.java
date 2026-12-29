package com.northstars.payment.service;

import com.northstars.payment.client.BookingServiceClient;
import com.northstars.payment.domain.Payment;
import com.northstars.payment.dto.PaymentCallbackRequest;
import com.northstars.payment.dto.PaymentRequest;
import com.northstars.payment.dto.PaymentResponse;
import com.northstars.payment.exception.DuplicatePaymentException;
import com.northstars.payment.exception.InvalidPaymentStateException;
import com.northstars.payment.exception.PaymentNotFoundException;
import com.northstars.payment.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PaymentService {

    private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentRepository paymentRepository;
    private final BookingServiceClient bookingServiceClient;

    @Value("${payment.provider.type:stub}")
    private String providerType;

    @Value("${payment.provider.callback-retry-max-attempts:3}")
    private int maxRetryAttempts;

    @Value("${payment.provider.callback-retry-delay-ms:1000}")
    private long retryDelayMs;

    @Value("${payment.default-currency:TRY}")
    private String defaultCurrency;

    public PaymentService(PaymentRepository paymentRepository,
                         BookingServiceClient bookingServiceClient) {
        this.paymentRepository = paymentRepository;
        this.bookingServiceClient = bookingServiceClient;
    }

    /**
     * Create a new payment for a booking
     * In stub mode, payment succeeds immediately
     * Implements idempotency - prevents duplicate payments for the same booking
     */
    @Transactional
    public PaymentResponse createPayment(PaymentRequest request) {
        logger.info("Creating payment for booking: {}", request.getBookingId());

        // Idempotency check: prevent duplicate payments for the same booking
        if (paymentRepository.existsByBookingId(request.getBookingId())) {
            Optional<Payment> existingPayment = paymentRepository.findByBookingId(request.getBookingId());
            if (existingPayment.isPresent()) {
                Payment payment = existingPayment.get();
                // If existing payment is in terminal state (SUCCEEDED or FAILED), throw exception
                if ("SUCCEEDED".equals(payment.getStatus()) || "REFUNDED".equals(payment.getStatus())) {
                    throw new DuplicatePaymentException(request.getBookingId());
                }
                // If PENDING or FAILED, allow retry by returning existing payment
                logger.info("Returning existing payment {} for booking {}", payment.getId(), request.getBookingId());
                return toResponse(payment);
            }
        }

        // Create payment record
        Payment payment = new Payment(
                request.getBookingId(),
                request.getAmount(),
                request.getCurrency() != null ? request.getCurrency() : defaultCurrency
        );

        // In stub mode, simulate successful payment immediately
        if ("stub".equalsIgnoreCase(providerType)) {
            payment.setStatus("SUCCEEDED");
            payment.setProviderRef("STUB-" + UUID.randomUUID().toString().substring(0, 8));
            logger.info("Stub mode: Payment {} marked as SUCCEEDED", payment.getId());
        }

        Payment savedPayment = paymentRepository.save(payment);

        // If payment succeeded, send async callback to booking service
        if ("SUCCEEDED".equals(savedPayment.getStatus())) {
            sendPaymentCallbackAsync(savedPayment);
        }

        return toResponse(savedPayment);
    }

    /**
     * Get payment by ID
     */
    public PaymentResponse getPaymentById(UUID paymentId) {
        return paymentRepository.findById(paymentId)
                .map(this::toResponse)
                .orElseThrow(() -> new PaymentNotFoundException(paymentId));
    }

    /**
     * Get payment by booking ID
     */
    public PaymentResponse getPaymentByBookingId(UUID bookingId) {
        return paymentRepository.findByBookingId(bookingId)
                .map(this::toResponse)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found for booking: " + bookingId));
    }

    /**
     * Get all payments (for admin purposes)
     */
    public List<PaymentResponse> getAllPayments() {
        return paymentRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get payments by status
     */
    public List<PaymentResponse> getPaymentsByStatus(String status) {
        return paymentRepository.findByStatus(status)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Process refund for a payment
     */
    @Transactional
    public PaymentResponse refundPayment(UUID paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException(paymentId));

        if (!"SUCCEEDED".equals(payment.getStatus())) {
            throw new InvalidPaymentStateException(
                    "Cannot refund payment with status: " + payment.getStatus() + ". Only SUCCEEDED payments can be refunded.");
        }

        payment.setStatus("REFUNDED");
        logger.info("Payment {} refunded", paymentId);
        return toResponse(paymentRepository.save(payment));
    }

    /**
     * Send async callback to booking service with retries
     */
    @Async
    public void sendPaymentCallbackAsync(Payment payment) {
        PaymentCallbackRequest callback = new PaymentCallbackRequest(
                payment.getId(),
                payment.getStatus()
        );

        int attempts = 0;
        boolean success = false;

        while (attempts < maxRetryAttempts && !success) {
            attempts++;
            try {
                logger.info("Sending payment callback to booking service (attempt {}): paymentId={}, bookingId={}, status={}",
                        attempts, payment.getId(), payment.getBookingId(), payment.getStatus());

                bookingServiceClient.paymentCallback(payment.getBookingId(), callback);
                success = true;
                logger.info("Payment callback sent successfully for payment: {}", payment.getId());

            } catch (Exception e) {
                logger.error("Failed to send payment callback (attempt {}): {}", attempts, e.getMessage());
                if (attempts < maxRetryAttempts) {
                    try {
                        Thread.sleep(retryDelayMs * attempts); // Exponential backoff
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        }

        if (!success) {
            logger.error("Failed to send payment callback after {} attempts for payment: {}",
                    maxRetryAttempts, payment.getId());
        }
    }

    /**
     * Convert Payment entity to PaymentResponse DTO
     */
    private PaymentResponse toResponse(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getBookingId(),
                payment.getAmount(),
                payment.getCurrency(),
                payment.getStatus(),
                payment.getProviderRef(),
                payment.getCreatedAt()
        );
    }
}
