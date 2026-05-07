package com.recepoztrk.freetextsearch.service;

import com.recepoztrk.freetextsearch.dto.SearchRequest;
import com.recepoztrk.freetextsearch.dto.SearchResponse;
import com.recepoztrk.freetextsearch.dto.SearchResultResponse;
import com.recepoztrk.freetextsearch.entity.TicketCategory;
import com.recepoztrk.freetextsearch.entity.TicketPriority;
import com.recepoztrk.freetextsearch.entity.TicketStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * PostgreSQL Full-Text Search tabanlı baseline arama işlemlerini yöneten servis sınıfıdır.
 *
 * Bu sınıf, Meilisearch'e alternatif/karşılaştırma noktası oluşturmak amacıyla
 * PostgreSQL'in kendi full-text search yeteneklerini kullanır. Böylece aynı ticket
 * verileri üzerinde hem Meilisearch hem de PostgreSQL FTS sonuçları karşılaştırılabilir.
 *
 * Projedeki rolü:
 * - PostgreSQL üzerinde native full-text search sorgusu çalıştırmak
 * - Ticket kayıtlarının title, description, tags ve category alanlarını aranabilir metne çevirmek
 * - SearchRequest içindeki query ve opsiyonel filtreleri SQL sorgusuna parametre olarak geçirmek
 * - Sonuçları Meilisearch ile aynı SearchResponse formatında döndürmek
 *
 * Teknik not:
 * Bu servis JPA Repository yerine NamedParameterJdbcTemplate kullanır. Bunun nedeni,
 * PostgreSQL'in to_tsvector, websearch_to_tsquery, @@ ve ts_rank_cd gibi full-text search
 * fonksiyonlarını doğrudan SQL içinde kullanma ihtiyacıdır.
 *
 * Mimari not:
 * PostgreSQL FTS burada ana çözüm değil, baseline karşılaştırma noktasıdır.
 * Basit ve doğru yazılmış sorgularda kullanılabilir sonuç verebilir; ancak typo tolerance,
 * Türkçe karakter eksikliği ve kullanıcı hatası gibi durumlarda Meilisearch daha avantajlı olabilir.
 */
@Service
@RequiredArgsConstructor
public class PostgresFtsSearchService {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    /**
     * Kullanıcının arama isteğini PostgreSQL Full-Text Search ile çalıştırır.
     *
     * Bu metot:
     * 1. Sayfalama için page / size değerlerini hesaplar.
     * 2. Query ve opsiyonel filtreleri SQL parametrelerine dönüştürür.
     * 3. PostgreSQL FTS sorgusunu çalıştırır.
     * 4. Toplam eşleşme sayısını ayrıca hesaplar.
     * 5. Sonuçları ortak SearchResponse formatında döndürür.
     *
     * @param request API'den gelen search isteği
     * @return PostgreSQL FTS sonucu
     */
    public SearchResponse search(SearchRequest request) {
        int page = request.page() != null ? request.page() : 0;
        int size = request.size() != null ? request.size() : 10;
        int offset = page * size;

        Map<String, Object> params = new HashMap<>();
        params.put("query", request.query());
        params.put("category", request.category() != null ? request.category().name() : null);
        params.put("priority", request.priority() != null ? request.priority().name() : null);
        params.put("status", request.status() != null ? request.status().name() : null);
        params.put("size", size);
        params.put("offset", offset);

        long startTime = System.currentTimeMillis();

        List<SearchResultResponse> results = jdbcTemplate.query(
                searchSql(),
                params,
                searchResultRowMapper()
        );

        Integer totalHits = jdbcTemplate.queryForObject(
                countSql(),
                params,
                Integer.class
        );

        int processingTimeMs = (int) (System.currentTimeMillis() - startTime);

        return new SearchResponse(
                "POSTGRES_FTS",
                request.query(),
                page,
                size,
                totalHits != null ? totalHits : 0,
                processingTimeMs,
                results
        );
    }

    /**
     * PostgreSQL Full-Text Search için ana arama SQL sorgusunu üretir.
     *
     * Sorgunun temel parçaları:
     *
     * websearch_to_tsquery('simple', :query):
     * Kullanıcının yazdığı serbest metni PostgreSQL'in anlayacağı tsquery formatına çevirir.
     *
     * to_tsvector('simple', ...):
     * Ticket alanlarını aranabilir tsvector dokümanına çevirir.
     *
     * document @@ query:
     * Oluşturulan dokümanın kullanıcı sorgusuyla eşleşip eşleşmediğini kontrol eder.
     *
     * ts_rank_cd(document, query):
     * Eşleşen sonuçlar için PostgreSQL tarafında relevance/ranking skoru üretir.
     *
     * Not:
     * Burada 'simple' text search configuration kullanılmıştır. Çünkü demo verisi Türkçe ve
     * İngilizce kelimeler içerdiği için İngilizce stemming kurallarını kullanmak yanıltıcı
     * sonuçlara sebep olabilir.
     *
     * Ayrıca null gelebilecek category / priority / status parametreleri CAST(:param AS text)
     * ile açıkça text tipine çevrilmiştir. Bu, PostgreSQL'in null parametrelerde tip
     * belirleyememe hatasını önlemek için yapılmıştır.
     *
     * @return PostgreSQL FTS arama sorgusu
     */
    private String searchSql() {
        return """
            WITH q AS (
                SELECT websearch_to_tsquery('simple', :query) AS query
            ),
            docs AS (
                SELECT
                    t.id,
                    t.title,
                    t.description,
                    t.category,
                    t.priority,
                    t.status,
                    t.tags,
                    to_tsvector(
                        'simple',
                        coalesce(t.title, '') || ' ' ||
                        coalesce(t.description, '') || ' ' ||
                        coalesce(t.tags, '') || ' ' ||
                        coalesce(t.category, '')
                    ) AS document
                FROM tickets t
                WHERE (CAST(:category AS text) IS NULL OR t.category = CAST(:category AS text))
                  AND (CAST(:priority AS text) IS NULL OR t.priority = CAST(:priority AS text))
                  AND (CAST(:status AS text) IS NULL OR t.status = CAST(:status AS text))
            )
            SELECT
                d.id,
                d.title,
                d.description,
                d.category,
                d.priority,
                d.status,
                d.tags,
                ts_rank_cd(d.document, q.query) AS ranking_score
            FROM docs d, q
            WHERE d.document @@ q.query
            ORDER BY ranking_score DESC
            LIMIT :size OFFSET :offset
            """;
    }

    /**
     * PostgreSQL FTS sonucunda toplam kaç kayıt eşleştiğini hesaplayan SQL sorgusunu üretir.
     *
     * Ana search sorgusundan farklı olarak burada yalnızca count(*) döndürülür.
     * Bu bilgi SearchResponse içindeki totalHits alanını doldurmak için kullanılır.
     *
     * @return PostgreSQL FTS count sorgusu
     */
    private String countSql() {
        return """
            WITH q AS (
                SELECT websearch_to_tsquery('simple', :query) AS query
            ),
            docs AS (
                SELECT
                    t.id,
                    to_tsvector(
                        'simple',
                        coalesce(t.title, '') || ' ' ||
                        coalesce(t.description, '') || ' ' ||
                        coalesce(t.tags, '') || ' ' ||
                        coalesce(t.category, '')
                    ) AS document
                FROM tickets t
                WHERE (CAST(:category AS text) IS NULL OR t.category = CAST(:category AS text))
                  AND (CAST(:priority AS text) IS NULL OR t.priority = CAST(:priority AS text))
                  AND (CAST(:status AS text) IS NULL OR t.status = CAST(:status AS text))
            )
            SELECT count(*)
            FROM docs d, q
            WHERE d.document @@ q.query
            """;
    }

    /**
     * PostgreSQL sorgusundan dönen satırları SearchResultResponse modeline dönüştürür.
     *
     * Bu dönüşüm sayesinde PostgreSQL FTS cevabı, Meilisearch cevabıyla aynı API response
     * formatına taşınır. Böylece /api/search/compare endpointinde iki farklı motorun
     * sonuçları ortak bir model üzerinden karşılaştırılabilir.
     *
     * Not:
     * ranking_score değeri PostgreSQL'in ts_rank_cd fonksiyonundan gelir. Bu skor,
     * Meilisearch rankingScore değeriyle doğrudan sayısal olarak kıyaslanmamalıdır.
     * Her skor kendi arama motorunun relevance modeline göre anlamlıdır.
     *
     * @return SQL result set satırlarını SearchResultResponse'a çeviren RowMapper
     */
    private RowMapper<SearchResultResponse> searchResultRowMapper() {
        return (rs, rowNum) -> new SearchResultResponse(
                rs.getLong("id"),
                rs.getString("title"),
                rs.getString("description"),
                TicketCategory.valueOf(rs.getString("category")),
                TicketPriority.valueOf(rs.getString("priority")),
                TicketStatus.valueOf(rs.getString("status")),
                rs.getString("tags"),
                rs.getDouble("ranking_score")
        );
    }
}


