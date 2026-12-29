package com.northstars.eventcatalog.exception;

public class EventNotFoundException extends RuntimeException {
    public EventNotFoundException(String id) {
        super("Etkinlik bulunamadı. ID: " + id);
    }
}