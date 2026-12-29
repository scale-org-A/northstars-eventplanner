package com.northstars.payment.web;

import com.northstars.payment.dto.PaymentRequest;
import com.northstars.payment.dto.PaymentResponse;
import com.northstars.payment.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // =========================================================
    // Health Check Endpoint
    // =========================================================
    @GetMapping("/ping")
    public ResponseEntity<String> ping() {
        return ResponseEntity.ok("payment-ok");
    }

    // =========================================================
    // Payment Endpoints
    // =========================================================

    /**
     * Create a new payment
     * POST /payments
     * Request: { "bookingId": "uuid", "amount": 100.00, "currency": "TRY" }
     * Response: 201 Created with payment details
     */
    @PostMapping
    public ResponseEntity<PaymentResponse> createPayment(@Valid @RequestBody PaymentRequest request) {
        PaymentResponse response = paymentService.createPayment(request);
        return ResponseEntity.status(201).body(response);
    }

    /**
     * Get payment by ID
     * GET /payments/{id}
     * Response: 200 OK with payment details, or 404 if not found
     */
    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponse> getPaymentById(@PathVariable UUID id) {
        PaymentResponse response = paymentService.getPaymentById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Get payment by booking ID
     * GET /payments/booking/{bookingId}
     * Response: 200 OK with payment details, or 404 if not found
     */
    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<PaymentResponse> getPaymentByBookingId(@PathVariable UUID bookingId) {
        PaymentResponse response = paymentService.getPaymentByBookingId(bookingId);
        return ResponseEntity.ok(response);
    }

    /**
     * Get all payments (admin endpoint)
     * GET /payments
     * Response: 200 OK with list of all payments
     */
    @GetMapping
    public ResponseEntity<List<PaymentResponse>> getAllPayments(@RequestParam(required = false) String status) {
        List<PaymentResponse> payments;
        if (status != null && !status.isBlank()) {
            payments = paymentService.getPaymentsByStatus(status);
        } else {
            payments = paymentService.getAllPayments();
        }
        return ResponseEntity.ok(payments);
    }

    /**
     * Request refund for a payment
     * POST /payments/{id}/refund
     * Response: 200 OK with updated payment, or 400 if not eligible for refund
     */
    @PostMapping("/{id}/refund")
    public ResponseEntity<PaymentResponse> refundPayment(@PathVariable UUID id) {
        PaymentResponse response = paymentService.refundPayment(id);
        return ResponseEntity.ok(response);
    }
}
