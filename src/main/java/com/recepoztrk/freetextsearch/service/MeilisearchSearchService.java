package com.recepoztrk.freetextsearch.service;

import com.recepoztrk.freetextsearch.dto.SearchRequest;
import com.recepoztrk.freetextsearch.dto.SearchResponse;
import com.recepoztrk.freetextsearch.dto.SearchResultResponse;
import com.recepoztrk.freetextsearch.search.meilisearch.MeilisearchHit;
import com.recepoztrk.freetextsearch.search.meilisearch.MeilisearchSearchApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Meilisearch tabanlı free text search işlemlerini yöneten servis sınıfıdır.
 *
 * Bu sınıf, API'den gelen SearchRequest nesnesini Meilisearch REST API'nin beklediği
 * request formatına dönüştürür. Kullanıcının serbest metin sorgusunu, sayfalama
 * bilgisini ve opsiyonel filtreleri Meilisearch'e uygun şekilde hazırlar.
 *
 * Projedeki rolü:
 * - Kullanıcıdan gelen free text search sorgusunu Meilisearch'e iletmek
 * - page / size değerlerini limit / offset değerlerine dönüştürmek
 * - category / priority / status filtrelerini Meilisearch filter syntax'ına çevirmek
 * - Meilisearch cevabını uygulamanın ortak SearchResponse formatına dönüştürmek
 *
 * Mimari not:
 * Bu servis doğrudan PostgreSQL üzerinde arama yapmaz. Arama işlemi, daha önce
 * Meilisearch'e indexlenmiş "tickets" dokümanları üzerinde gerçekleştirilir.
 */
@Service
@RequiredArgsConstructor
public class MeilisearchSearchService {

    private static final String TICKET_INDEX_NAME = "tickets";

    private final RestClient meilisearchRestClient;

    /**
     * Kullanıcıdan gelen arama isteğini Meilisearch üzerinde çalıştırır.
     *
     * Bu metot SearchRequest içindeki query, page, size ve opsiyonel filtre alanlarını
     * kullanarak Meilisearch search endpointine uygun bir request body oluşturur.
     *
     * Meilisearch'e gönderilen temel alanlar:
     * - q: Kullanıcının serbest metin sorgusu
     * - limit: Sayfa başına dönecek sonuç sayısı
     * - offset: Sayfalama için başlangıç noktası
     * - showRankingScore: Sonuçların relevance skorunu döndürmek için kullanılır
     * - filter: category / priority / status filtreleri varsa eklenir
     *
     * @param request API'den gelen search isteği
     * @return Ortak SearchResponse formatına dönüştürülmüş Meilisearch sonucu
     */
    public SearchResponse search(SearchRequest request) {
        int page = request.page() != null ? request.page() : 0;
        int size = request.size() != null ? request.size() : 10;
        int offset = page * size;

        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("q", request.query());
        requestBody.put("limit", size);
        requestBody.put("offset", offset);
        requestBody.put("showRankingScore", true);

        List<String> filters = buildFilters(request);
        if (!filters.isEmpty()) {
            requestBody.put("filter", String.join(" AND ", filters));
        }

        MeilisearchSearchApiResponse apiResponse = meilisearchRestClient.post()
                .uri("/indexes/{indexUid}/search", TICKET_INDEX_NAME)
                .body(requestBody)
                .retrieve()
                .body(MeilisearchSearchApiResponse.class);

        if (apiResponse == null) {
            return new SearchResponse(
                    "MEILISEARCH",
                    request.query(),
                    page,
                    size,
                    0,
                    0,
                    List.of()
            );
        }

        List<SearchResultResponse> results = apiResponse.hits() == null
                ? List.of()
                : apiResponse.hits()
                  .stream()
                  .map(this::toSearchResult)
                  .toList();

        return new SearchResponse(
                "MEILISEARCH",
                request.query(),
                page,
                size,
                apiResponse.estimatedTotalHits() != null ? apiResponse.estimatedTotalHits() : results.size(),
                apiResponse.processingTimeMs() != null ? apiResponse.processingTimeMs() : 0,
                results
        );
    }

    /**
     * SearchRequest içindeki opsiyonel filtreleri Meilisearch filter syntax'ına çevirir.
     *
     * Örnek:
     * category = NETWORK ve priority = HIGH geldiyse üretilen filter ifadesi:
     * category = "NETWORK" AND priority = "HIGH"
     *
     * Bu filtrelerin çalışabilmesi için ilgili alanların Meilisearch tarafında
     * filterableAttributes olarak tanımlanmış olması gerekir.
     *
     * @param request API'den gelen search isteği
     * @return Meilisearch filter syntax'ına uygun filtre parçaları
     */
    private List<String> buildFilters(SearchRequest request) {
        List<String> filters = new ArrayList<>();

        if (request.category() != null) {
            filters.add("category = \"" + request.category().name() + "\"");
        }

        if (request.priority() != null) {
            filters.add("priority = \"" + request.priority().name() + "\"");
        }

        if (request.status() != null) {
            filters.add("status = \"" + request.status().name() + "\"");
        }

        return filters;
    }

    /**
     * Meilisearch'ten dönen tek bir hit kaydını uygulamanın ortak search result
     * response modeline dönüştürür.
     *
     * Bu dönüşüm sayesinde Meilisearch sonucu, API dışına doğrudan ham Meilisearch
     * response formatıyla değil, uygulamaya ait kontrollü SearchResultResponse formatıyla çıkar.
     *
     * @param hit Meilisearch response içindeki tekil arama sonucu
     * @return API'nin döneceği tekil search result response
     */
    private SearchResultResponse toSearchResult(MeilisearchHit hit) {
        return new SearchResultResponse(
                hit.id(),
                hit.title(),
                hit.description(),
                hit.category(),
                hit.priority(),
                hit.status(),
                hit.tags(),
                hit.rankingScore()
        );
    }
}


