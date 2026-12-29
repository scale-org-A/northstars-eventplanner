package com.northstars.eventcatalog.repository;

import com.northstars.eventcatalog.domain.Event;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface EventRepository extends MongoRepository<Event, String> {

    // 1. Kategoriye göre bul
    Page<Event> findByCategory(String category, Pageable pageable);

    // 2. Lokasyona göre bul
    Page<Event> findByLocation(String location, Pageable pageable);

    // 3. Kategori VE Lokasyona göre bul
    Page<Event> findByCategoryAndLocation(String category, String location, Pageable pageable);

    // --- YENİ EKLENEN SORGULAR (Filtreleme Özellikleri) ---

    // 4. Tarih Aralığına Göre Bul (Örn: Bu hafta sonu olanlar)
    // "date" alanı "start" ve "end" arasındaysa getir.
    Page<Event> findByDateBetween(LocalDateTime start, LocalDateTime end, Pageable pageable);

    // 5. Fiyat Aralığına Göre Bul (Örn: 100 TL ile 500 TL arası)
    Page<Event> findByPriceBetween(Double minPrice, Double maxPrice, Pageable pageable);

    // 6. Kelime Arama (Başlık veya Açıklamada geçen kelimeyi bul)
    // "ContainingIgnoreCase": Büyük/küçük harf fark etmeksizin içinde geçeni bulur (SQL'deki LIKE %query% gibi)
    Page<Event> findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(String title, String description, Pageable pageable);

    // 7. Duruma göre sayma (Admin statistics için)
    long countByStatus(String status);
}