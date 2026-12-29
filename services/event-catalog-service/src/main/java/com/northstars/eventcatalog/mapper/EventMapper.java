package com.northstars.eventcatalog.mapper;

import com.northstars.eventcatalog.domain.Event;
import com.northstars.eventcatalog.dto.EventRequest;
import com.northstars.eventcatalog.dto.EventResponse;
import org.springframework.stereotype.Component;

@Component
public class EventMapper {

    // Domain (Veritabanı Nesnesi) -> Response (Kullanıcıya giden)
    public EventResponse toResponse(Event event) {
        if (event == null) {
            return null;
        }
        // GÜNCELLEME: organizerId ve status alanları da eklendi.
        return new EventResponse(
                event.getId(),
                event.getTitle(),
                event.getDescription(),
                event.getCategory(),
                event.getLocation(),
                event.getDate(),
                event.getCapacity(),
                event.getPrice(),
                event.getOrganizerId(), // Eklendi
                event.getStatus()       // Eklendi
        );
    }

    // Request (Kullanıcıdan gelen) -> Domain (Veritabanı Nesnesi)
    public Event toDomain(EventRequest request) {
        if (request == null) {
            return null;
        }
        return new Event(
                request.getTitle(),
                request.getDescription(),
                request.getCategory(),
                request.getLocation(),
                request.getDate(),
                request.getCapacity(),
                request.getPrice()
        );
    }
}