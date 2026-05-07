package com.recepoztrk.freetextsearch.dto;

import java.util.List;

/**
 * Arama endpointlerinin ortak response modelidir.
 *
 * Bu record, hem Meilisearch hem de PostgreSQL Full-Text Search sonuçlarını
 * aynı formatta dışarı döndürmek için kullanılır. Böylece farklı search engine
 * sonuçları aynı API response yapısı üzerinden karşılaştırılabilir hale gelir.
 *
 * Projedeki rolü:
 * - Aramanın hangi engine ile yapıldığını belirtmek
 * - Kullanılan query bilgisini döndürmek
 * - Sayfalama bilgisini taşımak
 * - Toplam sonuç sayısını göstermek
 * - Arama motorunun işlem süresini göstermek
 * - Arama sonuçlarını SearchResultResponse listesi olarak döndürmek
 *
 * Mimari not:
 * Meilisearch ve PostgreSQL FTS farklı response formatlarına sahiptir.
 * Bu DTO sayesinde iki farklı engine sonucu uygulamanın ortak response modeline
 * dönüştürülür. Bu durum özellikle /api/search/compare endpointinde iki motorun
 * çıktısını yan yana değerlendirmeyi kolaylaştırır.
 */
public record SearchResponse(

        /**
         * Aramanın hangi search engine ile yapıldığını belirtir.
         *
         * Örnek değerler:
         * - MEILISEARCH
         * - POSTGRES_FTS
         */
        String engine,

        /**
         * Kullanıcının gönderdiği serbest metin arama sorgusudur.
         *
         * Örnek:
         * - "vpn bağlantı"
         * - "baglanti kopuyo"
         * - "database hata"
         */
        String query,

        /**
         * Döndürülen sonuçların hangi sayfaya ait olduğunu belirtir.
         *
         * 0 tabanlı sayfalama kullanılır. İlk sayfa page = 0 kabul edilir.
         */
        int page,

        /**
         * Sayfa başına istenen sonuç sayısını belirtir.
         */
        int size,

        /**
         * Arama motorunun ilgili sorgu için bulduğu toplam sonuç sayısını belirtir.
         *
         * Meilisearch tarafında estimatedTotalHits değerinden,
         * PostgreSQL FTS tarafında ise count sorgusundan elde edilir.
         */
        int totalHits,

        /**
         * Arama işleminin ilgili engine tarafında kaç milisaniyede tamamlandığını belirtir.
         *
         * Not:
         * Bu değer engine bazlı ölçümdür. Farklı motorların processingTimeMs değerleri
         * fikir verebilir; ancak tek başına kapsamlı performans benchmark sonucu olarak
         * değerlendirilmemelidir.
         */
        int processingTimeMs,

        /**
         * Arama sonucunda dönen ticket kayıtlarını temsil eder.
         *
         * Her bir sonuç SearchResultResponse modeliyle döndürülür.
         */
        List<SearchResultResponse> results
) {
}
