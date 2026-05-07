package com.recepoztrk.freetextsearch.entity;

/**
 * Ticket kayıtlarının durum bilgisini temsil eden enum sınıfıdır.
 *
 * Bu enum, bir ticket'ın destek sürecindeki mevcut aşamasını belirtmek için kullanılır.
 * Gerçek ticket sistemlerinde status bilgisi, bir sorunun yeni açıldığını, üzerinde
 * çalışıldığını, çözüldüğünü veya tamamen kapatıldığını takip etmek için kullanılır.
 *
 * Projedeki rolü:
 * - Ticket yaşam döngüsünü temsil etmek
 * - PostgreSQL tarafında status alanını kontrollü değerlerle tutmak
 * - Meilisearch ve PostgreSQL FTS aramalarında status filtresi olarak kullanılmak
 *
 * Örnek kullanım:
 * Kullanıcı yalnızca açık ticketlar içinde arama yapmak isterse status = OPEN filtresi
 * kullanılabilir.
 */
public enum TicketStatus {

    /**
     * Yeni açılmış ve henüz üzerinde çalışılmaya başlanmamış ticketları temsil eder.
     *
     * Ticket oluşturulurken status boş gelirse projede varsayılan değer olarak OPEN atanır.
     */
    OPEN,

    /**
     * Destek veya teknik ekip tarafından incelenen, çözüm süreci devam eden ticketları temsil eder.
     */
    IN_PROGRESS,

    /**
     * Sorunun çözüldüğü ancak süreçsel olarak tamamen kapatılmamış ticketları temsil eder.
     */
    RESOLVED,

    /**
     * Çözüm süreci tamamlanmış ve artık aktif işlem gerektirmeyen ticketları temsil eder.
     */
    CLOSED
}