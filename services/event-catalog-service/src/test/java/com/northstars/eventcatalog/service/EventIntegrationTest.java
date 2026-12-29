package com.northstars.eventcatalog.service;

import com.northstars.eventcatalog.EventCatalogServiceApplication;
import com.northstars.eventcatalog.domain.Event;
import com.northstars.eventcatalog.repository.EventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
@SpringBootTest(classes = EventCatalogServiceApplication.class)
class EventIntegrationTest {

    @Autowired
    private EventService eventService;

    @Autowired
    private EventRepository eventRepository;

    @BeforeEach
    void cleanDb() {
        eventRepository.deleteAll();
    }

    @Test
    void shouldSaveAndRetrieveEventFromDatabase() {
        // GIVEN
        Event event = new Event();
        event.setTitle("Integration Test Event");
        event.setDescription("Testing with embedded Mongo");
        event.setDate(LocalDateTime.now().plusDays(5));

        // WHEN
        Event saved = eventService.createEvent(event, "user-test");

        // THEN
        assertNotNull(saved.getId(), "DB bir id atamalıydı");

        Event found = eventService.getEventById(saved.getId());
        assertEquals("Integration Test Event", found.getTitle());
        assertEquals("user-test", found.getOrganizerId());
    }
}
