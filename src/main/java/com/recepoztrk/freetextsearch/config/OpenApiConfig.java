package com.recepoztrk.freetextsearch.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger / OpenAPI dokümantasyon ayarlarını yapılandıran configuration sınıfıdır.
 *
 * Bu sınıf, Swagger UI üzerinde görünen API başlığı, versiyon bilgisi ve açıklama metnini
 * özelleştirmek için kullanılır.
 *
 * Projedeki rolü:
 * - Swagger UI ekranında API dokümantasyonunu daha okunabilir hale getirmek
 * - Projenin amacını Swagger arayüzünde kısa şekilde açıklamak
 * - API versiyon bilgisini merkezi olarak tanımlamak
 *
 * Mimari not:
 * Bu sınıf API endpointlerinin çalışma mantığını değiştirmez. Yalnızca OpenAPI
 * dokümantasyon metadata bilgisini düzenler.
 *
 * Swagger UI adresi:
 * http://localhost:8080/swagger-ui.html
 *
 * OpenAPI JSON adresi:
 * http://localhost:8080/v3/api-docs
 */
@Configuration
public class OpenApiConfig {

    /**
     * Free Text Search PoC API için OpenAPI metadata bilgisini oluşturur.
     *
     * Bu bean sayesinde Swagger UI üzerinde özel başlık, versiyon ve açıklama metni görünür.
     * Demo sırasında API'nin ne amaçla geliştirildiği daha net anlaşılır.
     *
     * @return Free Text Search PoC API için özelleştirilmiş OpenAPI nesnesi
     */
    @Bean
    public OpenAPI freeTextSearchOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Free Text Search PoC API")
                        .version("v1.0")
                        .description("Elasticsearch'e alternatif olarak Meilisearch kullanılan free text search proof-of-concept API dokümantasyonu. Bu API ticket verileri üzerinde serbest metin arama, filtreleme, reindex ve temel CRUD işlemlerini içerir.")
                );
    }
}