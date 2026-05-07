package com.recepoztrk.freetextsearch.entity;

/**
 * Ticket kayıtlarının öncelik seviyesini temsil eden enum sınıfıdır.
 *
 * Bu enum, bir ticket'ın operasyonel olarak ne kadar acil veya kritik olduğunu belirtmek
 * için kullanılır. Gerçek destek sistemlerinde priority bilgisi, ticket'ın hangi sırayla
 * ele alınacağını ve hangi SLA seviyesinde değerlendirileceğini belirleyebilir.
 *
 * Projedeki rolü:
 * - Ticket kayıtlarını öncelik seviyesine göre sınıflandırmak
 * - PostgreSQL tarafında priority alanını kontrollü değerlerle tutmak
 * - Meilisearch ve PostgreSQL FTS aramalarında priority filtresi olarak kullanılmak
 *
 * Örnek kullanım:
 * Kullanıcı "database hata" gibi bir sorgu gönderdiğinde yalnızca CRITICAL öncelikli
 * kayıtları görmek için priority filtresi kullanılabilir.
 */
public enum TicketPriority {

    /**
     * Düşük öncelikli, acil müdahale gerektirmeyen ticketları temsil eder.
     */
    LOW,

    /**
     * Orta öncelikli, standart destek sürecinde ele alınabilecek ticketları temsil eder.
     *
     * Ticket oluşturulurken priority boş gelirse projede varsayılan değer olarak MEDIUM atanır.
     */
    MEDIUM,

    /**
     * Yüksek öncelikli, kısa sürede müdahale edilmesi gereken ticketları temsil eder.
     */
    HIGH,

    /**
     * Kritik öncelikli, sistemsel kesinti, yaygın kullanıcı etkisi veya ciddi iş kaybı
     * oluşturabilecek ticketları temsil eder.
     */
    CRITICAL
}