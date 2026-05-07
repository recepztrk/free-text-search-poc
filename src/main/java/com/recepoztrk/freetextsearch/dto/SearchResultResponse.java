package com.recepoztrk.freetextsearch.dto;

import com.recepoztrk.freetextsearch.entity.TicketCategory;
import com.recepoztrk.freetextsearch.entity.TicketPriority;
import com.recepoztrk.freetextsearch.entity.TicketStatus;

/**
 * Arama sonucunda dönen tekil ticket kaydını temsil eden response DTO'sudur.
 *
 * Bu record, hem Meilisearch hem de PostgreSQL Full-Text Search sonuçları için
 * ortak tekil sonuç modelidir. Böylece iki farklı search engine'den gelen sonuçlar
 * API dışına aynı formatta döndürülebilir.
 *
 * Projedeki rolü:
 * - Arama sonucunda bulunan ticket bilgisini taşımak
 * - Ticket'ın temel alanlarını API response içinde göstermek
 * - Relevance/ranking skorunu response'a eklemek
 * - Meilisearch ve PostgreSQL FTS sonuçlarını ortak modelde temsil etmek
 *
 * Mimari not:
 * Bu DTO doğrudan database entity değildir. Arama sonucunda dış API'ye dönecek
 * kontrollü response modelidir.
 */
public record SearchResultResponse(

        /**
         * Arama sonucunda bulunan ticket kaydının ID değeridir.
         */
        Long id,

        /**
         * Ticket başlığıdır.
         *
         * Free text search açısından en önemli alanlardan biridir.
         * Meilisearch tarafında searchableAttributes içinde yer alır.
         */
        String title,

        /**
         * Ticket açıklamasıdır.
         *
         * Kullanıcının yaşadığı problem veya talebin detaylı metnini içerir.
         * Free text search sırasında aranabilir alanlardan biridir.
         */
        String description,

        /**
         * Ticket kategorisidir.
         *
         * Hem arama dokümanında yer alır hem de filtreleme için kullanılabilir.
         * Örnek: NETWORK, EMAIL, DATABASE
         */
        TicketCategory category,

        /**
         * Ticket öncelik seviyesidir.
         *
         * Filtreleme amacıyla kullanılabilir.
         * Örnek: LOW, MEDIUM, HIGH, CRITICAL
         */
        TicketPriority priority,

        /**
         * Ticket durum bilgisidir.
         *
         * Filtreleme amacıyla kullanılabilir.
         * Örnek: OPEN, IN_PROGRESS, RESOLVED, CLOSED
         */
        TicketStatus status,

        /**
         * Ticket ile ilişkili etiketleri taşır.
         *
         * Tags alanı, free text search kalitesini artırmak için kullanılır.
         * Örneğin "vpn, bağlantı, network" gibi kelimeler arama sırasında
         * ilgili ticket'ın daha kolay bulunmasını sağlar.
         */
        String tags,

        /**
         * Arama motorunun ilgili sonucu sorguyla ne kadar alakalı gördüğünü ifade eden skordur.
         *
         * Meilisearch tarafında bu değer Meilisearch ranking kurallarına göre hesaplanır.
         * PostgreSQL FTS tarafında ise ts_rank_cd fonksiyonundan gelir.
         *
         * Önemli:
         * Meilisearch rankingScore değeri ile PostgreSQL FTS rankingScore değeri doğrudan
         * sayısal olarak karşılaştırılmamalıdır. Her skor kendi engine'i içinde sonuçları
         * sıralamak için anlamlıdır.
         */
        Double rankingScore
) {
}
