package com.northstars.eventcatalog.service;

import com.northstars.eventcatalog.domain.Event;
import com.northstars.eventcatalog.exception.EventNotFoundException;
import com.northstars.eventcatalog.exception.UnauthorizedException;
import com.northstars.eventcatalog.repository.EventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private EventRepository eventRepository;

    @InjectMocks
    private EventService eventService;

    private Event updatedEvent;

    @BeforeEach
    void setUp() {
        updatedEvent = new Event();
        updatedEvent.setTitle("Updated Title");
        updatedEvent.setDescription("Updated Description");
        updatedEvent.setLocation("Istanbul");
        updatedEvent.setCategory("Tech");
        updatedEvent.setCapacity(150);
        updatedEvent.setPrice(199.0);
        updatedEvent.setDate(LocalDateTime.now().plusDays(3));
        // status testlerinde gerektiğinde set edilecek
    }

    // -------------------------
    // CREATE
    // -------------------------

    @Test
    void shouldCreateEventSuccessfully() {
        Event event = new Event();
        event.setTitle("Java Workshop");
        String userId = "user-123";

        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Event created = eventService.createEvent(event, userId);

        assertNotNull(created);
        assertEquals(userId, created.getOrganizerId());
        verify(eventRepository).save(any(Event.class));
    }

    // -------------------------
    // GET BY ID
    // -------------------------

    @Test
    void shouldGetEventById() {
        String eventId = "event-1";
        Event mockEvent = new Event();
        mockEvent.setId(eventId);

        when(eventRepository.findById(eventId)).thenReturn(Optional.of(mockEvent));

        Event found = eventService.getEventById(eventId);

        assertNotNull(found);
        assertEquals(eventId, found.getId());
        verify(eventRepository).findById(eventId);
    }

    @Test
    void shouldThrowExceptionWhenEventNotFound() {
        String eventId = "olmayan-id";
        when(eventRepository.findById(eventId)).thenReturn(Optional.empty());

        assertThrows(EventNotFoundException.class, () -> eventService.getEventById(eventId));
        verify(eventRepository).findById(eventId);
    }

    // -------------------------
    // UPDATE (AUTH + STATUS RULE)
    // -------------------------

    @Test
    void shouldThrowUnauthorizedExceptionWhenUserIsNotOwnerAndNotAdmin() {
        String eventId = "event-1";
        String ownerId = "gercek-sahibi";
        String hackerId = "kotu-niyetli-kisi";

        Event existingEvent = new Event();
        existingEvent.setId(eventId);
        existingEvent.setOrganizerId(ownerId);

        when(eventRepository.findById(eventId)).thenReturn(Optional.of(existingEvent));

        assertThrows(UnauthorizedException.class, () ->
                eventService.updateEvent(eventId, new Event(), hackerId, false)
        );

        verify(eventRepository).findById(eventId);
        verify(eventRepository, never()).save(any(Event.class));
    }

    @Test
    void shouldAllowAdminToUpdateAnyEvent() {
        String eventId = "event-1";
        String ownerId = "normal-user";
        String adminId = "admin-user";

        Event existingEvent = new Event();
        existingEvent.setId(eventId);
        existingEvent.setOrganizerId(ownerId);

        when(eventRepository.findById(eventId)).thenReturn(Optional.of(existingEvent));
        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Event updated = eventService.updateEvent(eventId, new Event(), adminId, true);

        assertNotNull(updated);
        verify(eventRepository).findById(eventId);
        verify(eventRepository).save(any(Event.class));
    }

    @Test
    void shouldUpdateStatusWhenProvided() {
        String eventId = "event-1";
        Event existingEvent = new Event();
        existingEvent.setId(eventId);
        existingEvent.setOrganizerId("owner-id");
        existingEvent.setStatus("DRAFT");

        updatedEvent.setStatus("PUBLISHED");

        when(eventRepository.findById(eventId)).thenReturn(Optional.of(existingEvent));
        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Event result = eventService.updateEvent(eventId, updatedEvent, "owner-id", false);

        assertEquals("PUBLISHED", result.getStatus());
        verify(eventRepository).save(any(Event.class));
    }

    @Test
    void shouldKeepExistingStatusWhenUpdatedStatusIsNull() {
        String eventId = "event-2";
        Event existingEvent = new Event();
        existingEvent.setId(eventId);
        existingEvent.setOrganizerId("owner-id");
        existingEvent.setStatus("PUBLISHED");

        updatedEvent.setStatus(null);

        when(eventRepository.findById(eventId)).thenReturn(Optional.of(existingEvent));
        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Event result = eventService.updateEvent(eventId, updatedEvent, "owner-id", false);

        assertEquals("PUBLISHED", result.getStatus());
        verify(eventRepository).save(any(Event.class));
    }

    // -------------------------
    // DELETE (OWNER / ADMIN / UNAUTHORIZED)
    // -------------------------

    @Test
    void shouldDeleteEventWhenOwner() {
        String eventId = "event-1";
        String ownerId = "owner";

        Event existingEvent = new Event();
        existingEvent.setId(eventId);
        existingEvent.setOrganizerId(ownerId);

        when(eventRepository.findById(eventId)).thenReturn(Optional.of(existingEvent));

        eventService.deleteEventById(eventId, ownerId, false);

        verify(eventRepository).findById(eventId);
        verify(eventRepository).deleteById(eventId);
    }

    @Test
    void shouldAllowAdminToDeleteAnyEvent() {
        String eventId = "event-1";
        String ownerId = "owner";

        Event existingEvent = new Event();
        existingEvent.setId(eventId);
        existingEvent.setOrganizerId(ownerId);

        when(eventRepository.findById(eventId)).thenReturn(Optional.of(existingEvent));

        eventService.deleteEventById(eventId, "admin", true);

        verify(eventRepository).findById(eventId);
        verify(eventRepository).deleteById(eventId);
    }

    @Test
    void shouldThrowUnauthorizedWhenDeletingWithoutPermission() {
        String eventId = "event-1";
        String ownerId = "owner";
        String otherUser = "other";

        Event existingEvent = new Event();
        existingEvent.setId(eventId);
        existingEvent.setOrganizerId(ownerId);

        when(eventRepository.findById(eventId)).thenReturn(Optional.of(existingEvent));

        assertThrows(UnauthorizedException.class,
                () -> eventService.deleteEventById(eventId, otherUser, false)
        );

        verify(eventRepository).findById(eventId);
        verify(eventRepository, never()).deleteById(any());
    }

    // -------------------------
    // SEARCH (4 BRANCHES)
    // -------------------------

    @Test
    void shouldUseCategoryAndLocationWhenBothProvided() {
        Pageable pageable = Pageable.unpaged();
        Page<Event> page = new PageImpl<>(List.of());

        when(eventRepository.findByCategoryAndLocation("Tech", "Istanbul", pageable))
                .thenReturn(page);

        Page<Event> result = eventService.searchEvents("Tech", "Istanbul", pageable);

        assertSame(page, result);
        verify(eventRepository).findByCategoryAndLocation("Tech", "Istanbul", pageable);
    }

    @Test
    void shouldUseCategoryWhenOnlyCategoryProvided() {
        Pageable pageable = Pageable.unpaged();
        Page<Event> page = new PageImpl<>(List.of());

        when(eventRepository.findByCategory("Tech", pageable))
                .thenReturn(page);

        Page<Event> result = eventService.searchEvents("Tech", null, pageable);

        assertSame(page, result);
        verify(eventRepository).findByCategory("Tech", pageable);
    }

    @Test
    void shouldUseLocationWhenOnlyLocationProvided() {
        Pageable pageable = Pageable.unpaged();
        Page<Event> page = new PageImpl<>(List.of());

        when(eventRepository.findByLocation("Istanbul", pageable))
                .thenReturn(page);

        Page<Event> result = eventService.searchEvents(null, "Istanbul", pageable);

        assertSame(page, result);
        verify(eventRepository).findByLocation("Istanbul", pageable);
    }

    @Test
    void shouldReturnAllEventsWhenNoFilterProvided() {
        Pageable pageable = Pageable.unpaged();
        Page<Event> page = new PageImpl<>(List.of());

        when(eventRepository.findAll(pageable))
                .thenReturn(page);

        Page<Event> result = eventService.searchEvents(null, null, pageable);

        assertSame(page, result);
        verify(eventRepository).findAll(pageable);
    }

    // -------------------------
    // NEW FILTERS
    // -------------------------

    @Test
    void shouldSearchByPriceRange() {
        Pageable pageable = Pageable.unpaged();
        Page<Event> page = new PageImpl<>(List.of());

        when(eventRepository.findByPriceBetween(50.0, 150.0, pageable))
                .thenReturn(page);

        Page<Event> result = eventService.searchByPriceRange(50.0, 150.0, pageable);

        assertSame(page, result);
        verify(eventRepository).findByPriceBetween(50.0, 150.0, pageable);
    }

    @Test
    void shouldSearchByKeyword() {
        Pageable pageable = Pageable.unpaged();
        Page<Event> page = new PageImpl<>(List.of());

        when(eventRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                "java", "java", pageable
        )).thenReturn(page);

        Page<Event> result = eventService.searchByKeyword("java", pageable);

        assertSame(page, result);
        verify(eventRepository).findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                "java", "java", pageable
        );
    }

    // -------------------------
    // STATUS MANAGEMENT
    // -------------------------

    @Test
    void shouldPublishEvent() {
        String eventId = "event-1";
        Event existingEvent = new Event();
        existingEvent.setId(eventId);
        existingEvent.setStatus("DRAFT");

        when(eventRepository.findById(eventId)).thenReturn(Optional.of(existingEvent));
        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Event published = eventService.publishEvent(eventId);

        assertEquals("PUBLISHED", published.getStatus());
        verify(eventRepository).findById(eventId);
        verify(eventRepository).save(existingEvent);
    }

    @Test
    void shouldCancelEvent() {
        String eventId = "event-1";
        Event existingEvent = new Event();
        existingEvent.setId(eventId);
        existingEvent.setStatus("PUBLISHED");

        when(eventRepository.findById(eventId)).thenReturn(Optional.of(existingEvent));
        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Event canceled = eventService.cancelEvent(eventId);

        assertEquals("CANCELED", canceled.getStatus());
        verify(eventRepository).findById(eventId);
        verify(eventRepository).save(existingEvent);
    }

    // -------------------------
    // CAPACITY MANAGEMENT
    // -------------------------

    @Test
    void shouldDecrementCapacityWhenGreaterThanZero() {
        String eventId = "event-1";
        Event event = new Event();
        event.setId(eventId);
        event.setCapacity(2);

        when(eventRepository.findById(eventId)).thenReturn(Optional.of(event));
        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Event updated = eventService.decrementCapacity(eventId);

        assertEquals(1, updated.getCapacity());
        verify(eventRepository).findById(eventId);
        verify(eventRepository).save(event);
    }

    @Test
    void shouldNotDecrementCapacityWhenZero() {
        String eventId = "event-1";
        Event event = new Event();
        event.setId(eventId);
        event.setCapacity(0);

        when(eventRepository.findById(eventId)).thenReturn(Optional.of(event));

        Event updated = eventService.decrementCapacity(eventId);

        assertEquals(0, updated.getCapacity());
        verify(eventRepository).findById(eventId);
        verify(eventRepository, never()).save(any(Event.class));
    }

    @Test
    void shouldIncrementCapacity() {
        String eventId = "event-1";
        Event event = new Event();
        event.setId(eventId);
        event.setCapacity(5);

        when(eventRepository.findById(eventId)).thenReturn(Optional.of(event));
        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Event updated = eventService.incrementCapacity(eventId);

        assertEquals(6, updated.getCapacity());
        verify(eventRepository).findById(eventId);
        verify(eventRepository).save(event);
    }
}
