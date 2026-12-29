package com.northstars.payment.client;

import com.northstars.payment.dto.PaymentCallbackRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.UUID;

/**
 * Feign client for communicating with Booking Service
 * Used to send payment status callbacks
 */
@FeignClient(name = "booking-service", url = "${spring.cloud.openfeign.client.config.booking-service.url:}")
public interface BookingServiceClient {

    /**
     * Send payment callback to Booking Service
     * This is an async webhook that notifies the booking service about payment status changes
     */
    @PostMapping("/bookings/internal/{bookingId}/payment-callback")
    void paymentCallback(@PathVariable("bookingId") UUID bookingId,
                        @RequestBody PaymentCallbackRequest callback);
}
