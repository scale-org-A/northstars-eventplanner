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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private EventCatalogServiceClient eventCatalogClient;

    @Mock
    private PaymentServiceClient paymentServiceClient;

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @InjectMocks
    private BookingService bookingService;

    private UUID userId;
    private UUID bookingId;
    private String eventId;
    private BookingRequest bookingRequest;
    private EventResponse eventResponse;
    private Booking booking;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        bookingId = UUID.randomUUID();
        eventId = "evt-001";

        // Set test configuration values
        ReflectionTestUtils.setField(bookingService, "seatHoldTtlMinutes", 10);
        ReflectionTestUtils.setField(bookingService, "capacityCheckEnabled", true);

        // Setup Redis mock
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        // Setup test data
        bookingRequest = new BookingRequest(eventId, userId);
        eventResponse = new EventResponse();
        eventResponse.setId(eventId);
        eventResponse.setTitle("Test Event");
        eventResponse.setStatus("PUBLISHED");
        eventResponse.setCapacity(100);

        booking = new Booking(userId, eventId);
        booking.setId(bookingId);
        booking.setStatus("PENDING");
    }

    @Test
    void testCreateBooking_Success() {
        // Given
        when(eventCatalogClient.getEventById(eventId)).thenReturn(eventResponse);
        when(bookingRepository.existsByUserIdAndEventIdAndStatusNot(userId, eventId, "CANCELED")).thenReturn(false);
        when(bookingRepository.countByEventIdAndStatus(eventId, "CONFIRMED")).thenReturn(0L);
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);

        // When
        BookingResponse response = bookingService.createBooking(bookingRequest);

        // Then
        assertNotNull(response);
        assertEquals(bookingId, response.getId());
        assertEquals(userId, response.getUserId());
        assertEquals(eventId, response.getEventId());
        assertEquals("PENDING", response.getStatus());

        // Verify interactions
        verify(eventCatalogClient).getEventById(eventId);
        verify(bookingRepository).existsByUserIdAndEventIdAndStatusNot(userId, eventId, "CANCELED");
        verify(bookingRepository).countByEventIdAndStatus(eventId, "CONFIRMED");
        verify(bookingRepository).save(any(Booking.class));
        verify(valueOperations).set(anyString(), eq("1"), any());
    }

    @Test
    void testCreateBooking_EventNotFound() {
        // Given
        when(eventCatalogClient.getEventById(eventId)).thenReturn(null);

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            bookingService.createBooking(bookingRequest);
        });

        assertTrue(exception.getMessage().contains("Event not found"));
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void testCreateBooking_EventNotPublished() {
        // Given
        eventResponse.setStatus("DRAFT");
        when(eventCatalogClient.getEventById(eventId)).thenReturn(eventResponse);

        // When & Then
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            bookingService.createBooking(bookingRequest);
        });

        assertTrue(exception.getMessage().contains("not published"));
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void testCreateBooking_CapacityExceeded() {
        // Given
        eventResponse.setCapacity(0);
        when(eventCatalogClient.getEventById(eventId)).thenReturn(eventResponse);

        // When & Then
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            bookingService.createBooking(bookingRequest);
        });

        assertTrue(exception.getMessage().contains("full capacity"));
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void testCreateBooking_DuplicateBooking() {
        // Given
        when(eventCatalogClient.getEventById(eventId)).thenReturn(eventResponse);
        when(bookingRepository.existsByUserIdAndEventIdAndStatusNot(userId, eventId, "CANCELED")).thenReturn(true);

        // When & Then
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            bookingService.createBooking(bookingRequest);
        });

        assertTrue(exception.getMessage().contains("already has an active booking"));
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void testCreateBooking_CapacityReached() {
        // Given
        when(eventCatalogClient.getEventById(eventId)).thenReturn(eventResponse);
        when(bookingRepository.existsByUserIdAndEventIdAndStatusNot(userId, eventId, "CANCELED")).thenReturn(false);
        when(bookingRepository.countByEventIdAndStatus(eventId, "CONFIRMED")).thenReturn(100L);

        // When & Then
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            bookingService.createBooking(bookingRequest);
        });

        assertTrue(exception.getMessage().contains("capacity reached"));
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void testGetBookingById_Success() {
        // Given
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));

        // When
        Optional<BookingResponse> response = bookingService.getBookingById(bookingId);

        // Then
        assertTrue(response.isPresent());
        assertEquals(bookingId, response.get().getId());
        verify(bookingRepository).findById(bookingId);
    }

    @Test
    void testGetBookingById_NotFound() {
        // Given
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.empty());

        // When
        Optional<BookingResponse> response = bookingService.getBookingById(bookingId);

        // Then
        assertFalse(response.isPresent());
        verify(bookingRepository).findById(bookingId);
    }

    @Test
    void testGetBookingsByUserId_Success() {
        // Given
        Booking booking2 = new Booking(userId, "evt-002");
        booking2.setId(UUID.randomUUID());
        when(bookingRepository.findByUserId(userId)).thenReturn(List.of(booking, booking2));

        // When
        List<BookingResponse> responses = bookingService.getBookingsByUserId(userId);

        // Then
        assertEquals(2, responses.size());
        verify(bookingRepository).findByUserId(userId);
    }

    @Test
    void testConfirmBooking_Success() {
        // Given
        UUID paymentId = UUID.randomUUID();
        booking.setPaymentId(paymentId);
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));

        PaymentResponse paymentResponse = new PaymentResponse();
        paymentResponse.setId(paymentId);
        paymentResponse.setStatus("SUCCEEDED");
        when(paymentServiceClient.getPaymentById(paymentId)).thenReturn(paymentResponse);
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);

        // When
        Optional<BookingResponse> response = bookingService.confirmBooking(bookingId);

        // Then
        assertTrue(response.isPresent());
        assertEquals("CONFIRMED", response.get().getStatus());
        verify(paymentServiceClient).getPaymentById(paymentId);
        verify(eventCatalogClient).decrementCapacity(eventId);
        verify(redisTemplate).delete(anyString());
        verify(bookingRepository).save(any(Booking.class));
    }

    @Test
    void testConfirmBooking_NotFound() {
        // Given
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.empty());

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            bookingService.confirmBooking(bookingId);
        });

        assertTrue(exception.getMessage().contains("Booking not found"));
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void testConfirmBooking_NotPending() {
        // Given
        booking.setStatus("CONFIRMED");
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));

        // When & Then
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            bookingService.confirmBooking(bookingId);
        });

        assertTrue(exception.getMessage().contains("Cannot confirm booking"));
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void testConfirmBooking_PaymentNotSucceeded() {
        // Given
        UUID paymentId = UUID.randomUUID();
        booking.setPaymentId(paymentId);
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));

        PaymentResponse paymentResponse = new PaymentResponse();
        paymentResponse.setId(paymentId);
        paymentResponse.setStatus("FAILED");
        when(paymentServiceClient.getPaymentById(paymentId)).thenReturn(paymentResponse);

        // When & Then
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            bookingService.confirmBooking(bookingId);
        });

        assertTrue(exception.getMessage().contains("Payment not successful"));
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void testCancelBooking_Success() {
        // Given
        booking.setStatus("CONFIRMED");
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);

        // When
        Optional<BookingResponse> response = bookingService.cancelBooking(bookingId);

        // Then
        assertTrue(response.isPresent());
        assertEquals("CANCELED", response.get().getStatus());
        verify(eventCatalogClient).incrementCapacity(eventId);
        verify(redisTemplate).delete(anyString());
        verify(bookingRepository).save(any(Booking.class));
    }

    @Test
    void testCancelBooking_NotFound() {
        // Given
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.empty());

        // When
        Optional<BookingResponse> response = bookingService.cancelBooking(bookingId);

        // Then
        assertFalse(response.isPresent());
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void testCancelBooking_AlreadyCanceled() {
        // Given
        booking.setStatus("CANCELED");
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));

        // When
        Optional<BookingResponse> response = bookingService.cancelBooking(bookingId);

        // Then
        assertFalse(response.isPresent());
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void testHandlePaymentCallback_Success() {
        // Given
        UUID paymentId = UUID.randomUUID();
        PaymentCallbackRequest callback = new PaymentCallbackRequest(paymentId, "SUCCEEDED");
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);

        // When
        bookingService.handlePaymentCallback(bookingId, callback);

        // Then
        verify(bookingRepository).findById(bookingId);
        verify(eventCatalogClient).decrementCapacity(eventId);
        verify(redisTemplate).delete(anyString());
        verify(bookingRepository).save(any(Booking.class));
    }

    @Test
    void testHandlePaymentCallback_PaymentFailed() {
        // Given
        UUID paymentId = UUID.randomUUID();
        PaymentCallbackRequest callback = new PaymentCallbackRequest(paymentId, "FAILED");
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);

        // When
        bookingService.handlePaymentCallback(bookingId, callback);

        // Then
        verify(bookingRepository).findById(bookingId);
        verify(eventCatalogClient, never()).decrementCapacity(anyString());
        verify(bookingRepository).save(any(Booking.class));
    }

    @Test
    void testCreateBooking_InvalidRequest() {
        // Given
        BookingRequest invalidRequest = new BookingRequest(null, null);

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            bookingService.createBooking(invalidRequest);
        });

        assertTrue(exception.getMessage().contains("userId and eventId must be provided"));
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void testGetEventAvailability_Success() {
        // Given
        String eventId = "evt-001";
        EventResponse event = new EventResponse();
        event.setId(eventId);
        event.setCapacity(100);
        
        when(eventCatalogClient.getEventById(eventId)).thenReturn(event);
        when(bookingRepository.countByEventIdAndStatus(eventId, "CONFIRMED")).thenReturn(75L);

        // When
        EventResponse response = bookingService.getEventAvailability(eventId);

        // Then
        assertNotNull(response);
        assertEquals(eventId, response.getId());
        assertEquals(100, response.getCapacity());
        assertEquals(75L, response.getConfirmedBookings());
        assertEquals(25L, response.getAvailableSeats());
        assertFalse(response.getSoldOut());
        assertFalse(response.getLowAvailability());
        
        verify(eventCatalogClient).getEventById(eventId);
        verify(bookingRepository).countByEventIdAndStatus(eventId, "CONFIRMED");
    }

    @Test
    void testGetEventAvailability_SoldOut() {
        // Given
        String eventId = "evt-002";
        EventResponse event = new EventResponse();
        event.setId(eventId);
        event.setCapacity(50);
        
        when(eventCatalogClient.getEventById(eventId)).thenReturn(event);
        when(bookingRepository.countByEventIdAndStatus(eventId, "CONFIRMED")).thenReturn(50L);

        // When
        EventResponse response = bookingService.getEventAvailability(eventId);

        // Then
        assertNotNull(response);
        assertEquals(eventId, response.getId());
        assertEquals(50, response.getCapacity());
        assertEquals(50L, response.getConfirmedBookings());
        assertEquals(0L, response.getAvailableSeats());
        assertTrue(response.getSoldOut());
        assertFalse(response.getLowAvailability());
    }

    @Test
    void testGetEventAvailability_LowAvailability() {
        // Given
        String eventId = "evt-003";
        EventResponse event = new EventResponse();
        event.setId(eventId);
        event.setCapacity(100);
        
        when(eventCatalogClient.getEventById(eventId)).thenReturn(event);
        when(bookingRepository.countByEventIdAndStatus(eventId, "CONFIRMED")).thenReturn(96L);

        // When
        EventResponse response = bookingService.getEventAvailability(eventId);

        // Then
        assertNotNull(response);
        assertEquals(eventId, response.getId());
        assertEquals(100, response.getCapacity());
        assertEquals(96L, response.getConfirmedBookings());
        assertEquals(4L, response.getAvailableSeats());
        assertFalse(response.getSoldOut());
        assertTrue(response.getLowAvailability());
    }

    @Test
    void testGetEventAvailability_EventNotFound() {
        // Given
        String eventId = "evt-999";
        
        when(eventCatalogClient.getEventById(eventId)).thenReturn(null);

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            bookingService.getEventAvailability(eventId);
        });

        assertTrue(exception.getMessage().contains("Event not found"));
        verify(eventCatalogClient).getEventById(eventId);
        verify(bookingRepository, never()).countByEventIdAndStatus(anyString(), anyString());
    }
}

