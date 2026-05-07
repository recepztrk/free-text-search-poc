package com.recepoztrk.freetextsearch.search.meilisearch;

import java.util.List;

/**
 * Meilisearch search API cevabını temsil eden record sınıfıdır.
 *
 * Meilisearch /indexes/{indexUid}/search endpointine yapılan arama isteği sonucunda
 * yalnızca sonuç listesi değil; toplam tahmini sonuç sayısı, işlem süresi, query,
 * limit ve offset gibi metadata alanları da döner.
 *
 * Bu record, Meilisearch'ten gelen ham response yapısını Java tarafında karşılamak
 * için kullanılır.
 *
 * Projedeki rolü:
 * - Meilisearch search response'unu Java nesnesine dönüştürmek
 * - hits listesindeki sonuçları MeilisearchHit modeliyle taşımak
 * - total hit, processing time ve pagination bilgilerini almak
 * - MeilisearchSearchService içinde uygulamanın ortak SearchResponse modeline dönüştürülmek
 *
 * Mimari not:
 * Bu sınıf dış API'ye doğrudan döndürülmez. Meilisearch'e özel response formatını
 * karşılayan ara modeldir. API dışına SearchResponse modeli döndürülür.
 */
public record MeilisearchSearchApiResponse(

        /**
         * Meilisearch tarafından bulunan arama sonuçlarıdır.
         *
         * Her bir eleman MeilisearchHit modeliyle temsil edilir.
         */
        List<MeilisearchHit> hits,

        /**
         * Meilisearch'ün sorgu için tahmin ettiği toplam sonuç sayısıdır.
         *
         * API response tarafında totalHits alanını doldurmak için kullanılır.
         */
        Integer estimatedTotalHits,

        /**
         * Meilisearch tarafında arama işleminin kaç milisaniyede tamamlandığını gösterir.
         *
         * Bu değer yalnızca Meilisearch motorunun işlem süresidir; tüm HTTP request/response
         * sürecinin toplam süresi olarak değerlendirilmemelidir.
         */
        Integer processingTimeMs,

        /**
         * Meilisearch tarafından işlenen sorgu metnidir.
         */
        String query,

        /**
         * Meilisearch response'unda kullanılan limit değeridir.
         *
         * Bizim SearchRequest içindeki size alanı, Meilisearch tarafında limit olarak kullanılır.
         */
        Integer limit,

        /**
         * Meilisearch response'unda kullanılan offset değeridir.
         *
         * Bizim SearchRequest içindeki page ve size değerlerinden hesaplanır.
         */
        Integer offset
) {
}

