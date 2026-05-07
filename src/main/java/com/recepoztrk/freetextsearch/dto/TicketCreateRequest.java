package com.recepoztrk.freetextsearch.dto;

import com.recepoztrk.freetextsearch.entity.TicketCategory;
import com.recepoztrk.freetextsearch.entity.TicketPriority;
import com.recepoztrk.freetextsearch.entity.TicketStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Yeni ticket oluşturma isteğini temsil eden request DTO'sudur.
 *
 * Bu record, POST /api/tickets endpointine gelen request body'sini karşılar.
 * Kullanıcı veya API istemcisi yeni bir destek talebi/ticket oluşturmak istediğinde
 * title, description, category, priority, status ve tags bilgilerini bu model üzerinden gönderir.
 *
 * Projedeki rolü:
 * - API dışından gelen ticket oluşturma verisini taşımak
 * - Ticket entity'sini doğrudan dış API'ye açmamak
 * - Validation kurallarıyla eksik veya hatalı requestleri engellemek
 * - TicketService içinde Ticket entity'sine dönüştürülmek
 *
 * Mimari not:
 * Bu sınıf bir JPA entity değildir ve doğrudan veritabanı tablosuna karşılık gelmez.
 * Dış dünyadan gelen request modeli ile içeride kullanılan database entity modeli
 * bilinçli olarak ayrılmıştır.
 *
 * Akış:
 * TicketCreateRequest -> TicketService -> Ticket entity -> TicketRepository -> PostgreSQL
 */
public record TicketCreateRequest(

        /**
         * Ticket başlığıdır.
         *
         * Kullanıcının yaşadığı sorunu kısa ve özet şekilde ifade eder.
         * Free text search açısından en önemli alanlardan biridir.
         *
         * Örnek:
         * "VPN bağlantısı kopuyor"
         */
        @NotBlank(message = "Title cannot be blank")
        @Size(max = 255, message = "Title must be at most 255 characters")
        String title,

        /**
         * Ticket açıklamasıdır.
         *
         * Sorunun veya talebin daha detaylı anlatıldığı metin alanıdır.
         * Arama sırasında description alanı da searchable alanlardan biri olarak kullanılır.
         *
         * Örnek:
         * "Kullanıcı uzaktan bağlantı sırasında VPN bağlantısının sık sık kesildiğini bildiriyor."
         */
        @NotBlank(message = "Description cannot be blank")
        @Size(max = 2000, message = "Description must be at most 2000 characters")
        String description,

        /**
         * Ticket kategorisidir.
         *
         * Ticket'ın hangi konu alanına ait olduğunu belirtir.
         * Bu alan zorunludur çünkü arama ve filtreleme senaryolarında category önemli bir
         * structured filter olarak kullanılır.
         *
         * Örnek:
         * NETWORK, EMAIL, DATABASE
         */
        @NotNull(message = "Category is required")
        TicketCategory category,

        /**
         * Ticket öncelik seviyesidir.
         *
         * Kullanıcı, destek ekibi veya sistem tarafından belirlenebilir.
         * Boş gönderilirse Ticket entity tarafındaki varsayılan değer kullanılabilir.
         *
         * Örnek:
         * LOW, MEDIUM, HIGH, CRITICAL
         */
        TicketPriority priority,

        /**
         * Ticket durum bilgisidir.
         *
         * Yeni oluşturulan ticketlar için genellikle OPEN kullanılır.
         * Boş gönderilirse Ticket entity tarafındaki varsayılan değer kullanılabilir.
         *
         * Örnek:
         * OPEN, IN_PROGRESS, RESOLVED, CLOSED
         */
        TicketStatus status,

        /**
         * Ticket ile ilişkili anahtar kelimeleri veya etiketleri taşır.
         *
         * Tags alanı free text search kalitesini artırmak için kullanılır.
         * Kullanıcı farklı kelimelerle arama yaptığında ilgili ticket'ın bulunmasını kolaylaştırır.
         *
         * Örnek:
         * "vpn, bağlantı, network, uzaktan erişim"
         */
        @Size(max = 500, message = "Tags must be at most 500 characters")
        String tags
) {
}