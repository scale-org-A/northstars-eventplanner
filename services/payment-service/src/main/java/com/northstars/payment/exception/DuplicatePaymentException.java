package com.northstars.payment.exception;

import java.util.UUID;

public class DuplicatePaymentException extends RuntimeException {

    public DuplicatePaymentException(UUID bookingId) {
        super("Payment already exists for booking: " + bookingId);
    }

    public DuplicatePaymentException(String message) {
        super(message);
    }
}
