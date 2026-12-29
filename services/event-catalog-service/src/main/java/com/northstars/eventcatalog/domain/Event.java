package com.northstars.eventcatalog.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime; // Düzeltme: LocalDate yerine LocalDateTime import edildi.

@Document(collection = "events")
public class Event {

    @Id
    private String id;

    private String title;
    private String description;
    private String category;    // Dokümanda istenen alan
    private String location;
    private LocalDateTime date; // Düzeltme: Tarih ve saat birlikte tutulmalı
    private int capacity;       // Dokümanda istenen alan
    private double price;       // Eklediğin alan (Güzel bir ekleme, ödeme sistemi için gerekli)
    private String organizerId; // Etkinlik organizatörünün ID'si
    private String status;      // DRAFT, PUBLISHED, CANCELED

    // 1. Boş Constructor (Spring Data MongoDB'nin veriyi okuyabilmesi için zorunludur)
    public Event() {
        this.status = "DRAFT"; // Varsayılan durum
    }

    // 2. Dolu Constructor (Yeni kayıt oluştururken işimizi kolaylaştırır)
    public Event(String title, String description, String category, String location, LocalDateTime date, int capacity, double price) {
        this.title = title;
        this.description = description;
        this.category = category;
        this.location = location;
        this.date = date;
        this.capacity = capacity;
        this.price = price;
        this.status = "DRAFT"; // Varsayılan durum
    }

    // 3. Tam Constructor (organizerId ve status dahil)
    public Event(String title, String description, String category, String location, LocalDateTime date, int capacity, double price, String organizerId, String status) {
        this.title = title;
        this.description = description;
        this.category = category;
        this.location = location;
        this.date = date;
        this.capacity = capacity;
        this.price = price;
        this.organizerId = organizerId;
        this.status = status != null ? status : "DRAFT";
    }

    // --- GETTER METOTLARI (Veriyi okumak için) ---

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category; // Yeni eklenen alanın getter'ı
    }

    public String getLocation() {
        return location;
    }

    public LocalDateTime getDate() {
        return date; // Düzeltme: Dönüş tipi LocalDateTime oldu
    }

    public int getCapacity() {
        return capacity; // Yeni eklenen alanın getter'ı
    }

    public double getPrice() {
        return price; // Yeni eklenen alanın getter'ı
    }

    // --- SETTER METOTLARI (Veriyi değiştirmek için) ---

    public void setId(String id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setCategory(String category) {
        this.category = category; // Yeni eklenen alanın setter'ı
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public void setDate(LocalDateTime date) {
        this.date = date; // Parametre tipi LocalDateTime oldu
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity; // Yeni eklenen alanın setter'ı
    }

    public void setPrice(double price) {
        this.price = price; // Yeni eklenen alanın setter'ı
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