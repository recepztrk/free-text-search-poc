package com.recepoztrk.freetextsearch.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Uygulamanın ayakta olup olmadığını kontrol etmek için kullanılan basit health check controller'ıdır.
 *
 * Bu controller, projenin çalıştığını hızlıca doğrulamak için kullanılır.
 * Özellikle geliştirme ve demo sürecinde Spring Boot uygulamasının başarılı şekilde
 * ayağa kalkıp kalkmadığını test etmek için pratik bir endpoint sağlar.
 *
 * Projedeki rolü:
 * - Spring Boot uygulamasının çalıştığını doğrulamak
 * - Basit bir health check endpointi sunmak
 * - Demo öncesinde uygulamanın ayakta olduğunu hızlıca kontrol etmek
 *
 * Endpoint:
 * GET /api/health
 *
 * Not:
 * Bu endpoint gelişmiş bir production health check değildir. PostgreSQL veya Meilisearch
 * bağlantı durumunu ayrıca kontrol etmez. Yalnızca uygulamanın HTTP request alıp cevap
 * döndürebildiğini gösterir.
 */
@RestController
public class HealthController {

    /**
     * Uygulamanın çalıştığını belirten basit bir mesaj döndürür.
     *
     * @return Uygulamanın ayakta olduğunu belirten text response
     */
    @GetMapping("/api/health")
    public String health() {
        return "Free Text Search PoC is running";
    }
}