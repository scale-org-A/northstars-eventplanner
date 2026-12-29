package com.northstars.booking.service;

import com.northstars.booking.client.EventCatalogServiceClient;
import com.northstars.booking.client.PaymentServiceClient;
import com.northstars.booking.domain.Booking;
import com.northstars.booking.dto.BookingRequest;
import com.northstars.booking.dto.BookingResponse;
import com.northstars.booking.dto.EventResponse;
import com.northstars.booking.dto.PaymentCallbackRequest;
import com.northstars.booking.dto.PaymentResponse;
import com.northstars.booking.repository.BookingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Booking Service - Rezervasyon işlemlerini yöneten ana servis sınıfı
 *
 * Bu servis şu işlemleri yapar:
 * - Yeni rezervasyon oluşturma (race condition korumalı)
 * - Rezervasyon onaylama (ödeme sonrası)
 * - Rezervasyon iptal etme
 * - Ödeme callback'lerini işleme
 * - Event Catalog Service ile kapasite yönetimi
 * - Redis ile seat hold yönetimi
 */
@Service
public class BookingService {

    private static final Logger logger = LoggerFactory.getLogger(BookingService.class);

    // Redis key prefix'leri - seat hold ve lock yönetimi için
    private static final String HOLD_KEY_PREFIX = "hold:";          // Kullanıcının geçici olarak tuttuğu koltuk için
    private static final String LOCK_KEY_PREFIX = "lock:event:";    // Race condition önleme için distributed lock

    // Yapılandırma değerleri - application.yml'den okunur
    @Value("${booking.seat-hold-ttl-minutes:10}")
    private int seatHoldTtlMinutes;  // Seat hold'in ne kadar süre geçerli kalacağı (dakika)

    @Value("${booking.capacity-check-enabled:true}")
    private boolean capacityCheckEnabled;  // Kapasite kontrolünün aktif olup olmadığı

    @Value("${booking.lock-timeout-seconds:5}")
    private int lockTimeoutSeconds;  // Redis lock'un otomatik olarak serbest bırakılma süresi (saniye)

    private final BookingRepository bookingRepository;
    private final EventCatalogServiceClient eventCatalogClient;
    private final PaymentServiceClient paymentServiceClient;
    private final StringRedisTemplate redisTemplate;

    public BookingService(BookingRepository bookingRepository,
                          EventCatalogServiceClient eventCatalogClient,
                          PaymentServiceClient paymentServiceClient,
                          StringRedisTemplate redisTemplate) {
        this.bookingRepository = bookingRepository;
        this.eventCatalogClient = eventCatalogClient;
        this.paymentServiceClient = paymentServiceClient;
        this.redisTemplate = redisTemplate;
    }

    /**
     * Yeni bir rezervasyon oluşturur
     *
     * İşlem adımları:
     * 1. Event'in varlığını ve yayınlanmış olup olmadığını kontrol eder
     * 2. Kullanıcının daha önce aktif rezervasyonu olup olmadığını kontrol eder
     * 3. Redis distributed lock alır (race condition önleme)
     * 4. Kapasiteyi tekrar kontrol eder (double-check locking)
     * 5. Redis'te seat hold oluşturur (geçici rezervasyon)
     * 6. PostgreSQL'de booking kaydı oluşturur (status: PENDING)
     *
     * @param request Rezervasyon isteği (eventId ve userId içerir)
     * @return Oluşturulan rezervasyon bilgileri
     * @throws IllegalArgumentException Event bulunamadı veya geçersiz istek
     * @throws IllegalStateException Kapasite doldu, event yayınlanmadı veya duplicate booking
     */
    @Transactional(isolation = Isolation.SERIALIZABLE)  // En yüksek isolation level - race condition önleme için
    public BookingResponse createBooking(BookingRequest request) {
        logger.info("Creating booking for event: {}, user: {}", request.getEventId(), request.getUserId());

        // İstek validasyonu - userId ve eventId zorunlu
        if (request.getUserId() == null || request.getEventId() == null || request.getEventId().isBlank()) {
            throw new IllegalArgumentException("userId and eventId must be provided");
        }

        // Event Catalog Service'den event bilgilerini al ve doğrula
        // Event'in var olması, PUBLISHED durumunda olması ve kapasitesinin > 0 olması gerekir
        EventResponse event;
        try {
            event = eventCatalogClient.getEventById(request.getEventId());
            if (event == null) {
                throw new IllegalArgumentException("Event not found: " + request.getEventId());
            }
            if (!"PUBLISHED".equals(event.getStatus())) {
                throw new IllegalStateException("Event is not published. Current status: " + event.getStatus());
            }
            if (event.getCapacity() <= 0) {
                throw new IllegalStateException("Event is at full capacity. Available capacity: " + event.getCapacity());
            }
        } catch (IllegalStateException | IllegalArgumentException e) {
            // Re-throw business logic exceptions
            throw e;
        } catch (Exception e) {
            logger.error("Failed to validate event {}: {}", request.getEventId(), e.getMessage());
            throw new IllegalArgumentException("Event not available or service error: " + e.getMessage());
        }

        // Aynı kullanıcının aynı event için aktif rezervasyonu var mı kontrol et
        // CANCELED durumundaki rezervasyonlar sayılmaz (kullanıcı tekrar rezervasyon yapabilir)
        boolean alreadyBooked = bookingRepository.existsByUserIdAndEventIdAndStatusNot(
                request.getUserId(),
                request.getEventId(),
                "CANCELED"
        );
        if (alreadyBooked) {
            throw new IllegalStateException("User already has an active booking for this event");
        }

        // KRİTİK: Redis distributed lock kullanarak race condition önleme
        // Lock key formatı: "lock:event:{eventId}"
        String lockKey = LOCK_KEY_PREFIX + request.getEventId();
        Boolean lockAcquired = false;

        try {
            // Redis'te lock almaya çalış (SET NX EX - atomic operation)
            lockAcquired = redisTemplate.opsForValue().setIfAbsent(
                    lockKey,
                    Thread.currentThread().getName(),
                    Duration.ofSeconds(lockTimeoutSeconds)
            );

            if (Boolean.FALSE.equals(lockAcquired)) {
                logger.warn("Could not acquire lock for event: {} - another booking is in progress", request.getEventId());
                throw new IllegalStateException("Event is currently being processed. Please try again in a moment.");
            }

            logger.debug("Lock acquired for event: {}", request.getEventId());

            // Double-check locking: Lock aldıktan sonra kapasiteyi tekrar kontrol et
            if (capacityCheckEnabled) {
                long confirmedCount = bookingRepository.countByEventIdAndStatus(request.getEventId(), "CONFIRMED");
                if (confirmedCount >= event.getCapacity()) {
                    throw new IllegalStateException(
                            String.format("Event capacity reached. Confirmed bookings: %d, Capacity: %d",
                                    confirmedCount, event.getCapacity()));
                }
            }

            // Redis'te seat hold oluştur (TTL ile)
            String holdKey = HOLD_KEY_PREFIX + request.getEventId() + ":" + request.getUserId();
            try {
                redisTemplate.opsForValue().set(holdKey, "1", Duration.ofMinutes(seatHoldTtlMinutes));
                logger.info("Created seat hold: {}", holdKey);
            } catch (Exception e) {
                logger.warn("Failed to create Redis seat hold: {}", e.getMessage());
                // Redis hatası olsa bile devam et (demo amaçlı)
            }

            // DB'de booking kaydı oluştur (status: PENDING varsayımı)
            Booking booking = new Booking(request.getUserId(), request.getEventId());
            Booking savedBooking = bookingRepository.save(booking);

            logger.info("Booking created: {}", savedBooking.getId());
            return toResponse(savedBooking);

        } finally {
            // Her durumda lock'u serbest bırak (exception olsa bile)
            if (Boolean.TRUE.equals(lockAcquired)) {
                try {
                    String lockValue = redisTemplate.opsForValue().get(lockKey);
                    if (Thread.currentThread().getName().equals(lockValue)) {
                        redisTemplate.delete(lockKey);
                        logger.debug("Lock released for event: {}", request.getEventId());
                    }
                } catch (Exception e) {
                    logger.warn("Failed to release lock: {}", e.getMessage());
                }
            }
        }
    }

    /**
     * ID'ye göre rezervasyon bilgilerini getirir
     *
     * @param bookingId Rezervasyon ID'si
     * @return Rezervasyon bilgileri (varsa)
     */
    public Optional<BookingResponse> getBookingById(UUID bookingId) {
        return bookingRepository.findById(bookingId)
                .map(this::toResponse);
    }

    /**
     * Bir kullanıcının tüm rezervasyonlarını getirir
     *
     * @param userId Kullanıcı ID'si
     * @return Kullanıcının tüm rezervasyonları
     */
    public List<BookingResponse> getBookingsByUserId(UUID userId) {
        return bookingRepository.findByUserId(userId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Rezervasyonu onaylar (ödeme başarılı olduktan sonra)
     */
    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public Optional<BookingResponse> confirmBooking(UUID bookingId) {
        logger.info("Confirming booking: {}", bookingId);

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> {
                    logger.warn("Booking not found: {}", bookingId);
                    return new IllegalArgumentException("Booking not found: " + bookingId);
                });

        if (!"PENDING".equals(booking.getStatus())) {
            logger.warn("Cannot confirm booking {}: current status is {}", bookingId, booking.getStatus());
            throw new IllegalStateException(
                    "Cannot confirm booking. Current status: " + booking.getStatus() + ". Only PENDING bookings can be confirmed.");
        }

        return Optional.of(booking).map(b -> {
            if (b.getPaymentId() != null) {
                try {
                    PaymentResponse payment = paymentServiceClient.getPaymentById(b.getPaymentId());
                    if (payment == null) {
                        throw new IllegalStateException("Payment not found for booking");
                    }
                    if (!"SUCCEEDED".equals(payment.getStatus())) {
                        throw new IllegalStateException("Payment not successful. Current status: " + payment.getStatus());
                    }
                } catch (IllegalStateException e) {
                    throw e;
                } catch (Exception e) {
                    logger.error("Failed to verify payment {}: {}", b.getPaymentId(), e.getMessage());
                    throw new IllegalStateException("Cannot confirm booking: payment verification failed");
                }
            }

            boolean capacityDecremented = decrementCapacityWithRetry(b.getEventId());
            if (!capacityDecremented) {
                logger.warn("Booking {} confirmed but capacity decrement failed. Manual intervention may be required.", bookingId);
            }

            releaseSeatHold(b.getEventId(), b.getUserId());

            b.setStatus("CONFIRMED");
            Booking savedBooking = bookingRepository.save(b);

            logger.info("Booking confirmed: {}", bookingId);
            return toResponse(savedBooking);
        });
    }

    /**
     * Rezervasyonu iptal eder
     */
    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public Optional<BookingResponse> cancelBooking(UUID bookingId) {
        logger.info("Canceling booking: {}", bookingId);

        return bookingRepository.findById(bookingId)
                .filter(booking -> !"CANCELED".equals(booking.getStatus()))
                .map(booking -> {
                    if ("CONFIRMED".equals(booking.getStatus())) {
                        try {
                            eventCatalogClient.incrementCapacity(booking.getEventId());
                        } catch (Exception e) {
                            logger.error("Failed to increment capacity: {}", e.getMessage());
                        }
                    }

                    String holdKey = HOLD_KEY_PREFIX + booking.getEventId() + ":" + booking.getUserId();
                    try {
                        redisTemplate.delete(holdKey);
                    } catch (Exception e) {
                        logger.warn("Failed to release Redis seat hold: {}", e.getMessage());
                    }

                    booking.setStatus("CANCELED");
                    Booking savedBooking = bookingRepository.save(booking);

                    logger.info("Booking canceled: {}", bookingId);
                    return toResponse(savedBooking);
                });
    }

    /**
     * Payment Service'den gelen ödeme callback'ini işler
     */
    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public void handlePaymentCallback(UUID bookingId, PaymentCallbackRequest callback) {
        logger.info("Handling payment callback for booking: {}, status: {}", bookingId, callback.getStatus());

        bookingRepository.findById(bookingId)
                .filter(booking -> "PENDING".equals(booking.getStatus()))
                .ifPresent(booking -> {
                    booking.setPaymentId(callback.getPaymentId());

                    if ("SUCCEEDED".equals(callback.getStatus())) {
                        booking.setStatus("CONFIRMED");

                        boolean capacityDecremented = decrementCapacityWithRetry(booking.getEventId());
                        if (!capacityDecremented) {
                            logger.warn("Payment callback processed but capacity decrement failed for booking {}. Manual intervention may be required.",
                                    bookingId);
                        }

                        releaseSeatHold(booking.getEventId(), booking.getUserId());

                        logger.info("Booking auto-confirmed after payment: {}", bookingId);
                    }

                    bookingRepository.save(booking);
                });
    }

    /**
     * Event için satış durumu bilgisini getirir
     */
    public EventResponse getEventAvailability(String eventId) {
        logger.info("Getting availability for event: {}", eventId);

        EventResponse event;
        try {
            event = eventCatalogClient.getEventById(eventId);
            if (event == null) {
                throw new IllegalArgumentException("Event not found: " + eventId);
            }
        } catch (Exception e) {
            logger.error("Failed to get event {} from Event Catalog Service: {}", eventId, e.getMessage());
            throw new IllegalArgumentException("Event not found or service error: " + e.getMessage());
        }

        long confirmedBookings = bookingRepository.countByEventIdAndStatus(eventId, "CONFIRMED");

        long totalCapacity = event.getCapacity();
        long availableSeats = Math.max(0, totalCapacity - confirmedBookings);

        boolean soldOut = availableSeats <= 0;
        boolean lowAvailability = availableSeats > 0 && availableSeats <= 5;

        event.setConfirmedBookings(confirmedBookings);
        event.setAvailableSeats(availableSeats);
        event.setSoldOut(soldOut);
        event.setLowAvailability(lowAvailability);

        logger.debug("Event {} availability: totalCapacity={}, confirmedBookings={}, availableSeats={}, soldOut={}, lowAvailability={}",
                eventId, totalCapacity, confirmedBookings, availableSeats, soldOut, lowAvailability);

        return event;
    }

    /**
     * Event Catalog Service'de kapasiteyi azaltır (retry mekanizmalı)
     */
    private boolean decrementCapacityWithRetry(String eventId) {
        int maxRetries = 3;
        for (int i = 0; i < maxRetries; i++) {
            try {
                eventCatalogClient.decrementCapacity(eventId);
                logger.info("Successfully decremented capacity for event: {}", eventId);
                return true;
            } catch (Exception e) {
                if (i == maxRetries - 1) {
                    logger.error("Failed to decrement capacity after {} retries for event {}: {}",
                            maxRetries, eventId, e.getMessage());
                } else {
                    logger.warn("Retry {}/{}: Failed to decrement capacity, retrying...", i + 1, maxRetries);
                    try {
                        Thread.sleep(100L * (i + 1));
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        }
        return false;
    }

    /**
     * Redis'teki seat hold'i güvenli bir şekilde siler
     */
    private void releaseSeatHold(String eventId, UUID userId) {
        String holdKey = HOLD_KEY_PREFIX + eventId + ":" + userId;
        try {
            redisTemplate.delete(holdKey);
            logger.debug("Released seat hold: {}", holdKey);
        } catch (Exception e) {
            logger.warn("Failed to release Redis seat hold: {}", e.getMessage());
        }
    }

    /**
     * Admin statistics - total booking count
     */
    public long getTotalBookingCount() {
        return bookingRepository.count();
    }

    /**
     * Admin statistics - confirmed booking count
     */
    public long getConfirmedBookingCount() {
        return bookingRepository.countByStatus("CONFIRMED");
    }

    /**
     * Booking entity'sini BookingResponse DTO'suna çevirir
     */
    private BookingResponse toResponse(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getUserId(),
                booking.getEventId(),
                booking.getStatus(),
                booking.getPaymentId(),
                booking.getCreatedAt()
        );
    }
}
