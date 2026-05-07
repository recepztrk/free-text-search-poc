package com.recepoztrk.freetextsearch.dto;

import com.recepoztrk.freetextsearch.entity.TicketCategory;
import com.recepoztrk.freetextsearch.entity.TicketPriority;
import com.recepoztrk.freetextsearch.entity.TicketStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/**
 * Arama endpointlerine gelen request body'sini temsil eden DTO sınıfıdır.
 *
 * Bu record, kullanıcının serbest metin sorgusunu ve opsiyonel filtre bilgilerini
 * taşır. Aynı request modeli hem Meilisearch araması hem PostgreSQL Full-Text Search
 * araması hem de karşılaştırmalı search endpointi tarafından kullanılır.
 *
 * Projedeki rolü:
 * - Kullanıcının free text search sorgusunu almak
 * - category / priority / status gibi opsiyonel filtreleri taşımak
 * - page / size alanlarıyla sayfalama desteği sağlamak
 * - Validation kurallarıyla hatalı requestleri API seviyesinde engellemek
 *
 * Örnek request:
 * {
 *   "query": "vpn bağlantı",
 *   "category": "NETWORK",
 *   "priority": "HIGH",
 *   "page": 0,
 *   "size": 10
 * }
 *
 * Mimari not:
 * Bu DTO dış dünyadan gelen arama isteğini temsil eder. Entity değildir ve
 * veritabanına doğrudan karşılık gelmez.
 */
public record SearchRequest(

        /**
         * Kullanıcının arama kutusuna yazdığı serbest metin sorgusudur.
         *
         * Örnek:
         * - "vpn bağlantı"
         * - "baglanti kopuyo"
         * - "database hata"
         *
         * Boş bırakılması engellenmiştir. Çünkü search işleminin temel girdisi query alanıdır.
         */
        @NotBlank(message = "Search query cannot be blank")
        String query,

        /**
         * Opsiyonel kategori filtresidir.
         *
         * Girilirse arama sonuçları yalnızca ilgili kategoriye ait ticket kayıtlarıyla sınırlandırılır.
         * Örneğin NETWORK değeri verilirse yalnızca ağ bağlantılı ticketlar döner.
         */
        TicketCategory category,

        /**
         * Opsiyonel öncelik filtresidir.
         *
         * Girilirse sonuçlar LOW, MEDIUM, HIGH veya CRITICAL gibi belirli bir priority
         * değerine göre filtrelenir.
         */
        TicketPriority priority,

        /**
         * Opsiyonel durum filtresidir.
         *
         * Girilirse sonuçlar OPEN, IN_PROGRESS, RESOLVED veya CLOSED gibi belirli bir
         * ticket durumuna göre filtrelenir.
         */
        TicketStatus status,

        /**
         * Sayfalama için kullanılacak sayfa numarasıdır.
         *
         * 0 tabanlı çalışır. Yani ilk sayfa page = 0 olarak kabul edilir.
         * Boş gelirse servis katmanında varsayılan olarak 0 kabul edilir.
         */
        @Min(value = 0, message = "Page must be 0 or greater")
        Integer page,

        /**
         * Sayfa başına dönecek maksimum sonuç sayısıdır.
         *
         * En az 1, en fazla 50 olacak şekilde sınırlandırılmıştır.
         * Bu sınır, gereksiz büyük response oluşmasını engellemek için konulmuştur.
         * Boş gelirse servis katmanında varsayılan olarak 10 kabul edilir.
         */
        @Min(value = 1, message = "Size must be at least 1")
        @Max(value = 50, message = "Size must be at most 50")
        Integer size
) {
}
