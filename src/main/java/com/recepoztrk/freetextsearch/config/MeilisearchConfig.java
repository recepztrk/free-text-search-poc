package com.recepoztrk.freetextsearch.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

/**
 * Meilisearch REST API bağlantı ayarlarını yapılandıran configuration sınıfıdır.
 *
 * Bu sınıf, application.yaml içindeki Meilisearch host ve api-key bilgilerini okuyarak
 * uygulama genelinde kullanılacak bir RestClient bean'i oluşturur.
 *
 * Projedeki rolü:
 * - Meilisearch bağlantı ayarlarını merkezi hale getirmek
 * - Meilisearch REST API'ye istek atacak RestClient nesnesini oluşturmak
 * - Authorization header bilgisini her istekte otomatik göndermek
 * - Meilisearch kullanan servislerin bağlantı detaylarıyla uğraşmasını engellemek
 *
 * Mimari not:
 * Projede Meilisearch Java SDK yerine Spring Boot RestClient kullanılmıştır.
 * Böylece Meilisearch REST API doğrudan ve daha şeffaf şekilde çağrılmıştır.
 *
 * Kullanıldığı yerler:
 * - MeilisearchTicketIndexer
 * - MeilisearchSearchService
 */
@Configuration
public class MeilisearchConfig {

    /**
     * Meilisearch servisinin base URL bilgisidir.
     *
     * Değer application.yaml dosyasındaki meilisearch.host alanından okunur.
     *
     * Örnek:
     * http://localhost:7700
     */
    @Value("${meilisearch.host}")
    private String host;

    /**
     * Meilisearch API key bilgisidir.
     *
     * Değer application.yaml dosyasındaki meilisearch.api-key alanından okunur.
     * Bu değer Meilisearch isteklerinde Authorization header içinde gönderilir.
     *
     * PoC ortamında masterKey kullanılmıştır. Production ortamda bu değer doğrudan
     * dosyaya yazılmamalı, environment variable veya secret management ile yönetilmelidir.
     */
    @Value("${meilisearch.api-key}")
    private String apiKey;

    /**
     * Meilisearch REST API için kullanılacak RestClient bean'ini oluşturur.
     *
     * Bu bean sayesinde servis sınıfları Meilisearch'e istek atarken baseUrl ve
     * Authorization header bilgisini tekrar tekrar tanımlamak zorunda kalmaz.
     *
     * Örnek kullanım:
     * meilisearchRestClient.post()
     *     .uri("/indexes/{indexUid}/search", "tickets")
     *     .body(requestBody)
     *     .retrieve()
     *     .body(ResponseClass.class);
     *
     * @return Meilisearch REST API çağrıları için yapılandırılmış RestClient nesnesi
     */
    @Bean
    public RestClient meilisearchRestClient() {
        return RestClient.builder()
                .baseUrl(host)
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .build();
    }
}