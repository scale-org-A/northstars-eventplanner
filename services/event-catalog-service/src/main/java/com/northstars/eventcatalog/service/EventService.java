package com.northstars.eventcatalog.service;

import com.northstars.eventcatalog.domain.Event;
import com.northstars.eventcatalog.exception.EventNotFoundException;
import com.northstars.eventcatalog.exception.UnauthorizedException;
import com.northstars.eventcatalog.repository.EventRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class EventService {

    private final EventRepository eventRepository;

    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    // --- TEMEL CRUD İŞLEMLERİ ---

    public Page<Event> getAllEvents(Pageable pageable) {
        return eventRepository.findAll(pageable);
    }

    public Event getEventById(String id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new EventNotFoundException(id));
    }

    public Event createEvent(Event event, String organizerId) {
        event.setOrganizerId(organizerId); // Oluşturan kişinin ID'sini kaydet
        return eventRepository.save(event);
    }

    public Event updateEvent(String id, Event updatedEvent, String requesterId, boolean isAdmin) {
        Event existing = getEventById(id);

        // KONTROL: Eğer admin DEĞİLSE ve etkinlik başkasınınsa HATA VER
        if (!isAdmin && !existing.getOrganizerId().equals(requesterId)) {
            throw new UnauthorizedException("Bu etkinliği düzenleme yetkiniz yok. Sadece kendi etkinliklerinizi düzenleyebilirsiniz.");
        }

        // Güncellemeler
        existing.setTitle(updatedEvent.getTitle());
        existing.setDescription(updatedEvent.getDescription());
        existing.setLocation(updatedEvent.getLocation());
        existing.setDate(updatedEvent.getDate());
        existing.setCategory(updatedEvent.getCategory());
        existing.setCapacity(updatedEvent.getCapacity());
        existing.setPrice(updatedEvent.getPrice());

        if (updatedEvent.getStatus() != null) {
            existing.setStatus(updatedEvent.getStatus());
        }

        return eventRepository.save(existing);
    }

    public void deleteEventById(String id, String requesterId, boolean isAdmin) {
        Event existing = getEventById(id);

        // KONTROL: Eğer admin DEĞİLSE ve etkinlik başkasınınsa HATA VER
        if (!isAdmin && !existing.getOrganizerId().equals(requesterId)) {
            throw new UnauthorizedException("Bu etkinliği silme yetkiniz yok.");
        }

        eventRepository.deleteById(id);
    }

    // --- ARAMA VE FİLTRELEME (SEARCH) ---

    // 1. Kategori ve Lokasyon (Mevcut)
    public Page<Event> searchEvents(String category, String location, Pageable pageable) {
        if (category != null && !category.isBlank() && location != null && !location.isBlank()) {
            return eventRepository.findByCategoryAndLocation(category, location, pageable);
        } else if (category != null && !category.isBlank()) {
            return eventRepository.findByCategory(category, pageable);
        } else if (location != null && !location.isBlank()) {
            return eventRepository.findByLocation(location, pageable);
        } else {
            return eventRepository.findAll(pageable);
        }
    }

    // 2. Tarih Aralığı (YENİ)
    public Page<Event> searchByDateRange(LocalDateTime start, LocalDateTime end, Pageable pageable) {
        return eventRepository.findByDateBetween(start, end, pageable);
    }

    // 3. Fiyat Aralığı (YENİ)
    public Page<Event> searchByPriceRange(Double min, Double max, Pageable pageable) {
        return eventRepository.findByPriceBetween(min, max, pageable);
    }

    // 4. Kelime Arama (YENİ)
    public Page<Event> searchByKeyword(String keyword, Pageable pageable) {
        return eventRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(keyword, keyword, pageable);
    }

    // --- DURUM VE KAPASİTE YÖNETİMİ ---

    public Event publishEvent(String id) {
        Event existing = getEventById(id);
        existing.setStatus("PUBLISHED");
        return eventRepository.save(existing);
    }

    public Event cancelEvent(String id) {
        Event existing = getEventById(id);
        existing.setStatus("CANCELED");
        return eventRepository.save(existing);
    }

    public Event decrementCapacity(String id) {
        Event event = getEventById(id);
        if (event.getCapacity() > 0) {
            event.setCapacity(event.getCapacity() - 1);
            return eventRepository.save(event);
        }
        return event;
    }

    public Event incrementCapacity(String id) {
        Event event = getEventById(id);
        event.setCapacity(event.getCapacity() + 1);
        return eventRepository.save(event);
    }

    // --- ADMIN STATISTICS ---

    public long getTotalEventCount() {
        return eventRepository.count();
    }

    public long getPublishedEventCount() {
        return eventRepository.countByStatus("PUBLISHED");
    }
}