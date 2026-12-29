package com.northstars.eventcatalog.web;

import com.northstars.eventcatalog.domain.Event;
import com.northstars.eventcatalog.dto.EventRequest;
import com.northstars.eventcatalog.dto.EventResponse;
import com.northstars.eventcatalog.mapper.EventMapper;
import com.northstars.eventcatalog.service.EventService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/events")
public class EventCatalogController {

    private final EventService eventService;
    private final EventMapper eventMapper;

    public EventCatalogController(EventService eventService, EventMapper eventMapper) {
        this.eventService = eventService;
        this.eventMapper = eventMapper;
    }

    // Health Check
    @GetMapping("/ping")
    public ResponseEntity<String> ping() {
        return ResponseEntity.ok("event-catalog-ok");
    }

    // =========================================================
    // TEMEL CRUD ENDPOINT'LERİ
    // =========================================================

    // 1. TÜM ETKİNLİKLERİ GETİR
    @GetMapping
    public ResponseEntity<Page<EventResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "date") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir
    ) {
        Sort.Direction direction = sortDir.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

        Page<EventResponse> responsePage = eventService.getAllEvents(pageable)
                .map(eventMapper::toResponse);

        return ResponseEntity.ok(responsePage);
    }

    // 2. ID'YE GÖRE GETİR
    @GetMapping("/{id}")
    public ResponseEntity<EventResponse> getById(@PathVariable String id) {
        Event event = eventService.getEventById(id);
        return ResponseEntity.ok(eventMapper.toResponse(event));
    }

    // 3. OLUŞTUR (Authentication Eklendi)
    @PreAuthorize("hasAnyRole('ORGANIZER', 'ADMIN')")
    @PostMapping
    public ResponseEntity<EventResponse> create(
            @Valid @RequestBody EventRequest request,
            Authentication authentication
    ) {
        String userId = authentication.getName();
        Event eventToSave = eventMapper.toDomain(request);
        Event saved = eventService.createEvent(eventToSave, userId);
        return ResponseEntity.status(201).body(eventMapper.toResponse(saved));
    }

    // 4. GÜNCELLE (Authentication Eklendi)
    @PreAuthorize("hasAnyRole('ORGANIZER', 'ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<EventResponse> update(
            @PathVariable String id,
            @Valid @RequestBody EventRequest request,
            Authentication authentication
    ) {
        String userId = authentication.getName();
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        Event eventUpdateInfo = eventMapper.toDomain(request);
        Event saved = eventService.updateEvent(id, eventUpdateInfo, userId, isAdmin);
        return ResponseEntity.ok(eventMapper.toResponse(saved));
    }

    // 5. SİL (Authentication Eklendi)
    @PreAuthorize("hasAnyRole('ORGANIZER', 'ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable String id,
            Authentication authentication
    ) {
        String userId = authentication.getName();
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        eventService.deleteEventById(id, userId, isAdmin);
        return ResponseEntity.noContent().build();
    }

    // =========================================================
    // ARAMA VE FİLTRELEME ENDPOINT'LERİ (SEARCH)
    // =========================================================

    // A. Genel Arama (Kategori, Lokasyon)
    @GetMapping("/search")
    public ResponseEntity<Page<EventResponse>> search(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String location,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "date") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir
    ) {
        Sort.Direction direction = sortDir.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

        Page<EventResponse> responsePage = eventService.searchEvents(category, location, pageable)
                .map(eventMapper::toResponse);

        return ResponseEntity.ok(responsePage);
    }

    // B. Tarih Aralığı Arama (YENİ)
    @GetMapping("/search/date")
    public ResponseEntity<Page<EventResponse>> searchByDate(
            @RequestParam LocalDateTime start,
            @RequestParam LocalDateTime end,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "date") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir
    ) {
        Sort.Direction direction = sortDir.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

        Page<EventResponse> responsePage = eventService.searchByDateRange(start, end, pageable)
                .map(eventMapper::toResponse);

        return ResponseEntity.ok(responsePage);
    }

    // C. Fiyat Aralığı Arama (YENİ)
    @GetMapping("/search/price")
    public ResponseEntity<Page<EventResponse>> searchByPrice(
            @RequestParam Double min,
            @RequestParam Double max,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "price") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir
    ) {
        Sort.Direction direction = sortDir.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

        Page<EventResponse> responsePage = eventService.searchByPriceRange(min, max, pageable)
                .map(eventMapper::toResponse);

        return ResponseEntity.ok(responsePage);
    }

    // D. Kelime Arama (YENİ)
    @GetMapping("/search/text")
    public ResponseEntity<Page<EventResponse>> searchByText(
            @RequestParam("q") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "date") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir
    ) {
        Sort.Direction direction = sortDir.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

        Page<EventResponse> responsePage = eventService.searchByKeyword(keyword, pageable)
                .map(eventMapper::toResponse);

        return ResponseEntity.ok(responsePage);
    }

    // =========================================================
    // GELİŞMİŞ ÖZELLİKLER (STATUS & CAPACITY)
    // =========================================================

    @PreAuthorize("hasAnyRole('ORGANIZER', 'ADMIN')")
    @PatchMapping("/{id}/publish")
    public ResponseEntity<EventResponse> publish(@PathVariable String id) {
        Event saved = eventService.publishEvent(id);
        return ResponseEntity.ok(eventMapper.toResponse(saved));
    }

    @PreAuthorize("hasAnyRole('ORGANIZER', 'ADMIN')")
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<EventResponse> cancel(@PathVariable String id) {
        Event saved = eventService.cancelEvent(id);
        return ResponseEntity.ok(eventMapper.toResponse(saved));
    }

    @PostMapping("/internal/{id}/decrement-capacity")
    public ResponseEntity<EventResponse> decrementCapacity(@PathVariable String id) {
        Event saved = eventService.decrementCapacity(id);
        return ResponseEntity.ok(eventMapper.toResponse(saved));
    }

    @PostMapping("/internal/{id}/increment-capacity")
    public ResponseEntity<EventResponse> incrementCapacity(@PathVariable String id) {
        Event saved = eventService.incrementCapacity(id);
        return ResponseEntity.ok(eventMapper.toResponse(saved));
    }

    // =========================================================
    // ADMIN ENDPOINTS
    // =========================================================

    /**
     * Get admin statistics
     * GET /api/events/admin/stats
     */
    @GetMapping("/admin/stats")
    public ResponseEntity<java.util.Map<String, Object>> getAdminStats() {
        long totalEvents = eventService.getTotalEventCount();
        long publishedEvents = eventService.getPublishedEventCount();
        return ResponseEntity.ok(java.util.Map.of(
            "totalEvents", totalEvents,
            "publishedEvents", publishedEvents
        ));
    }
}