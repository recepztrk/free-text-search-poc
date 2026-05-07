package com.recepoztrk.freetextsearch.search.meilisearch;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.recepoztrk.freetextsearch.entity.TicketCategory;
import com.recepoztrk.freetextsearch.entity.TicketPriority;
import com.recepoztrk.freetextsearch.entity.TicketStatus;

/**
 * Meilisearch search API cevabındaki tekil arama sonucunu temsil eden record sınıfıdır.
 *
 * Meilisearch /indexes/{indexUid}/search endpointinden dönen response içinde sonuçlar
 * "hits" listesi altında gelir. Bu listedeki her bir eleman, indexlenmiş bir ticket
 * dokümanını ve isteğe bağlı olarak relevance skorunu içerir.
 *
 * Projedeki rolü:
 * - Meilisearch'ten dönen tekil hit/result kaydını Java nesnesi olarak karşılamak
 * - Meilisearch response formatı ile uygulamanın SearchResultResponse modeli arasında ara model görevi görmek
 * - Meilisearch'e özel alan adlarını Java tarafında daha okunabilir isimlerle kullanmak
 *
 * Mimari not:
 * Bu record API dışına doğrudan döndürülmez. MeilisearchSearchService içinde
 * SearchResultResponse modeline dönüştürülür. Böylece dış API, Meilisearch'e bağımlı
 * ham response modeli yerine uygulamanın kendi response formatını kullanır.
 */
public record MeilisearchHit(
        Long id,
        String title,
        String description,
        TicketCategory category,
        TicketPriority priority,
        TicketStatus status,
        String tags,

        /**
         * Meilisearch arama sonucunun relevance skorudur.
         *
         * Meilisearch bu alanı JSON içinde "_rankingScore" adıyla döndürür.
         * Java tarafında daha okunabilir olması için alan adı "rankingScore" olarak tutulur.
         *
         * Bu skor; words, typo, proximity, attribute ve exactness gibi Meilisearch
         * ranking kurallarına göre hesaplanır. PostgreSQL FTS tarafındaki ranking score
         * ile doğrudan sayısal olarak karşılaştırılmamalıdır.
         */
        @JsonProperty("_rankingScore")
        Double rankingScore
) {
}
