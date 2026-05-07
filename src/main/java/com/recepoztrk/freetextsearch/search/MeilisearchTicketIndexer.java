package com.recepoztrk.freetextsearch.search;

import com.recepoztrk.freetextsearch.repository.TicketRepository;
import com.recepoztrk.freetextsearch.search.document.TicketSearchDocument;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

/**
 * Meilisearch tarafındaki ticket index yönetiminden sorumlu servis sınıfıdır.
 *
 * Bu sınıfın temel görevi, PostgreSQL'de tutulan ticket kayıtlarını Meilisearch'e
 * arama yapılabilir dokümanlar olarak aktarmaktır. Ayrıca Meilisearch index ayarlarını
 * yapılandırır ve indexlenmiş dokümanların kontrol edilmesini sağlar.
 *
 * Projedeki rolü:
 * - Meilisearch üzerinde "tickets" index'ini yapılandırmak
 * - Hangi alanların aranabilir olduğunu belirlemek
 * - Hangi alanların filtrelenebilir olduğunu belirlemek
 * - PostgreSQL'deki ticket kayıtlarını Meilisearch'e yeniden indexlemek
 *
 * Mimari not:
 * PostgreSQL ana veri kaynağıdır. Meilisearch ise yalnızca arama için kullanılan
 * ayrı bir index katmanıdır. Bu nedenle veriler önce PostgreSQL'den okunur,
 * ardından TicketSearchDocument formatına dönüştürülerek Meilisearch'e gönderilir.
 */
@Service
@RequiredArgsConstructor
public class MeilisearchTicketIndexer {

    private static final String TICKET_INDEX_NAME = "tickets";

    private final RestClient meilisearchRestClient;
    private final TicketRepository ticketRepository;

    /**
     * Meilisearch "tickets" index'i için temel arama ayarlarını yapılandırır.
     *
     * searchableAttributes:
     * Kullanıcının free text search sorgusu yazdığında hangi alanlarda arama
     * yapılacağını belirler.
     *
     * filterableAttributes:
     * Arama sonuçlarının hangi alanlara göre filtrelenebileceğini belirler.
     * Örneğin category, priority ve status alanları üzerinden filtreleme yapılabilir.
     */
    public void configureIndex() {
        meilisearchRestClient.put()
                .uri("/indexes/{indexUid}/settings/searchable-attributes", TICKET_INDEX_NAME)
                .body(List.of(
                        "title",
                        "description",
                        "tags",
                        "category"
                ))
                .retrieve()
                .toBodilessEntity();

        meilisearchRestClient.put()
                .uri("/indexes/{indexUid}/settings/filterable-attributes", TICKET_INDEX_NAME)
                .body(List.of(
                        "category",
                        "priority",
                        "status"
                ))
                .retrieve()
                .toBodilessEntity();
    }

    /**
     * PostgreSQL'deki tüm ticket kayıtlarını okuyup Meilisearch'e yeniden gönderir.
     *
     * Bu işlem PoC kapsamında manuel reindex mantığıyla çalışır. Gerçek production
     * sistemlerde yeni kayıt oluşturulduğunda veya güncellendiğinde Meilisearch index'i
     * otomatik olarak güncellenmelidir.
     *
     * Akış:
     * 1. Ticket kayıtları PostgreSQL'den okunur.
     * 2. Her Ticket entity'si TicketSearchDocument modeline dönüştürülür.
     * 3. Oluşan doküman listesi Meilisearch "tickets" index'ine gönderilir.
     *
     * @return Meilisearch'e gönderilen doküman sayısı
     */
    public int reindexAllTickets() {
        List<TicketSearchDocument> documents = ticketRepository.findAll()
                .stream()
                .map(TicketSearchDocument::fromEntity)
                .toList();

        meilisearchRestClient.post()
                .uri("/indexes/{indexUid}/documents", TICKET_INDEX_NAME)
                .body(documents)
                .retrieve()
                .toBodilessEntity();

        return documents.size();
    }

    /**
     * Meilisearch içinde indexlenmiş ticket dokümanlarını kontrol amaçlı getirir.
     *
     * Bu metot daha çok geliştirme ve demo sürecinde, PostgreSQL'den Meilisearch'e
     * aktarılan dokümanların gerçekten index'e ulaşıp ulaşmadığını görmek için kullanılır.
     *
     * Not:
     * Meilisearch documents API varsayılan olarak sınırlı sayıda doküman döndürebilir.
     * Bu nedenle burada görünen doküman sayısı toplam index boyutunu her zaman tam olarak
     * temsil etmeyebilir.
     *
     * @return Meilisearch documents API cevabı
     */
    public Map<?, ?> getIndexedDocuments() {
        return meilisearchRestClient.get()
                .uri("/indexes/{indexUid}/documents", TICKET_INDEX_NAME)
                .retrieve()
                .body(Map.class);
    }
}


