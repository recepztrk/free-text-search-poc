package com.recepoztrk.freetextsearch.search.document;

import com.recepoztrk.freetextsearch.entity.Ticket;
import com.recepoztrk.freetextsearch.entity.TicketCategory;
import com.recepoztrk.freetextsearch.entity.TicketPriority;
import com.recepoztrk.freetextsearch.entity.TicketStatus;

/**
 * Meilisearch'e gönderilecek ticket arama dokümanını temsil eden record sınıfıdır.
 *
 * Bu model, PostgreSQL'de tutulan Ticket entity'sinin doğrudan Meilisearch'e
 * gönderilmesi yerine, arama için gerekli alanların seçilerek ayrı bir search
 * document formatına dönüştürülmesini sağlar.
 *
 * Projedeki rolü:
 * - Ticket entity'sini Meilisearch index'ine uygun doküman formatına dönüştürmek
 * - Search engine'e yalnızca arama için gerekli alanları göndermek
 * - Database modeli ile search index modeli arasındaki bağımlılığı azaltmak
 *
 * Mimari not:
 * Ticket entity PostgreSQL veri modelidir.
 * TicketSearchDocument ise Meilisearch index modelidir.
 *
 * Bu ayrım gerçek sistemlerde önemlidir. Çünkü database entity içinde arama için
 * gereksiz, teknik veya hassas alanlar bulunabilir. Search engine'e yalnızca
 * aranması ve filtrelenmesi gereken alanları göndermek daha kontrollü bir yaklaşımdır.
 */
public record TicketSearchDocument(
        Long id,
        String title,
        String description,
        TicketCategory category,
        TicketPriority priority,
        TicketStatus status,
        String tags
) {

    /**
     * PostgreSQL'den okunan Ticket entity'sini Meilisearch'e gönderilecek
     * TicketSearchDocument formatına dönüştürür.
     *
     * Bu metot reindex sürecinde kullanılır:
     * Ticket entity -> TicketSearchDocument -> Meilisearch tickets index
     *
     * @param ticket PostgreSQL tarafındaki ana Ticket entity nesnesi
     * @return Meilisearch'e gönderilecek search document modeli
     */
    public static TicketSearchDocument fromEntity(Ticket ticket) {
        return new TicketSearchDocument(
                ticket.getId(),
                ticket.getTitle(),
                ticket.getDescription(),
                ticket.getCategory(),
                ticket.getPriority(),
                ticket.getStatus(),
                ticket.getTags()
        );
    }
}
