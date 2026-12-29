package com.northstars.eventcatalog;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient; // <-- 1. BU IMPORT EKLENDİ

@SpringBootApplication
@EnableDiscoveryClient
public class EventCatalogServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(EventCatalogServiceApplication.class, args);
    }
}