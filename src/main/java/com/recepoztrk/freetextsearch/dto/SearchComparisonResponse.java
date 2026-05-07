package com.recepoztrk.freetextsearch.dto;

/**
 * Meilisearch ve PostgreSQL Full-Text Search sonuçlarını aynı response içinde
 * döndürmek için kullanılan karşılaştırma DTO'sudur.
 *
 * Bu record, /api/search/compare endpointinin response modelidir. Aynı SearchRequest,
 * hem Meilisearch hem de PostgreSQL FTS üzerinde çalıştırılır. Elde edilen iki farklı
 * SearchResponse sonucu bu model içinde birlikte döndürülür.
 *
 * Projedeki rolü:
 * - Aynı sorgu için Meilisearch sonucunu taşımak
 * - Aynı sorgu için PostgreSQL FTS sonucunu taşımak
 * - İki farklı search engine davranışını tek response üzerinde karşılaştırılabilir yapmak
 *
 * Demo açısından önemi:
 * Özellikle "baglanti kopuyo" gibi yazım hatası içeren sorgularda Meilisearch ve
 * PostgreSQL FTS arasındaki fark tek response içinde görülebilir.
 *
 * Mimari not:
 * Bu DTO karşılaştırma sonucunu taşır; kendisi herhangi bir arama işlemi yapmaz.
 * Arama işlemleri SearchComparisonService içinde ilgili search servislerine devredilir.
 */
public record SearchComparisonResponse(

        /**
         * Kullanıcının gönderdiği ortak arama sorgusudur.
         *
         * Bu query hem Meilisearch hem de PostgreSQL FTS üzerinde çalıştırılmıştır.
         */
        String query,

        /**
         * Meilisearch üzerinde çalıştırılan aramanın sonucudur.
         *
         * Bu response içinde totalHits, processingTimeMs ve result listesi bulunur.
         */
        SearchResponse meilisearch,

        /**
         * PostgreSQL Full-Text Search üzerinde çalıştırılan aramanın sonucudur.
         *
         * Bu response, Meilisearch sonucu ile aynı SearchResponse formatını kullanır.
         * Böylece iki motorun çıktıları aynı yapı üzerinden karşılaştırılabilir.
         */
        SearchResponse postgresFts
) {
}
