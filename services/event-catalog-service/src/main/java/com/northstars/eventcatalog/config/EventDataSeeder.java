package com.northstars.eventcatalog.config;

import com.northstars.eventcatalog.domain.Event;
import com.northstars.eventcatalog.repository.EventRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class EventDataSeeder implements CommandLineRunner {

    private final EventRepository eventRepository;

    public EventDataSeeder(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        // Veritabanı doluysa ekleme yapma
        if (eventRepository.count() > 0) {
            return;
        }

        System.out.println("⏳ Veritabanı boş, etkinlik verileri yükleniyor...");

        List<Event> events = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        // --- KATEGORİ: MÜZİK ---
        events.add(createEvent("Tarkan - Harbiye Açıkhava", "Megastar ile unutulmaz bir yaz akşamı.", "İstanbul", now.plusDays(10), "Müzik", 5000, 1500.0));
        events.add(createEvent("Fazıl Say Piyano Resitali", "Dünyaca ünlü piyanistten klasik eserler.", "Ankara", now.plusDays(15), "Müzik", 1200, 800.0));
        events.add(createEvent("Electronica Festivali", "Sabaha kadar sürecek elektronik müzik şöleni.", "İstanbul", now.plusDays(20), "Müzik", 8000, 600.0));
        events.add(createEvent("Duman Konseri", "Rock müziğin efsane grubu sahnede.", "İzmir", now.plusDays(5), "Müzik", 3000, 450.0));
        events.add(createEvent("Caz ve Şarap Gecesi", "Rahatlatıcı caz müzik eşliğinde tadım.", "Bursa", now.plusDays(8), "Müzik", 150, 1200.0));
        events.add(createEvent("Sertab Erener Senfonik", "Senfoni orkestrası eşliğinde.", "İstanbul", now.plusDays(25), "Müzik", 2500, 900.0));
        events.add(createEvent("90'lar Türkçe Pop Partisi", "Eski günlere dönüş.", "Antalya", now.plusDays(2), "Müzik", 500, 300.0));
        events.add(createEvent("Athena Gökhan", "Ska ve Punk rock enerjisi.", "İstanbul", now.plusDays(30), "Müzik", 4000, 550.0));
        events.add(createEvent("Pazar Sabahı Klasikleri", "Vivaldi ile güne başla.", "Online", now.plusDays(7), "Müzik", 10000, 50.0));
        events.add(createEvent("Alternatif Rock Gecesi", "Genç grupler sahne alıyor.", "Ankara", now.plusDays(12), "Müzik", 300, 200.0));

        // --- KATEGORİ: TİYATRO ---
        events.add(createEvent("Hamlet - Modern Uyarlama", "Shakespeare klasiğine modern bir bakış.", "İstanbul", now.plusDays(3), "Tiyatro", 400, 250.0));
        events.add(createEvent("Zengin Mutfağı", "Şener Şen efsanesi sahnede.", "İstanbul", now.plusDays(40), "Tiyatro", 600, 750.0));
        events.add(createEvent("Cimri", "Moliere'in ölümsüz eseri.", "Bursa", now.plusDays(18), "Tiyatro", 500, 180.0));
        events.add(createEvent("Kel Şarkıcı", "Absürd tiyatronun en iyi örneği.", "İzmir", now.plusDays(22), "Tiyatro", 250, 150.0));
        events.add(createEvent("Alice Müzikali", "Görsel bir şölen.", "İstanbul", now.plusDays(60), "Tiyatro", 2000, 1200.0));
        events.add(createEvent("Tek Kişilik Dev Kadro", "Kahkaha dolu stand-up gösterisi.", "Ankara", now.plusDays(6), "Tiyatro", 700, 350.0));
        events.add(createEvent("Küçük Prens", "Çocuklar ve yetişkinler için.", "Antalya", now.plusDays(9), "Tiyatro", 300, 100.0));
        events.add(createEvent("Kral Lear", "Dramatik bir başyapıt.", "İstanbul", now.plusDays(35), "Tiyatro", 550, 400.0));
        events.add(createEvent("Doğaçlama Tiyatro Ligi", "Seyirci katılımıyla interaktif komedi.", "İzmir", now.plusDays(14), "Tiyatro", 200, 120.0));
        events.add(createEvent("Operadaki Hayalet", "Müzikal tiyatro klasiği.", "İstanbul", now.plusDays(90), "Tiyatro", 1500, 2000.0));

        // --- KATEGORİ: TEKNOLOJİ & EĞİTİM ---
        events.add(createEvent("Java Spring Boot Kampı", "Microservis mimarisine giriş.", "Online", now.plusDays(5), "Teknoloji", 100, 0.0));
        events.add(createEvent("Yapay Zeka Zirvesi 2025", "Geleceğin teknolojileri konuşuluyor.", "İstanbul", now.plusDays(45), "Konferans", 1500, 2500.0));
        events.add(createEvent("React & Frontend Dünyası", "Modern web geliştirme teknikleri.", "Online", now.plusDays(10), "Teknoloji", 200, 50.0));
        events.add(createEvent("Blockchain ve Kripto", "Finansın geleceği.", "İstanbul", now.plusDays(28), "Konferans", 800, 1000.0));
        events.add(createEvent("Fotoğrafçılık Atölyesi", "Temel fotoğrafçılık eğitimi.", "Bursa", now.plusDays(7), "Eğitim", 20, 500.0));
        events.add(createEvent("Seramik Yapımı Atölyesi", "Kendi kupanı kendin yap.", "İzmir", now.plusDays(3), "Sanat", 15, 800.0));
        events.add(createEvent("Mobil Oyun Geliştirme", "Unity ile oyun yapımı.", "Ankara", now.plusDays(30), "Teknoloji", 50, 200.0));
        events.add(createEvent("Siber Güvenlik Zirvesi", "Hackers & Defenders.", "Antalya", now.plusDays(50), "Konferans", 600, 1500.0));
        events.add(createEvent("İtalyan Mutfağı Kursu", "Pizza ve Makarna yapımı.", "İstanbul", now.plusDays(12), "Eğitim", 10, 2500.0));
        events.add(createEvent("Girişimcilik 101", "Start-up nasıl kurulur?", "Online", now.plusDays(2), "Konferans", 5000, 0.0));

        // --- KATEGORİ: SPOR ---
        events.add(createEvent("İstanbul Maratonu", "Kıtalararası koşu deneyimi.", "İstanbul", now.plusDays(120), "Spor", 50000, 300.0));
        events.add(createEvent("Yoga ve Meditasyon Kampı", "Doğayla iç içe huzur.", "Antalya", now.plusDays(25), "Spor", 50, 5000.0));
        events.add(createEvent("Fenerbahçe - Galatasaray", "Heyecan dolu derbi maçı.", "İstanbul", now.plusDays(15), "Spor", 52000, 1000.0));
        events.add(createEvent("Belgrad Ormanı Yürüyüşü", "Hafta sonu temiz hava.", "İstanbul", now.plusDays(4), "Spor", 100, 50.0));
        events.add(createEvent("Kapadokya Balon Turu", "Eşsiz manzarada uçuş.", "Nevşehir", now.plusDays(20), "Spor", 40, 4000.0));
        events.add(createEvent("Crossfit Turnuvası", "Gücünü test et.", "İzmir", now.plusDays(35), "Spor", 200, 150.0));
        events.add(createEvent("Tenis Başlangıç Dersi", "Profesyonel eğitmenlerle.", "Ankara", now.plusDays(8), "Spor", 10, 600.0));
        events.add(createEvent("Yamaç Paraşütü", "Ölüdeniz manzarası.", "Fethiye", now.plusDays(60), "Spor", 20, 2500.0));
        events.add(createEvent("Gece Bisiklet Turu", "Şehri pedallayarak keşfet.", "Bursa", now.plusDays(6), "Spor", 100, 0.0));
        events.add(createEvent("Formula 1 İstanbul GP", "Hız tutkunları için.", "İstanbul", now.plusDays(200), "Spor", 80000, 3000.0));

        // --- KATEGORİ: SANAT & KÜLTÜR ---
        events.add(createEvent("Modern Sanat Sergisi", "Çağdaş sanatçıların eserleri.", "İstanbul", now.plusDays(1), "Sanat", 1000, 100.0));
        events.add(createEvent("Heykel Sempozyumu", "Taşa şekil verenler.", "Bursa", now.plusDays(40), "Sanat", 500, 0.0));
        events.add(createEvent("Bağımsız Filmler Festivali", "Sinema severler buluşuyor.", "Ankara", now.plusDays(18), "Sanat", 300, 120.0));
        events.add(createEvent("Sahaflar Festivali", "Eski kitap kokusu.", "İstanbul", now.plusDays(10), "Sanat", 5000, 0.0));
        events.add(createEvent("Gaziantep Gastronomi", "Yöresel lezzetler.", "Gaziantep", now.plusDays(30), "Sanat", 2000, 200.0));
        events.add(createEvent("Antika Pazarı", "Geçmişten günümüze.", "Ankara", now.plusDays(5), "Sanat", 1000, 0.0));
        events.add(createEvent("Dijital Işık Gösterisi", "Işık ve ses enstalasyonu.", "İstanbul", now.plusDays(22), "Sanat", 400, 300.0));
        events.add(createEvent("Çömlek Festivali", "Toprağın sanata dönüşümü.", "Nevşehir", now.plusDays(55), "Sanat", 1000, 50.0));
        events.add(createEvent("Kahve Festivali", "Dünyadan kahve çekirdekleri.", "İstanbul", now.plusDays(14), "Sanat", 3000, 250.0));
        events.add(createEvent("Edebiyat Söyleşileri", "Ünlü yazarlarla buluşma.", "İzmir", now.plusDays(16), "Sanat", 200, 0.0));

        // Hepsini kaydet
        eventRepository.saveAll(events);
        System.out.println("🚀 Etkinlik verileri başarıyla yüklendi!");
    }

    private Event createEvent(String title, String description, String location, LocalDateTime date, String category, Integer capacity, Double price) {
        Event event = new Event();
        event.setTitle(title);
        event.setDescription(description);
        event.setLocation(location);
        event.setDate(date);
        event.setCategory(category);
        event.setCapacity(capacity);
        event.setPrice(price);
        event.setStatus("PUBLISHED");
        return event;
    }
}