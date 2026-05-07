package com.recepoztrk.freetextsearch.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Ticket domain modelini temsil eden JPA entity sınıfıdır.
 *
 * Bu sınıf, PostgreSQL tarafındaki "tickets" tablosuna karşılık gelir.
 * Projede kullanılan ticket kayıtları; destek talebi, hata bildirimi, operasyon kaydı
 * veya müşteri problemi gibi metin ağırlıklı kayıtları temsil etmek için kullanılır.
 *
 * Projedeki rolü:
 * - Ticket verisinin PostgreSQL'de nasıl tutulacağını tanımlamak
 * - Ticket başlığı, açıklaması, kategorisi, önceliği, durumu ve etiketlerini taşımak
 * - Free text search yapılacak temel veri modelini oluşturmak
 * - Meilisearch ve PostgreSQL FTS arama işlemleri için ana veri kaynağı olmak
 *
 * Mimari not:
 * Bu sınıf API'ye doğrudan açılmaz. API tarafında TicketCreateRequest ve TicketResponse
 * gibi DTO modelleri kullanılır. Ticket entity ise veritabanı modeli olarak içeride tutulur.
 *
 * Arama akışındaki yeri:
 * Ticket entity -> PostgreSQL tickets tablosu
 * Ticket entity -> TicketSearchDocument -> Meilisearch tickets index
 */
@Entity
@Table(name = "tickets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ticket {

    /**
     * Ticket kaydının benzersiz ID değeridir.
     *
     * GenerationType.IDENTITY kullanıldığı için ID değeri PostgreSQL tarafından
     * otomatik üretilir.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Ticket başlığıdır.
     *
     * Sorunu veya talebi kısa şekilde ifade eder.
     * Free text search açısından en önemli alanlardan biridir.
     */
    @Column(nullable = false)
    private String title;

    /**
     * Ticket açıklamasıdır.
     *
     * Kullanıcının yaşadığı problemi veya talebi daha detaylı anlatır.
     * Uzun metin içerebileceği için length değeri 2000 olarak belirlenmiştir.
     */
    @Column(nullable = false, length = 2000)
    private String description;

    /**
     * Ticket kategorisidir.
     *
     * EnumType.STRING kullanılmıştır. Böylece veritabanında enum değerleri sayı olarak değil,
     * NETWORK, EMAIL, DATABASE gibi okunabilir string değerler olarak saklanır.
     *
     * Bu tercih, enum sıralaması değişse bile veritabanındaki anlamın bozulmasını engeller.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TicketCategory category;

    /**
     * Ticket öncelik seviyesidir.
     *
     * LOW, MEDIUM, HIGH veya CRITICAL gibi değerler alabilir.
     * Arama sonuçlarını filtrelemek için de kullanılabilir.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TicketPriority priority;

    /**
     * Ticket durum bilgisidir.
     *
     * OPEN, IN_PROGRESS, RESOLVED veya CLOSED gibi değerler alabilir.
     * Yeni ticketlarda varsayılan olarak OPEN atanır.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TicketStatus status;

    /**
     * Ticket ile ilişkili anahtar kelimeleri veya etiketleri taşır.
     *
     * Tags alanı, free text search kalitesini artırmak için kullanılır.
     * Örneğin "vpn, bağlantı, network" gibi etiketler, ilgili ticket'ın daha kolay
     * bulunmasını sağlar.
     */
    @Column(length = 500)
    private String tags;

    /**
     * Ticket kaydının oluşturulma zamanıdır.
     *
     * updatable = false olduğu için kayıt oluşturulduktan sonra bu alan güncellenmez.
     * Değer, onCreate() metodu içinde otomatik atanır.
     */
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Ticket kaydının son güncellenme zamanıdır.
     *
     * Kayıt her güncellendiğinde onUpdate() metodu tarafından otomatik atanır.
     */
    private LocalDateTime updatedAt;

    /**
     * Entity ilk kez veritabanına kaydedilmeden hemen önce çalışır.
     *
     * Bu metot sayesinde:
     * - createdAt otomatik atanır.
     * - status boş gönderildiyse varsayılan olarak OPEN yapılır.
     * - priority boş gönderildiyse varsayılan olarak MEDIUM yapılır.
     *
     * Böylece API request içinde status veya priority verilmemiş olsa bile veritabanına
     * null değer gitmesi engellenir.
     */
    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();

        if (this.status == null) {
            this.status = TicketStatus.OPEN;
        }

        if (this.priority == null) {
            this.priority = TicketPriority.MEDIUM;
        }
    }

    /**
     * Entity veritabanında güncellenmeden hemen önce çalışır.
     *
     * Bu metot, updatedAt alanını otomatik olarak güncel zamana çeker.
     */
    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
