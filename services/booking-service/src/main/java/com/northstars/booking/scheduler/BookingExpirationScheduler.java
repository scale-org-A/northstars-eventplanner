package com.northstars.booking.scheduler;

import com.northstars.booking.domain.Booking;
import com.northstars.booking.repository.BookingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Booking Expiration Scheduler - Eski PENDING rezervasyonları otomatik olarak expire eder
 * 
 * Bu scheduled task periyodik olarak çalışır ve:
 * - TTL süresini aşmış PENDING rezervasyonları bulur
 * - Durumlarını EXPIRED yapar
 * - Redis'teki seat hold'leri temizler
 * 
 * Çalışma sıklığı: Her 5 dakikada bir (300000 ms)
 */
@Component
public class BookingExpirationScheduler {

    private static final Logger logger = LoggerFactory.getLogger(BookingExpirationScheduler.class);
    private static final String HOLD_KEY_PREFIX = "hold:";  // Redis key prefix

    @Value("${booking.seat-hold-ttl-minutes:10}")  // application.yml'den okunur
    private int seatHoldTtlMinutes;  // Seat hold'in geçerli kalma süresi (dakika)

    private final BookingRepository bookingRepository;
    private final StringRedisTemplate redisTemplate;

    public BookingExpirationScheduler(BookingRepository bookingRepository,
                                     StringRedisTemplate redisTemplate) {
        this.bookingRepository = bookingRepository;
        this.redisTemplate = redisTemplate;
    }

    /**
     * TTL süresini aşmış PENDING rezervasyonları expire eder
     * 
     * Çalışma sıklığı: Her 5 dakikada bir (300000 ms)
     * 
     * İşlem adımları:
     * 1. TTL süresini aşmış PENDING rezervasyonları bul
     * 2. Her biri için:
     *    - Redis'teki seat hold'i sil
     *    - Rezervasyon durumunu EXPIRED yap
     */
    @Scheduled(fixedRate = 300000) // 5 dakika (milisaniye cinsinden)
    @Transactional  // Transaction içinde çalışır - tüm işlemler atomik
    public void expireOldBookings() {
        logger.debug("Running booking expiration check...");

        // Expiration threshold hesapla: şu anki zaman - TTL süresi
        LocalDateTime expirationThreshold = LocalDateTime.now().minusMinutes(seatHoldTtlMinutes);
        
        // TTL süresini aşmış tüm PENDING rezervasyonları bul
        List<Booking> expiredBookings = bookingRepository.findByStatus("PENDING")
                .stream()
                .filter(booking -> booking.getCreatedAt().isBefore(expirationThreshold))  // TTL'yi aşmış mı?
                .toList();

        if (expiredBookings.isEmpty()) {
            logger.debug("No expired bookings found");
            return;
        }

        logger.info("Found {} expired bookings to process", expiredBookings.size());

        // Her expire edilecek rezervasyon için işlem yap
        for (Booking booking : expiredBookings) {
            try {
                // Redis'teki seat hold'i sil (artık gerekli değil)
                String holdKey = HOLD_KEY_PREFIX + booking.getEventId() + ":" + booking.getUserId();
                try {
                    redisTemplate.delete(holdKey);
                    logger.debug("Released Redis seat hold: {}", holdKey);
                } catch (Exception e) {
                    logger.warn("Failed to release Redis seat hold {}: {}", holdKey, e.getMessage());
                }

                // Rezervasyon durumunu EXPIRED yap ve kaydet
                booking.setStatus("EXPIRED");
                bookingRepository.save(booking);

                logger.info("Expired booking: {} for event: {}, user: {}", 
                        booking.getId(), booking.getEventId(), booking.getUserId());

            } catch (Exception e) {
                logger.error("Error expiring booking {}: {}", booking.getId(), e.getMessage(), e);
            }
        }

        logger.info("Completed expiration check. Processed {} bookings", expiredBookings.size());
    }
}

