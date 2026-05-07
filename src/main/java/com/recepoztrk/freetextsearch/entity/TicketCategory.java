package com.recepoztrk.freetextsearch.entity;

/**
 * Ticket kayıtlarının konu/kategori bilgisini temsil eden enum sınıfıdır.
 *
 * Bu enum, bir ticket'ın hangi problem alanına ait olduğunu belirtmek için kullanılır.
 * Örneğin ağ problemi, e-posta problemi, kimlik doğrulama problemi veya veritabanı hatası
 * gibi farklı ticket türleri bu kategori değerleriyle sınıflandırılır.
 *
 * Projedeki rolü:
 * - Ticket kayıtlarını konu alanına göre sınıflandırmak
 * - PostgreSQL tarafında category alanını kontrollü değerlerle tutmak
 * - Meilisearch ve PostgreSQL FTS aramalarında category filtresi olarak kullanılmak
 *
 * Örnek kullanım:
 * Kullanıcı "vpn bağlantı" gibi bir sorgu gönderdiğinde NETWORK kategorisindeki
 * ticketlar filtrelenebilir veya öncelikli olarak incelenebilir.
 */
public enum TicketCategory {

    /**
     * Ağ, VPN, DNS, gateway, bağlantı ve network erişim problemlerini temsil eder.
     */
    NETWORK,

    /**
     * E-posta, SMTP, mail gönderme/alma ve spam gibi problemleri temsil eder.
     */
    EMAIL,

    /**
     * Login, şifre, parola, 2FA, yetki ve oturum problemlerini temsil eder.
     */
    AUTHENTICATION,

    /**
     * Fatura, ödeme, tahsilat ve müşteri paneli ödeme problemlerini temsil eder.
     */
    BILLING,

    /**
     * Mobil uygulama, bildirim, uygulama açılışı ve mobil performans problemlerini temsil eder.
     */
    MOBILE_APP,

    /**
     * PostgreSQL, SQL, connection pool, backup ve database performans problemlerini temsil eder.
     */
    DATABASE,

    /**
     * Backend servis hataları, 500 hataları, monitoring, API latency ve sistemsel hataları temsil eder.
     */
    SYSTEM_ERROR,

    /**
     * Belirli bir kategoriye doğrudan girmeyen genel sorunları temsil eder.
     */
    GENERAL
}