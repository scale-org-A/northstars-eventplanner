package com.northstars.booking.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.northstars.booking.dto.BookingRequest;
import com.northstars.booking.dto.BookingResponse;
import com.northstars.booking.dto.PaymentCallbackRequest;
import com.northstars.booking.service.BookingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookingController.class)
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookingService bookingService;

    @Autowired
    private ObjectMapper objectMapper;

    private UUID userId;
    private UUID bookingId;
    private String eventId;

    @org.junit.jupiter.api.BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        bookingId = UUID.randomUUID();
        eventId = "evt-001";
    }

    @Test
    void testPing() throws Exception {
        mockMvc.perform(get("/bookings/ping"))
                .andExpect(status().isOk())
                .andExpect(content().string("booking-ok"));
    }

    @Test
    void testCreateBooking_Success() throws Exception {
        // Given
        BookingRequest request = new BookingRequest(eventId, userId);
        BookingResponse response = new BookingResponse(
                bookingId, userId, eventId, "PENDING", null, LocalDateTime.now()
        );

        when(bookingService.createBooking(any(BookingRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(bookingId.toString()))
                .andExpect(jsonPath("$.eventId").value(eventId))
                .andExpect(jsonPath("$.userId").value(userId.toString()))
                .andExpect(jsonPath("$.status").value("PENDING"));

        verify(bookingService).createBooking(any(BookingRequest.class));
    }

    @Test
    void testCreateBooking_InvalidRequest() throws Exception {
        // Given
        BookingRequest invalidRequest = new BookingRequest(null, null);

        when(bookingService.createBooking(any(BookingRequest.class)))
                .thenThrow(new IllegalArgumentException("userId and eventId must be provided"));

        // When & Then
        mockMvc.perform(post("/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verify(bookingService).createBooking(any(BookingRequest.class));
    }

    @Test
    void testGetBookingById_Success() throws Exception {
        // Given
        BookingResponse response = new BookingResponse(
                bookingId, userId, eventId, "PENDING", null, LocalDateTime.now()
        );

        when(bookingService.getBookingById(bookingId)).thenReturn(Optional.of(response));

        // When & Then
        mockMvc.perform(get("/bookings/{id}", bookingId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(bookingId.toString()))
                .andExpect(jsonPath("$.eventId").value(eventId))
                .andExpect(jsonPath("$.status").value("PENDING"));

        verify(bookingService).getBookingById(bookingId);
    }

    @Test
    void testGetBookingById_NotFound() throws Exception {
        // Given
        when(bookingService.getBookingById(bookingId)).thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(get("/bookings/{id}", bookingId))
                .andExpect(status().isNotFound());

        verify(bookingService).getBookingById(bookingId);
    }

    @Test
    void testGetBookingsByUser_Success() throws Exception {
        // Given
        BookingResponse response1 = new BookingResponse(
                bookingId, userId, eventId, "PENDING", null, LocalDateTime.now()
        );
        BookingResponse response2 = new BookingResponse(
                UUID.randomUUID(), userId, "evt-002", "CONFIRMED", UUID.randomUUID(), LocalDateTime.now()
        );

        when(bookingService.getBookingsByUserId(userId)).thenReturn(List.of(response1, response2));

        // When & Then
        mockMvc.perform(get("/bookings")
                        .param("userId", userId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(bookingId.toString()))
                .andExpect(jsonPath("$[1].eventId").value("evt-002"));

        verify(bookingService).getBookingsByUserId(userId);
    }

    @Test
    void testConfirmBooking_Success() throws Exception {
        // Given
        BookingResponse response = new BookingResponse(
                bookingId, userId, eventId, "CONFIRMED", UUID.randomUUID(), LocalDateTime.now()
        );

        when(bookingService.confirmBooking(bookingId)).thenReturn(Optional.of(response));

        // When & Then
        mockMvc.perform(post("/bookings/{id}/confirm", bookingId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(bookingId.toString()))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));

        verify(bookingService).confirmBooking(bookingId);
    }

    @Test
    void testConfirmBooking_NotFound() throws Exception {
        // Given
        when(bookingService.confirmBooking(bookingId)).thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(post("/bookings/{id}/confirm", bookingId))
                .andExpect(status().isBadRequest());

        verify(bookingService).confirmBooking(bookingId);
    }

    @Test
    void testCancelBooking_Success() throws Exception {
        // Given
        BookingResponse response = new BookingResponse(
                bookingId, userId, eventId, "CANCELED", null, LocalDateTime.now()
        );

        when(bookingService.cancelBooking(bookingId)).thenReturn(Optional.of(response));

        // When & Then
        mockMvc.perform(post("/bookings/{id}/cancel", bookingId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(bookingId.toString()))
                .andExpect(jsonPath("$.status").value("CANCELED"));

        verify(bookingService).cancelBooking(bookingId);
    }

    @Test
    void testCancelBooking_NotFound() throws Exception {
        // Given
        when(bookingService.cancelBooking(bookingId)).thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(post("/bookings/{id}/cancel", bookingId))
                .andExpect(status().isNotFound());

        verify(bookingService).cancelBooking(bookingId);
    }

    @Test
    void testPaymentCallback_Success() throws Exception {
        // Given
        UUID paymentId = UUID.randomUUID();
        PaymentCallbackRequest callback = new PaymentCallbackRequest(paymentId, "SUCCEEDED");

        doNothing().when(bookingService).handlePaymentCallback(eq(bookingId), any(PaymentCallbackRequest.class));

        // When & Then
        mockMvc.perform(post("/bookings/internal/{bookingId}/payment-callback", bookingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(callback)))
                .andExpect(status().isOk());

        verify(bookingService).handlePaymentCallback(eq(bookingId), any(PaymentCallbackRequest.class));
    }

    @Test
    void testCreateBooking_ValidationError() throws Exception {
        // Given - Missing required fields
        String invalidJson = "{}";

        // When & Then
        mockMvc.perform(post("/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }
}

