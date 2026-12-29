package com.northstars.eventcatalog.dto;

import jakarta.validation.constraints.*; // Doğrulama anotasyonları buradan geliyor
import java.time.LocalDateTime;

public class EventRequest {

    // @NotBlank: Boş ("") veya null olamaz, sadece boşluk ("   ") olamaz.
    @NotBlank(message = "Etkinlik başlığı boş olamaz.")
    private String title;

    @NotBlank(message = "Açıklama boş olamaz.")
    private String description;

    @NotBlank(message = "Lokasyon bilgisi zorunludur.")
    private String location;

    // @NotNull: Tarih nesnesi null olamaz.
    // @Future: Tarih bugünden ileri bir tarih olmalıdır. (Geçmişe etkinlik eklenemez)
    @NotNull(message = "Tarih boş olamaz.")
    @Future(message = "Etkinlik tarihi gelecekte olmalıdır.")
    private LocalDateTime date;

    @NotBlank(message = "Kategori seçilmelidir.")
    private String category;

    // @Min(1): Kapasite en az 1 olmalıdır.
    @Min(value = 1, message = "Kapasite en az 1 olmalıdır.")
    private int capacity;

    // @Min(0): Fiyat negatif olamaz (0 olabilir, ücretsiz etkinlikler için).
    @Min(value = 0, message = "Fiyat negatif olamaz.")
    private double price;

    // --- CONSTRUCTORS (Aynı kalıyor) ---
    public EventRequest() {
    }

    public EventRequest(String title, String description, String location, LocalDateTime date, String category, int capacity, double price) {
        this.title = title;
        this.description = description;
        this.location = location;
        this.date = date;
        this.category = category;
        this.capacity = capacity;
        this.price = price;
    }

    // --- GETTER & SETTER (Aynı kalıyor) ---
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
}