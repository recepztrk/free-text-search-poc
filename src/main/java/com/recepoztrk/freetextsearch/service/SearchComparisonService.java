package com.recepoztrk.freetextsearch.service;

import com.recepoztrk.freetextsearch.dto.SearchComparisonResponse;
import com.recepoztrk.freetextsearch.dto.SearchRequest;
import com.recepoztrk.freetextsearch.dto.SearchResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Meilisearch ve PostgreSQL Full-Text Search sonuçlarını karşılaştıran servis sınıfıdır.
 *
 * Bu sınıf, aynı SearchRequest nesnesini iki farklı arama motoruna gönderir:
 * - MeilisearchSearchService
 * - PostgresFtsSearchService
 *
 * Böylece aynı sorgunun Meilisearch ve PostgreSQL FTS tarafında nasıl sonuç verdiği
 * tek bir response içinde karşılaştırılabilir.
 *
 * Projedeki rolü:
 * - Meilisearch sonucunu almak
 * - PostgreSQL FTS sonucunu almak
 * - İki sonucu ortak SearchComparisonResponse modeliyle döndürmek
 *
 * Mimari not:
 * Bu servis doğrudan arama yapmaz. Arama sorumluluğunu ilgili search servislerine
 * devreder. Kendisi yalnızca karşılaştırma orkestrasyonu yapar.
 *
 * Demo açısından önemi:
 * /api/search/compare endpointi bu servisi kullanır. Bu endpoint sayesinde aynı sorguda
 * Meilisearch ve PostgreSQL FTS davranışı tek ekranda gözlemlenebilir.
 */
@Service
@RequiredArgsConstructor
public class SearchComparisonService {

    private final MeilisearchSearchService meilisearchSearchService;
    private final PostgresFtsSearchService postgresFtsSearchService;

    /**
     * Aynı arama isteğini hem Meilisearch hem de PostgreSQL FTS üzerinde çalıştırır.
     *
     * Akış:
     * 1. SearchRequest MeilisearchSearchService'e gönderilir.
     * 2. Aynı SearchRequest PostgresFtsSearchService'e gönderilir.
     * 3. İki sonuç SearchComparisonResponse içinde birleştirilir.
     *
     * Bu yapı sayesinde iki motorun totalHits, processingTimeMs ve result listeleri
     * aynı sorgu için yan yana değerlendirilebilir.
     *
     * @param request API'den gelen ortak search isteği
     * @return Meilisearch ve PostgreSQL FTS sonuçlarını birlikte içeren response
     */
    public SearchComparisonResponse compare(SearchRequest request) {
        SearchResponse meilisearchResult = meilisearchSearchService.search(request);
        SearchResponse postgresFtsResult = postgresFtsSearchService.search(request);

        return new SearchComparisonResponse(
                request.query(),
                meilisearchResult,
                postgresFtsResult
        );
    }
}
