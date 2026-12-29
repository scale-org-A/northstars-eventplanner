package com.northstars.payment.dto;

import java.util.UUID;

/**
 * DTO for payment callback to Booking Service
 * Used when Payment Service notifies Booking Service of payment status changes
 */
public class PaymentCallbackRequest {

    private UUID paymentId;
    private String status; // SUCCEEDED or FAILED

    // Default constructor
    public PaymentCallbackRequest() {
    }

    // Full constructor
    public PaymentCallbackRequest(UUID paymentId, String status) {
        this.paymentId = paymentId;
        this.status = status;
    }

    // Getters and Setters
    public UUID getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(UUID paymentId) {
        this.paymentId = paymentId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
