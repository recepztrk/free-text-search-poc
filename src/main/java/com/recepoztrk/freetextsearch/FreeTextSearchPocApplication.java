package com.recepoztrk.freetextsearch;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Free Text Search PoC uygulamasının ana başlangıç sınıfıdır.
 *
 * Bu sınıf Spring Boot uygulamasını başlatır. Uygulama ayağa kalktığında Spring,
 * component scan mekanizmasıyla controller, service, repository, configuration ve
 * bootstrap sınıflarını tarar; gerekli bean'leri oluşturur ve uygulamayı çalışır hale getirir.
 *
 * Projedeki rolü:
 * - Spring Boot uygulamasını başlatmak
 * - REST API endpointlerini aktif hale getirmek
 * - PostgreSQL, Meilisearch ve Swagger/OpenAPI yapılandırmalarının yüklenmesini sağlamak
 * - SampleDataLoader gibi başlangıçta çalışan bileşenlerin devreye girmesini sağlamak
 *
 * Mimari not:
 * Bu sınıf iş mantığı içermez. Projenin yalnızca application entry point sınıfıdır.
 */
@SpringBootApplication
public class FreeTextSearchPocApplication {

    /**
     * Java uygulamasının başlangıç metodudur.
     *
     * SpringApplication.run(...) çağrısı ile Spring Boot context'i başlatılır.
     *
     * @param args Uygulama başlatılırken komut satırından gelen argümanlar
     */
    public static void main(String[] args) {
        SpringApplication.run(FreeTextSearchPocApplication.class, args);
    }
}