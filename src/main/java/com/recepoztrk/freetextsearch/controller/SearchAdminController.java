package com.recepoztrk.freetextsearch.controller;

import com.recepoztrk.freetextsearch.search.MeilisearchTicketIndexer;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

/**
 * Meilisearch index yönetimi için kullanılan admin endpointlerini sağlayan controller sınıfıdır.
 *
 * Bu controller, normal kullanıcı araması yapmak için değil; Meilisearch tarafındaki
 * index ayarlarını yapılandırmak, PostgreSQL'deki ticket kayıtlarını Meilisearch'e aktarmak
 * ve indexlenmiş dokümanları kontrol etmek için kullanılır.
 *
 * Projedeki rolü:
 * - Meilisearch "tickets" index ayarlarını yapılandırmak
 * - PostgreSQL'deki ticket kayıtlarını Meilisearch'e yeniden indexlemek
 * - Meilisearch içinde indexlenmiş dokümanları kontrol etmek
 * - Swagger UI üzerinden setup/reindex işlemlerini kolayca çalıştırmak
 *
 * Mimari not:
 * PostgreSQL ana veri kaynağıdır. Meilisearch ise arama index'i olarak kullanılır.
 * Bu nedenle PostgreSQL'deki verilerin Meilisearch'e aktarılması için reindex akışı gerekir.
 *
 * Base path:
 * /api/search
 */
@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
@Tag(name = "Search Admin", description = "Meilisearch index ayarları ve reindex işlemleri")
public class SearchAdminController {

    private final MeilisearchTicketIndexer meilisearchTicketIndexer;

    /**
     * Meilisearch "tickets" index ayarlarını yapılandırır.
     *
     * Bu endpoint, Meilisearch tarafında hangi alanların aranabilir ve hangi alanların
     * filtrelenebilir olduğunu belirlemek için kullanılır.
     *
     * Yapılandırılan temel ayarlar:
     * - searchableAttributes: title, description, tags, category
     * - filterableAttributes: category, priority, status
     *
     * Endpoint:
     * POST /api/search/setup
     *
     * Demo açısından önemi:
     * Arama ve filtreleme davranışının rastgele bırakılmadığını; Meilisearch index
     * ayarlarının bilinçli şekilde yapılandırıldığını gösterir.
     *
     * @return Meilisearch index ayarlarının başarıyla yapılandırıldığını belirten response
     */
    @PostMapping("/setup")
    @Operation(summary = "Meilisearch tickets index ayarlarını yapılandırır")
    public Map<String, Object> setupIndex() {
        try {
            meilisearchTicketIndexer.configureIndex();

            return Map.of(
                    "engine", "MEILISEARCH",
                    "index", "tickets",
                    "message", "Meilisearch index settings configured"
            );
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Failed to configure Meilisearch index",
                    e
            );
        }
    }

    /**
     * PostgreSQL'deki tüm ticket kayıtlarını Meilisearch'e yeniden indexler.
     *
     * Bu endpoint, PostgreSQL'deki kayıtları okuyup TicketSearchDocument formatına dönüştürür
     * ve Meilisearch "tickets" index'ine gönderir.
     *
     * Endpoint:
     * POST /api/search/reindex
     *
     * PoC notu:
     * Bu projede yeni ticket eklendikten sonra Meilisearch index'inin güncellenmesi için
     * manuel reindex endpointi kullanılır. Production senaryoda bu işlem ticket oluşturma
     * veya güncelleme sonrasında otomatik/event-driven yapılmalıdır.
     *
     * @return Meilisearch'e gönderilen doküman sayısını ve işlem bilgisini içeren response
     */
    @PostMapping("/reindex")
    @Operation(summary = "PostgreSQL'deki ticket verilerini Meilisearch'e yeniden indexler")
    public Map<String, Object> reindexTickets() {
        try {
            int indexedCount = meilisearchTicketIndexer.reindexAllTickets();

            return Map.of(
                    "engine", "MEILISEARCH",
                    "index", "tickets",
                    "indexedCount", indexedCount,
                    "message", "Tickets sent to Meilisearch index"
            );
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Failed to reindex tickets into Meilisearch",
                    e
            );
        }
    }

    /**
     * Meilisearch içinde indexlenmiş ticket dokümanlarını listeler.
     *
     * Bu endpoint, reindex işlemi sonrasında dokümanların Meilisearch'e ulaşıp ulaşmadığını
     * kontrol etmek için kullanılır.
     *
     * Endpoint:
     * GET /api/search/documents
     *
     * Not:
     * Meilisearch documents API varsayılan olarak sınırlı sayıda doküman döndürebilir.
     * Bu nedenle burada görünen sonuç sayısı, index içindeki toplam doküman sayısını
     * her zaman tamamen temsil etmeyebilir.
     *
     * @return Meilisearch documents API cevabı
     */
    @GetMapping("/documents")
    @Operation(summary = "Meilisearch içinde indexlenmiş ticket belgelerini listeler")
    public Map<?, ?> getIndexedDocuments() {
        try {
            return meilisearchTicketIndexer.getIndexedDocuments();
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Failed to fetch indexed documents from Meilisearch",
                    e
            );
        }
    }
}