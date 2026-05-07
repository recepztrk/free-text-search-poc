package com.recepoztrk.freetextsearch.controller;

import com.recepoztrk.freetextsearch.dto.SearchComparisonResponse;
import com.recepoztrk.freetextsearch.dto.SearchRequest;
import com.recepoztrk.freetextsearch.dto.SearchResponse;
import com.recepoztrk.freetextsearch.service.MeilisearchSearchService;
import com.recepoztrk.freetextsearch.service.PostgresFtsSearchService;
import com.recepoztrk.freetextsearch.service.SearchComparisonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * Ticket verileri üzerinde search işlemlerini dışarı açan REST controller sınıfıdır.
 *
 * Bu controller, free text search PoC'nin ana endpointlerini sağlar:
 * - Meilisearch ile arama
 * - PostgreSQL Full-Text Search ile baseline arama
 * - İki motoru aynı sorgu üzerinden karşılaştırma
 *
 * Projedeki rolü:
 * - SearchRequest modelini HTTP request body'si olarak almak
 * - İlgili search servisine yönlendirme yapmak
 * - Meilisearch ve PostgreSQL FTS sonuçlarını API response olarak döndürmek
 * - Swagger UI üzerinden search demo akışını test edilebilir hale getirmek
 *
 * Mimari not:
 * Bu controller doğrudan arama algoritması veya SQL/Meilisearch request detayı içermez.
 * Gerçek search işlemleri servis katmanında yapılır:
 * - MeilisearchSearchService
 * - PostgresFtsSearchService
 * - SearchComparisonService
 *
 * Base path:
 * /api/search
 */
@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
@Tag(name = "Search", description = "Meilisearch ve PostgreSQL FTS tabanlı free text search endpointleri")
public class TicketSearchController {

    private final MeilisearchSearchService meilisearchSearchService;
    private final PostgresFtsSearchService postgresFtsSearchService;
    private final SearchComparisonService searchComparisonService;

    /**
     * Meilisearch üzerinde free text search işlemi yapar.
     *
     * Bu endpoint, kullanıcının gönderdiği SearchRequest içindeki query, filtre ve
     * sayfalama bilgilerini MeilisearchSearchService'e iletir. Servis katmanı bu isteği
     * Meilisearch REST API formatına dönüştürür ve "tickets" index'i üzerinde arama yapar.
     *
     * Endpoint:
     * POST /api/search
     *
     * Örnek kullanım:
     * {
     *   "query": "vpn bağlantı",
     *   "page": 0,
     *   "size": 10
     * }
     *
     * @param request API'den gelen search isteği
     * @return Meilisearch arama sonucu
     */
    @PostMapping
    @Operation(summary = "Meilisearch ile ticket verileri üzerinde free text search yapar")
    public SearchResponse searchWithMeilisearch(@Valid @RequestBody SearchRequest request) {
        return meilisearchSearchService.search(request);
    }

    /**
     * PostgreSQL Full-Text Search ile baseline arama yapar.
     *
     * Bu endpoint, ayrı bir search engine kullanmadan PostgreSQL içinde full-text search
     * çalıştırır. Projede Meilisearch sonucunu karşılaştırmak için baseline olarak kullanılır.
     *
     * Endpoint:
     * POST /api/search/postgres
     *
     * Teknik not:
     * Arama işlemi PostgresFtsSearchService içinde to_tsvector, websearch_to_tsquery,
     * @@ operatörü ve ts_rank_cd fonksiyonu kullanılarak yapılır.
     *
     * @param request API'den gelen search isteği
     * @return PostgreSQL FTS arama sonucu
     */
    @PostMapping("/postgres")
    @Operation(summary = "PostgreSQL Full-Text Search ile ticket verileri üzerinde baseline arama yapar")
    public SearchResponse searchWithPostgresFts(@Valid @RequestBody SearchRequest request) {
        return postgresFtsSearchService.search(request);
    }

    /**
     * Aynı sorguyu hem Meilisearch hem de PostgreSQL FTS üzerinde çalıştırır.
     *
     * Bu endpoint, proje demosundaki en kritik endpointlerden biridir. Aynı SearchRequest
     * iki farklı search engine'e gönderilir ve sonuçlar tek response içinde döndürülür.
     *
     * Endpoint:
     * POST /api/search/compare
     *
     * Demo açısından önemi:
     * "baglanti kopuyo" gibi yazım hatası ve Türkçe karakter eksikliği içeren sorgularda,
     * Meilisearch ve PostgreSQL FTS arasındaki davranış farkı tek response içinde görülebilir.
     *
     * @param request API'den gelen ortak search isteği
     * @return Meilisearch ve PostgreSQL FTS sonuçlarını birlikte içeren response
     */
    @PostMapping("/compare")
    @Operation(summary = "Meilisearch ve PostgreSQL FTS sonuçlarını aynı sorgu için karşılaştırır")
    public SearchComparisonResponse compareSearchEngines(@Valid @RequestBody SearchRequest request) {
        return searchComparisonService.compare(request);
    }
}