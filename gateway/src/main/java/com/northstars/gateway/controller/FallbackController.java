package com.northstars.gateway.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Fallback controller for circuit breaker
 * Provides fallback responses when downstream services are unavailable
 */
@RestController
@RequestMapping("/fallback")
public class FallbackController {

    private static final Logger logger = LoggerFactory.getLogger(FallbackController.class);

    @GetMapping("/user-service")
    public ResponseEntity<Map<String, Object>> userServiceFallback() {
        logger.warn("User Service is currently unavailable - returning fallback response");
        return createFallbackResponse("User Service", "User service is temporarily unavailable. Please try again later.");
    }

    @GetMapping("/event-catalog-service")
    public ResponseEntity<Map<String, Object>> eventCatalogServiceFallback() {
        logger.warn("Event Catalog Service is currently unavailable - returning fallback response");
        return createFallbackResponse("Event Catalog Service", "Event catalog service is temporarily unavailable. Please try again later.");
    }

    @GetMapping("/booking-service")
    public ResponseEntity<Map<String, Object>> bookingServiceFallback() {
        logger.warn("Booking Service is currently unavailable - returning fallback response");
        return createFallbackResponse("Booking Service", "Booking service is temporarily unavailable. Please try again later.");
    }

    @GetMapping("/payment-service")
    public ResponseEntity<Map<String, Object>> paymentServiceFallback() {
        logger.warn("Payment Service is currently unavailable - returning fallback response");
        return createFallbackResponse("Payment Service", "Payment service is temporarily unavailable. Please try again later.");
    }

    /**
     * Generic fallback for any service
     */
    @GetMapping("/{serviceName}")
    public ResponseEntity<Map<String, Object>> genericFallback(@PathVariable String serviceName) {
        logger.warn("{} is currently unavailable - returning generic fallback response", serviceName);
        return createFallbackResponse(serviceName, "The requested service is temporarily unavailable. Please try again later.");
    }

    private ResponseEntity<Map<String, Object>> createFallbackResponse(String serviceName, String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("error", "Service Unavailable");
        response.put("service", serviceName);
        response.put("message", message);
        response.put("timestamp", LocalDateTime.now().toString());
        response.put("status", HttpStatus.SERVICE_UNAVAILABLE.value());

        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(response);
    }
}
