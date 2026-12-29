package com.northstars.booking.dto;

import java.time.LocalDateTime;

/**
 * DTO for receiving event data from Event Catalog Service
 */
public class EventResponse {

    private String id;
    private String title;
    private String description;
    private String category;
    private String location;
    private LocalDateTime date;
    private int capacity;
    private double price;
    private String organizerId;
    private String status;
    
    // Availability fields (set by booking-service when needed)
    // These fields are optional and only populated for availability endpoint
    private Long confirmedBookings;  // Onaylanmış rezervasyon sayısı (null if not set)
    private Long availableSeats;  // Kalan koltuk sayısı (null if not set)
    private Boolean soldOut;  // Etkinlik tamamen satıldı mı? (null if not set)
    private Boolean lowAvailability;  // Son birkaç koltuk kaldı mı? (null if not set)

    // Default constructor
    public EventResponse() {
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getOrganizerId() {
        return organizerId;
    }

    public void setOrganizerId(String organizerId) {
        this.organizerId = organizerId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    // Availability getters and setters
    public Long getConfirmedBookings() {
        return confirmedBookings;
    }

    public void setConfirmedBookings(Long confirmedBookings) {
        this.confirmedBookings = confirmedBookings;
    }

    public Long getAvailableSeats() {
        return availableSeats;
    }

    public void setAvailableSeats(Long availableSeats) {
        this.availableSeats = availableSeats;
    }

    public Boolean getSoldOut() {
        return soldOut;
    }

    public void setSoldOut(Boolean soldOut) {
        this.soldOut = soldOut;
    }

    public Boolean getLowAvailability() {
        return lowAvailability;
    }

    public void setLowAvailability(Boolean lowAvailability) {
        this.lowAvailability = lowAvailability;
    }
}
