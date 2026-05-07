package com.recepoztrk.freetextsearch.dto;

import com.recepoztrk.freetextsearch.entity.TicketCategory;
import com.recepoztrk.freetextsearch.entity.TicketPriority;
import com.recepoztrk.freetextsearch.entity.TicketStatus;

import java.time.LocalDateTime;

/**
 * Ticket API endpointlerinin dışarı döndürdüğü response DTO'sudur.
 *
 * Bu record, PostgreSQL'de tutulan Ticket entity'sinin API istemcisine
 * kontrollü ve okunabilir bir formatta döndürülmesini sağlar.
 *
 * Projedeki rolü:
 * - Ticket entity'sini doğrudan dış API'ye açmamak
 * - API response formatını veritabanı modelinden ayırmak
 * - Ticket listesini veya tekil ticket bilgisini istemciye döndürmek
 * - Ticket'ın temel alanlarını, kategori/öncelik/durum bilgisini ve zaman bilgilerini taşımak
 *
 * Mimari not:
 * Bu sınıf bir JPA entity değildir. Veritabanı tablosuna doğrudan karşılık gelmez.
 * TicketService içinde Ticket entity'sinden TicketResponse modeline dönüşüm yapılır.
 *
 * Akış:
 * Ticket entity -> TicketService -> TicketResponse -> API response
 */
public record TicketResponse(

        /**
         * Ticket kaydının benzersiz ID değeridir.
         *
         * Bu değer PostgreSQL tarafında otomatik üretilir.
         */
        Long id,

        /**
         * Ticket başlığıdır.
         *
         * Sorunu veya talebi kısa şekilde özetler.
         */
        String title,

        /**
         * Ticket açıklamasıdır.
         *
         * Kullanıcının yaşadığı sorun veya talebin detaylı metnini içerir.
         */
        String description,

        /**
         * Ticket kategorisidir.
         *
         * Örnek:
         * NETWORK, EMAIL, DATABASE, BILLING
         */
        TicketCategory category,

        /**
         * Ticket öncelik seviyesidir.
         *
         * Örnek:
         * LOW, MEDIUM, HIGH, CRITICAL
         */
        TicketPriority priority,

        /**
         * Ticket durum bilgisidir.
         *
         * Örnek:
         * OPEN, IN_PROGRESS, RESOLVED, CLOSED
         */
        TicketStatus status,

        /**
         * Ticket ile ilişkili anahtar kelimeleri veya etiketleri taşır.
         *
         * Bu alan search senaryolarında ilgili kaydın daha kolay bulunmasına yardımcı olur.
         */
        String tags,

        /**
         * Ticket kaydının oluşturulma zamanıdır.
         */
        LocalDateTime createdAt,

        /**
         * Ticket kaydının son güncellenme zamanıdır.
         *
         * Kayıt hiç güncellenmediyse null olabilir.
         */
        LocalDateTime updatedAt
) {
}