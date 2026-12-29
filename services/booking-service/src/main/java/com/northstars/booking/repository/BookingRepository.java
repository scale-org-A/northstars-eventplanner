package com.northstars.booking.repository;

import com.northstars.booking.domain.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * BookingRepository - Rezervasyon verilerine erişim için Spring Data JPA repository
 * 
 * Bu interface, PostgreSQL'deki "bookings" tablosuna veri erişimi sağlar
 * Spring Data JPA otomatik olarak bu metodların implementasyonunu oluşturur
 * 
 * JpaRepository'den gelen metodlar:
 * - save(), findById(), findAll(), delete(), vb. (standart CRUD işlemleri)
 * 
 * Custom query metodları:
 * - Method name'lerine göre Spring Data JPA otomatik SQL query oluşturur
 * - Örnek: findByUserId → SELECT * FROM bookings WHERE user_id = ?
 */
@Repository  // Spring'e bu bir repository bean'i olduğunu söyler
public interface BookingRepository extends JpaRepository<Booking, UUID> {

    /**
     * Bir kullanıcının tüm rezervasyonlarını getirir
     * 
     * Kullanım: GET /bookings?userId=... endpoint'i
     * 
     * @param userId Kullanıcı ID'si
     * @return Kullanıcının tüm rezervasyonları (status'e bakılmaksızın)
     */
    List<Booking> findByUserId(UUID userId);

    /**
     * Bir event için tüm rezervasyonları getirir
     * 
     * Kullanım: Event availability hesaplamaları için
     * 
     * @param eventId Event ID'si
     * @return Event için tüm rezervasyonlar
     */
    List<Booking> findByEventId(String eventId);

    /**
     * Belirli bir durumdaki tüm rezervasyonları getirir
     * 
     * Kullanım: 
     * - BookingExpirationScheduler: PENDING rezervasyonları bulmak için
     * - Raporlama ve analiz işlemleri
     * 
     * @param status Rezervasyon durumu (PENDING, CONFIRMED, CANCELED, EXPIRED)
     * @return Belirtilen durumdaki tüm rezervasyonlar
     */
    List<Booking> findByStatus(String status);

    /**
     * Belirli bir kullanıcı ve event için rezervasyonları getirir
     * 
     * Kullanım: Duplicate booking kontrolü için
     * 
     * @param userId Kullanıcı ID'si
     * @param eventId Event ID'si
     * @return Kullanıcının event için tüm rezervasyonları
     */
    List<Booking> findByUserIdAndEventId(UUID userId, String eventId);

    /**
     * Kullanıcının belirli bir event için aktif rezervasyonu var mı kontrol eder
     * 
     * Kullanım: createBooking() metodunda duplicate booking kontrolü için
     * 
     * Örnek: existsByUserIdAndEventIdAndStatusNot(userId, eventId, "CANCELED")
     * → Kullanıcının bu event için CANCELED olmayan (yani aktif) rezervasyonu var mı?
     * 
     * Not: CANCELED ve EXPIRED rezervasyonlar "aktif" sayılmaz
     * Bu yüzden statusNot kullanılarak bu durumlar hariç tutulur
     * 
     * @param userId Kullanıcı ID'si
     * @param eventId Event ID'si
     * @param status Hariç tutulacak durum (genellikle "CANCELED" veya "EXPIRED")
     * @return true: Aktif rezervasyon var, false: Aktif rezervasyon yok
     */
    boolean existsByUserIdAndEventIdAndStatusNot(UUID userId, String eventId, String status);

    /**
     * Bir event için onaylanmış (CONFIRMED) rezervasyon sayısını getirir
     *
     * Kullanım:
     * - Event availability hesaplamaları için
     * - BookingService.getEventAvailability() metodunda
     * - Kalan koltuk sayısı = totalCapacity - confirmedBookings
     *
     * Önemli: Sadece CONFIRMED rezervasyonlar sayılır
     * PENDING, CANCELED, EXPIRED rezervasyonlar kapasiteyi etkilemez
     *
     * @param eventId Event ID'si
     * @param status Rezervasyon durumu (genellikle "CONFIRMED")
     * @return Onaylanmış rezervasyon sayısı
     */
    long countByEventIdAndStatus(String eventId, String status);

    /**
     * Belirli bir durumdaki rezervasyon sayısını getirir
     *
     * Kullanım: Admin statistics için
     *
     * @param status Rezervasyon durumu (PENDING, CONFIRMED, CANCELED, EXPIRED)
     * @return Belirtilen durumdaki rezervasyon sayısı
     */
    long countByStatus(String status);
}
