package com.northstars.booking.web;

import com.northstars.booking.dto.BookingRequest;
import com.northstars.booking.dto.BookingResponse;
import com.northstars.booking.dto.EventResponse;
import com.northstars.booking.dto.PaymentCallbackRequest;
import com.northstars.booking.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Booking Controller - Rezervasyon işlemleri için REST API endpoint'leri
 * 
 * Bu controller şu endpoint'leri sağlar:
 * - POST /bookings - Yeni rezervasyon oluştur
 * - GET /bookings/{id} - Rezervasyon detayı getir
 * - GET /bookings?userId=... - Kullanıcının rezervasyonlarını getir
 * - POST /bookings/{id}/confirm - Rezervasyonu onayla
 * - POST /bookings/{id}/cancel - Rezervasyonu iptal et
 * - POST /bookings/internal/{id}/payment-callback - Ödeme callback (internal)
 * - GET /bookings/ping - Health check
 */
@RestController
@RequestMapping("/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    // =========================================================
    // Health Check Endpoint
    // =========================================================
    @GetMapping("/ping")
    public ResponseEntity<String> ping() {
        return ResponseEntity.ok("booking-ok");
    }

    // =========================================================
    // Booking Endpoints (per System Design Draft Section 6.3)
    // =========================================================

    /**
     * Create a new booking
     * POST /bookings
     * Request: { "eventId": "evt-001" }
     * Headers: X-User-Id (from Gateway JWT validation) or userId in body (fallback)
     * Response 201: booking details with status PENDING
     * Errors handled by GlobalExceptionHandler:
     * - 400: Invalid request data (validation errors)
     * - 409: Capacity exceeded, event not published, duplicate booking
     */
    @PostMapping
    public ResponseEntity<BookingResponse> createBooking(
            @RequestHeader(value = "X-User-Id", required = false) String headerUserId,  // API Gateway'den gelen JWT'den extract edilen userId
            @Valid @RequestBody BookingRequest request) {  // @Valid ile request body validasyonu yapılır
        // userId önceliği: Header'dan gelen (JWT'den) > Request body'den gelen
        // API Gateway JWT'yi validate edip X-User-Id header'ını set eder (güvenlik için)
        if (headerUserId != null && !headerUserId.isBlank()) {
            try {
                request.setUserId(UUID.fromString(headerUserId));
            } catch (IllegalArgumentException e) {
                // Header'da geçersiz UUID formatı - body'deki değeri kullan (fallback)
            }
        }
        BookingResponse response = bookingService.createBooking(request);
        return ResponseEntity.status(201).body(response);  // 201 Created - yeni kaynak oluşturuldu
    }

    /**
     * Get booking by ID
     * GET /bookings/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<BookingResponse> getBookingById(@PathVariable UUID id) {
        return bookingService.getBookingById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * Get bookings for a user
     * GET /bookings?userId=... (optional, uses X-User-Id header if not provided)
     * Headers: X-User-Id (from Gateway JWT validation)
     */
    @GetMapping
    public ResponseEntity<List<BookingResponse>> getBookingsByUser(
            @RequestHeader(value = "X-User-Id", required = false) String headerUserId,  // JWT'den gelen userId
            @RequestParam(required = false) UUID userId) {  // Query parameter'dan gelen userId
        // userId önceliği: Query parameter > Header
        // Eğer query parameter yoksa, header'dan al (JWT'den)
        UUID targetUserId = userId;
        if (targetUserId == null && headerUserId != null && !headerUserId.isBlank()) {
            try {
                targetUserId = UUID.fromString(headerUserId);
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().build();  // Geçersiz UUID formatı
            }
        }
        if (targetUserId == null) {
            return ResponseEntity.badRequest().build();  // userId belirtilmemiş
        }
        List<BookingResponse> bookings = bookingService.getBookingsByUserId(targetUserId);
        return ResponseEntity.ok(bookings);
    }

    /**
     * Confirm booking after payment
     * POST /bookings/{id}/confirm
     * Errors handled by GlobalExceptionHandler:
     * - 400: Booking not found
     * - 409: Payment not successful, booking already confirmed/canceled
     */
    @PostMapping("/{id}/confirm")
    public ResponseEntity<BookingResponse> confirmBooking(@PathVariable UUID id) {
        BookingResponse response = bookingService.confirmBooking(id)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found: " + id));
        return ResponseEntity.ok(response);
    }

    /**
     * Cancel booking
     * POST /bookings/{id}/cancel
     */
    @PostMapping("/{id}/cancel")
    public ResponseEntity<BookingResponse> cancelBooking(@PathVariable UUID id) {
        return bookingService.cancelBooking(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // =========================================================
    // Internal Endpoints (for inter-service communication)
    // =========================================================

    /**
     * Payment callback endpoint
     * POST /bookings/internal/{bookingId}/payment-callback
     * Called by Payment Service to notify payment status
     * This is an internal endpoint for inter-service communication
     * Errors handled by GlobalExceptionHandler
     */
    /**
     * Payment Service'den gelen ödeme callback endpoint'i (internal)
     * 
     * Bu endpoint sadece diğer servisler (Payment Service) tarafından çağrılır
     * Normal kullanıcılar bu endpoint'i çağıramaz (internal)
     * 
     * @param bookingId Rezervasyon ID'si
     * @param callback Ödeme callback bilgileri (paymentId ve status)
     * @return 200 OK (void response)
     */
    @PostMapping("/internal/{bookingId}/payment-callback")
    public ResponseEntity<Void> paymentCallback(
            @PathVariable UUID bookingId,
            @RequestBody PaymentCallbackRequest callback) {
        bookingService.handlePaymentCallback(bookingId, callback);
        return ResponseEntity.ok().build();  // 200 OK - işlem başarılı
    }

    /**
     * Event için satış durumu bilgisini getirir (internal endpoint)
     * 
     * Event Catalog Service'in event listesinde göstermek için kullanılır
     * Bir etkinliğin satış durumunu (sold out mu, kaç koltuk kaldı) döner
     * 
     * Bu endpoint sadece diğer servisler (Event Catalog Service) tarafından çağrılır
     * Normal kullanıcılar bu endpoint'i çağıramaz (internal)
     * 
     * Kullanım: Event Catalog Service, event listesinde "Sold Out" veya "Son 2 Koltuk" 
     * gibi bilgileri göstermek için bu endpoint'i çağırır
     * 
     * Response: EventResponse DTO'su availability bilgileri ile genişletilmiş halde döner
     * (availableSeats, soldOut, lowAvailability, confirmedBookings alanları set edilir)
     * 
     * @param eventId Event ID'si
     * @return Event bilgileri + availability bilgileri
     * Errors handled by GlobalExceptionHandler:
     * - 400: Event not found
     */
    @GetMapping("/internal/event/{eventId}/availability")
    public ResponseEntity<EventResponse> getEventAvailability(
            @PathVariable String eventId) {
        EventResponse response = bookingService.getEventAvailability(eventId);
        return ResponseEntity.ok(response);  // 200 OK - başarılı
    }

    // =========================================================
    // Admin Endpoints
    // =========================================================

    /**
     * Get admin statistics
     * GET /bookings/admin/stats
     */
    @GetMapping("/admin/stats")
    public ResponseEntity<java.util.Map<String, Object>> getAdminStats() {
        long totalBookings = bookingService.getTotalBookingCount();
        long confirmedBookings = bookingService.getConfirmedBookingCount();
        return ResponseEntity.ok(java.util.Map.of(
            "totalBookings", totalBookings,
            "confirmedBookings", confirmedBookings
        ));
    }
}
