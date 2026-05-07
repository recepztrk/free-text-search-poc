package com.recepoztrk.freetextsearch.repository;

import com.recepoztrk.freetextsearch.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Ticket entity'si için PostgreSQL veritabanı erişimini sağlayan repository interface'idir.
 *
 * Bu interface, Spring Data JPA sayesinde Ticket entity'si üzerinde temel CRUD işlemlerini
 * otomatik olarak sağlar. Manuel SQL yazmadan ticket kayıtlarını kaydetmek, listelemek,
 * ID ile bulmak, silmek ve saymak için kullanılır.
 *
 * Projedeki rolü:
 * - Ticket kayıtlarını PostgreSQL'e kaydetmek
 * - PostgreSQL'deki ticket kayıtlarını okumak
 * - SampleDataLoader içinde örnek verilerin eklenip eklenmediğini kontrol etmek
 * - Meilisearch reindex sürecinde tüm ticket kayıtlarını PostgreSQL'den almak
 *
 * Sağlanan temel JpaRepository metotları:
 * - save()
 * - saveAll()
 * - findAll()
 * - findById()
 * - deleteById()
 * - count()
 *
 * Mimari not:
 * TicketRepository yalnızca veritabanı erişiminden sorumludur. İş mantığı TicketService
 * veya ilgili servis sınıflarında tutulur.
 */
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    /**
     * Belirli bir title değerine sahip ticket kaydı olup olmadığını kontrol eder.
     *
     * Spring Data JPA, bu metot adından otomatik sorgu üretir.
     * SampleDataLoader içinde aynı örnek ticketların tekrar tekrar eklenmesini
     * engellemek için kullanılır.
     *
     * @param title Kontrol edilecek ticket başlığı
     * @return Aynı title değerine sahip kayıt varsa true, yoksa false
     */
    boolean existsByTitle(String title);
}