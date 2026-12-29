package com.northstars.eventcatalog.dto;

import java.time.LocalDateTime; // Düzeltme: LocalDate yerine LocalDateTime

public class EventResponse {

    // --- MEVCUT ALANLAR ---
    private String id;
    private String title;
    private String description;
    private String location;
    private LocalDateTime date; // TİP GÜNCELLENDİ: Tarih + Saat

    // --- YENİ EKLENEN ALANLAR (Sistem Tasarımına Uygun) ---
    private String category;    // Kategori bilgisi artık dönülecek
    private int capacity;       // Kalan kontenjan vs. için önemli
    private double price;       // Fiyat bilgisi
    private String organizerId; // Organizatör ID'si
    private String status;      // DRAFT, PUBLISHED, CANCELED

    // 1. Boş Constructor
    public EventResponse() {
    }

    // 2. Dolu Constructor (Tüm alanları kapsayacak şekilde güncellendi)
    public EventResponse(String id, String title, String description, String category, String location, LocalDateTime date, int capacity, double price) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.category = category;
        this.location = location;
        this.date = date;
        this.capacity = capacity;
        this.price = price;
    }

    // 3. Tam Constructor (organizerId ve status dahil)
    public EventResponse(String id, String title, String description, String category, String location, LocalDateTime date, int capacity, double price, String organizerId, String status) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.category = category;
        this.location = location;
        this.date = date;
        this.capacity = capacity;
        this.price = price;
        this.organizerId = organizerId;
        this.status = status;
    }

    // --- GETTER VE SETTER METOTLARI ---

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

    public String getCategory() { // Yeni Getter
        return category;
    }
    public void setCategory(String category) { // Yeni Setter
        this.category = category;
    }

    public String getLocation() {
        return location;
    }
    public void setLocation(String location) {
        this.location = location;
    }

    public LocalDateTime getDate() { // Tipi LocalDateTime oldu
        return date;
    }
    public void setDate(LocalDateTime date) { // Tipi LocalDateTime oldu
        this.date = date;
    }

    public int getCapacity() { // Yeni Getter
        return capacity;
    }
    public void setCapacity(int capacity) { // Yeni Setter
        this.capacity = capacity;
    }

    public double getPrice() { // Yeni Getter
        return price;
    }
    public void setPrice(double price) { // Yeni Setter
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
}