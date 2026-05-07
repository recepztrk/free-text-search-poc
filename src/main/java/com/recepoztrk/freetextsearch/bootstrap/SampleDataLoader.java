package com.recepoztrk.freetextsearch.bootstrap;

import com.recepoztrk.freetextsearch.entity.Ticket;
import com.recepoztrk.freetextsearch.entity.TicketCategory;
import com.recepoztrk.freetextsearch.entity.TicketPriority;
import com.recepoztrk.freetextsearch.entity.TicketStatus;
import com.recepoztrk.freetextsearch.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Uygulama başlatıldığında demo amaçlı örnek ticket verilerini PostgreSQL'e yükleyen sınıftır.
 *
 * Bu sınıf Spring Boot'un CommandLineRunner mekanizmasını kullanır. Uygulama ayağa kalktıktan
 * hemen sonra run() metodu çalışır ve önceden hazırlanmış sample ticket kayıtları veritabanına eklenir.
 *
 * Projedeki rolü:
 * - Free text search demo senaryosu için örnek ticket verileri oluşturmak
 * - NETWORK, EMAIL, AUTHENTICATION, BILLING, MOBILE_APP, DATABASE, SYSTEM_ERROR ve GENERAL
 *   gibi farklı kategorilerde arama yapılabilecek veri sağlamak
 * - Meilisearch ve PostgreSQL FTS karşılaştırmaları için yeterli test datası üretmek
 * - Aynı sample ticketların uygulama her başladığında tekrar tekrar eklenmesini engellemek
 *
 * Mimari not:
 * Bu sınıf production veri yükleme mekanizması değildir. Yalnızca PoC/demo sürecinde,
 * arama endpointlerinin anlamlı veri üzerinde test edilebilmesi için kullanılır.
 *
 * Akış:
 * Uygulama başlar
 *      ↓
 * SampleDataLoader.run() çalışır
 *      ↓
 * Örnek Ticket listesi hazırlanır
 *      ↓
 * Daha önce eklenmemiş ticketlar belirlenir
 *      ↓
 * Eksik kayıtlar PostgreSQL'e kaydedilir
 */

@Component
@RequiredArgsConstructor
public class SampleDataLoader implements CommandLineRunner {

    private final TicketRepository ticketRepository;

    /**
     * Spring Boot uygulaması başladıktan sonra otomatik çalışan metottur.
     *
     * Bu metot içinde demo senaryoları için hazırlanmış örnek ticket kayıtları oluşturulur.
     * Kayıtlar farklı kategori, öncelik, durum ve etiket kombinasyonları içerir.
     *
     * Bu sayede aşağıdaki gibi sorgular test edilebilir:
     * - "vpn bağlantı"
     * - "baglanti kopuyo"
     * - "mail gelmiyor"
     * - "database hata"
     * - "fatura ödeme"
     * - "mobil uygulama"
     *
     * Not:
     * Buradaki ticketlar gerçek kullanıcı verisi değildir. Search motorlarını test etmek için
     * hazırlanmış kontrollü sample data kayıtlarıdır.
     *
     * @param args Uygulama başlatılırken komut satırından gelen argümanlar
     */

    @Override
    public void run(String... args) {

        // Demo ve test amaçlı kullanılacak örnek ticket kayıtları.
        // Bu kayıtlar farklı search senaryolarını gösterebilmek için çeşitli kategorilere ayrılmıştır.
        List<Ticket> tickets = List.of(
                Ticket.builder()
                        .title("VPN bağlantısı kopuyor")
                        .description("Kullanıcı uzaktan bağlantı sırasında VPN bağlantısının sık sık kesildiğini bildiriyor.")
                        .category(TicketCategory.NETWORK)
                        .priority(TicketPriority.HIGH)
                        .status(TicketStatus.OPEN)
                        .tags("vpn, bağlantı, network, uzaktan erişim")
                        .build(),

                Ticket.builder()
                        .title("Mail gelmiyor")
                        .description("Kullanıcı kurumsal e-posta hesabına gelen maillerin gecikmeli ulaştığını belirtiyor.")
                        .category(TicketCategory.EMAIL)
                        .priority(TicketPriority.MEDIUM)
                        .status(TicketStatus.OPEN)
                        .tags("mail, eposta, gecikme, inbox")
                        .build(),

                Ticket.builder()
                        .title("Şifre sıfırlama talebi")
                        .description("Kullanıcı sisteme giriş yapamadığını ve hesabı için yeni şifre oluşturmak istediğini söylüyor.")
                        .category(TicketCategory.AUTHENTICATION)
                        .priority(TicketPriority.LOW)
                        .status(TicketStatus.RESOLVED)
                        .tags("şifre, parola, login, authentication")
                        .build(),

                Ticket.builder()
                        .title("Fatura görüntülenmiyor")
                        .description("Müşteri panelinde son dönem faturasının görüntülenemediği raporlandı.")
                        .category(TicketCategory.BILLING)
                        .priority(TicketPriority.MEDIUM)
                        .status(TicketStatus.IN_PROGRESS)
                        .tags("fatura, ödeme, billing, müşteri paneli")
                        .build(),

                Ticket.builder()
                        .title("Mobil uygulama açılmıyor")
                        .description("Kullanıcı mobil uygulamanın açılış ekranında takıldığını ve uygulamaya giriş yapamadığını bildiriyor.")
                        .category(TicketCategory.MOBILE_APP)
                        .priority(TicketPriority.HIGH)
                        .status(TicketStatus.OPEN)
                        .tags("mobil, uygulama, giriş, açılış ekranı")
                        .build(),

                Ticket.builder()
                        .title("Veritabanı bağlantı hatası")
                        .description("Servis loglarında PostgreSQL bağlantı zaman aşımı hataları gözlemlendi.")
                        .category(TicketCategory.DATABASE)
                        .priority(TicketPriority.CRITICAL)
                        .status(TicketStatus.IN_PROGRESS)
                        .tags("database, postgresql, timeout, bağlantı")
                        .build(),

                Ticket.builder()
                        .title("Sistem giriş hatası")
                        .description("Bazı kullanıcılar kullanıcı adı ve parola doğru olmasına rağmen sisteme giriş yapamıyor.")
                        .category(TicketCategory.AUTHENTICATION)
                        .priority(TicketPriority.HIGH)
                        .status(TicketStatus.OPEN)
                        .tags("login, giriş, kullanıcı, parola")
                        .build(),

                Ticket.builder()
                        .title("Ağ bağlantısı yavaş")
                        .description("Ofis içi bağlantılarda dosya transferlerinin normalden yavaş olduğu bildirildi.")
                        .category(TicketCategory.NETWORK)
                        .priority(TicketPriority.MEDIUM)
                        .status(TicketStatus.OPEN)
                        .tags("ağ, network, yavaşlık, dosya transferi")
                        .build(),

                Ticket.builder()
                        .title("E-posta gönderilemiyor")
                        .description("Kullanıcı dış alıcılara e-posta gönderirken SMTP hatası aldığını belirtiyor.")
                        .category(TicketCategory.EMAIL)
                        .priority(TicketPriority.HIGH)
                        .status(TicketStatus.IN_PROGRESS)
                        .tags("smtp, mail, gönderim, eposta")
                        .build(),

                Ticket.builder()
                        .title("Mobil bildirimler gelmiyor")
                        .description("Mobil uygulamada push notification bildirimlerinin bazı cihazlara ulaşmadığı gözlemlendi.")
                        .category(TicketCategory.MOBILE_APP)
                        .priority(TicketPriority.MEDIUM)
                        .status(TicketStatus.OPEN)
                        .tags("mobil, bildirim, push notification")
                        .build(),

                Ticket.builder()
                        .title("Ödeme işlemi başarısız")
                        .description("Kullanıcı ödeme adımında işlem başarısız mesajı aldığını ve ödeme kaydının oluşmadığını bildiriyor.")
                        .category(TicketCategory.BILLING)
                        .priority(TicketPriority.HIGH)
                        .status(TicketStatus.OPEN)
                        .tags("ödeme, fatura, transaction, billing")
                        .build(),

                Ticket.builder()
                        .title("Sunucu CPU kullanımı yüksek")
                        .description("Monitoring ekranında uygulama sunucusunda CPU kullanımının uzun süre yüksek kaldığı görüldü.")
                        .category(TicketCategory.SYSTEM_ERROR)
                        .priority(TicketPriority.CRITICAL)
                        .status(TicketStatus.IN_PROGRESS)
                        .tags("cpu, sunucu, monitoring, performans")
                        .build(),

                Ticket.builder()
                        .title("Kullanıcı hesabı kilitlendi")
                        .description("Yanlış parola denemeleri sonrası kullanıcı hesabı kilitlenmiş durumda.")
                        .category(TicketCategory.AUTHENTICATION)
                        .priority(TicketPriority.MEDIUM)
                        .status(TicketStatus.OPEN)
                        .tags("hesap, kilit, parola, authentication")
                        .build(),

                Ticket.builder()
                        .title("VPN bağlantısı yavaş")
                        .description("Kullanıcı VPN bağlantısının kurulduğunu ancak bağlantı hızının çok düşük olduğunu belirtiyor.")
                        .category(TicketCategory.NETWORK)
                        .priority(TicketPriority.MEDIUM)
                        .status(TicketStatus.OPEN)
                        .tags("vpn, yavaş, network, bağlantı")
                        .build(),

                Ticket.builder()
                        .title("Database migration hatası")
                        .description("Yeni sürüm geçişinde migration script çalışırken tablo alanı uyuşmazlığı hatası oluştu.")
                        .category(TicketCategory.DATABASE)
                        .priority(TicketPriority.CRITICAL)
                        .status(TicketStatus.OPEN)
                        .tags("database, migration, schema, hata")
                        .build(),

                Ticket.builder()
                        .title("Kurumsal portal yavaş açılıyor")
                        .description("Kullanıcılar kurumsal portal ana sayfasının normalden uzun sürede açıldığını bildiriyor.")
                        .category(TicketCategory.SYSTEM_ERROR)
                        .priority(TicketPriority.HIGH)
                        .status(TicketStatus.IN_PROGRESS)
                        .tags("portal, performans, yavaşlık, sistem")
                        .build(),

                Ticket.builder()
                        .title("Mail kutusu dolu uyarısı")
                        .description("Kullanıcı e-posta gönderirken posta kutusu kotasının dolu olduğuna dair uyarı alıyor.")
                        .category(TicketCategory.EMAIL)
                        .priority(TicketPriority.LOW)
                        .status(TicketStatus.RESOLVED)
                        .tags("mail, kota, posta kutusu, eposta")
                        .build(),

                Ticket.builder()
                        .title("Mobil uygulamada oturum kapanıyor")
                        .description("Kullanıcı mobil uygulamada kısa süre işlem yapmadığında oturumunun beklenmedik şekilde kapandığını bildiriyor.")
                        .category(TicketCategory.MOBILE_APP)
                        .priority(TicketPriority.MEDIUM)
                        .status(TicketStatus.OPEN)
                        .tags("mobil, oturum, session, logout")
                        .build(),

                Ticket.builder()
                        .title("Genel performans problemi")
                        .description("Bazı kullanıcılar sistem genelinde ekran geçişlerinin yavaşladığını raporladı.")
                        .category(TicketCategory.GENERAL)
                        .priority(TicketPriority.MEDIUM)
                        .status(TicketStatus.OPEN)
                        .tags("performans, genel, yavaşlık")
                        .build(),

                Ticket.builder()
                        .title("Fatura ödeme geçmişi eksik")
                        .description("Müşteri panelinde önceki aylara ait ödeme geçmişi eksik listeleniyor.")
                        .category(TicketCategory.BILLING)
                        .priority(TicketPriority.MEDIUM)
                        .status(TicketStatus.OPEN)
                        .tags("fatura, ödeme geçmişi, müşteri paneli")
                        .build(),

                Ticket.builder()
                        .title("VPN kimlik doğrulama hatası")
                        .description("Kullanıcı VPN bağlantısı kurarken kimlik doğrulama başarısız uyarısı aldığını bildiriyor.")
                        .category(TicketCategory.NETWORK)
                        .priority(TicketPriority.HIGH)
                        .status(TicketStatus.OPEN)
                        .tags("vpn, authentication, kimlik doğrulama, bağlantı")
                        .build(),

                Ticket.builder()
                        .title("VPN bağlantısı zaman aşımına düşüyor")
                        .description("Uzak erişim sırasında VPN oturumu belirli aralıklarla timeout hatası veriyor.")
                        .category(TicketCategory.NETWORK)
                        .priority(TicketPriority.HIGH)
                        .status(TicketStatus.IN_PROGRESS)
                        .tags("vpn, timeout, uzaktan erişim, bağlantı")
                        .build(),

                Ticket.builder()
                        .title("Kablosuz ağ bağlantısı kesiliyor")
                        .description("Ofis içerisindeki bazı kullanıcılar Wi-Fi bağlantısının kısa aralıklarla koptuğunu belirtiyor.")
                        .category(TicketCategory.NETWORK)
                        .priority(TicketPriority.MEDIUM)
                        .status(TicketStatus.OPEN)
                        .tags("wifi, kablosuz ağ, bağlantı, kopma")
                        .build(),

                Ticket.builder()
                        .title("Ağ geçidi yanıt vermiyor")
                        .description("Bazı istemciler varsayılan gateway üzerinden dış ağa erişemiyor.")
                        .category(TicketCategory.NETWORK)
                        .priority(TicketPriority.CRITICAL)
                        .status(TicketStatus.IN_PROGRESS)
                        .tags("gateway, network, erişim, ağ")
                        .build(),

                Ticket.builder()
                        .title("DNS çözümleme hatası")
                        .description("Kullanıcılar bazı servis adreslerine erişirken DNS çözümleme hatası alıyor.")
                        .category(TicketCategory.NETWORK)
                        .priority(TicketPriority.HIGH)
                        .status(TicketStatus.OPEN)
                        .tags("dns, network, domain, çözümleme")
                        .build(),

                Ticket.builder()
                        .title("Gelen e-postalar spam klasörüne düşüyor")
                        .description("Kurumsal e-posta sisteminde güvenilir kaynaklardan gelen mailler spam klasörüne taşınıyor.")
                        .category(TicketCategory.EMAIL)
                        .priority(TicketPriority.MEDIUM)
                        .status(TicketStatus.OPEN)
                        .tags("mail, spam, eposta, filtre")
                        .build(),

                Ticket.builder()
                        .title("E-posta ekleri açılmıyor")
                        .description("Kullanıcı gelen e-postalardaki PDF ve Excel eklerini açamadığını bildiriyor.")
                        .category(TicketCategory.EMAIL)
                        .priority(TicketPriority.MEDIUM)
                        .status(TicketStatus.OPEN)
                        .tags("mail, ek, attachment, pdf, excel")
                        .build(),

                Ticket.builder()
                        .title("SMTP sunucusu bağlantı hatası")
                        .description("Mail gönderim servisinde SMTP sunucusuna bağlantı sırasında hata oluşuyor.")
                        .category(TicketCategory.EMAIL)
                        .priority(TicketPriority.HIGH)
                        .status(TicketStatus.IN_PROGRESS)
                        .tags("smtp, mail, sunucu, bağlantı")
                        .build(),

                Ticket.builder()
                        .title("Mail arama sonuçları eksik geliyor")
                        .description("Kullanıcı e-posta arama ekranında bazı eski maillerin sonuçlarda görünmediğini belirtiyor.")
                        .category(TicketCategory.EMAIL)
                        .priority(TicketPriority.LOW)
                        .status(TicketStatus.OPEN)
                        .tags("mail, arama, eposta, indeks")
                        .build(),

                Ticket.builder()
                        .title("Kullanıcı iki faktörlü doğrulama kodu alamıyor")
                        .description("Kullanıcı giriş sırasında SMS veya e-posta ile doğrulama kodunun gelmediğini bildiriyor.")
                        .category(TicketCategory.AUTHENTICATION)
                        .priority(TicketPriority.HIGH)
                        .status(TicketStatus.OPEN)
                        .tags("2fa, doğrulama, sms, login, authentication")
                        .build(),

                Ticket.builder()
                        .title("Login ekranı sürekli yenileniyor")
                        .description("Kullanıcı bilgilerini girdikten sonra giriş ekranı yeniden yükleniyor ve oturum açılamıyor.")
                        .category(TicketCategory.AUTHENTICATION)
                        .priority(TicketPriority.HIGH)
                        .status(TicketStatus.IN_PROGRESS)
                        .tags("login, giriş, session, authentication")
                        .build(),

                Ticket.builder()
                        .title("Parola değiştirme bağlantısı süresi dolmuş")
                        .description("Kullanıcı parola sıfırlama e-postasındaki bağlantının geçersiz olduğunu bildiriyor.")
                        .category(TicketCategory.AUTHENTICATION)
                        .priority(TicketPriority.MEDIUM)
                        .status(TicketStatus.OPEN)
                        .tags("parola, şifre, reset, bağlantı")
                        .build(),

                Ticket.builder()
                        .title("Yetkisiz erişim uyarısı")
                        .description("Kullanıcı yetkili olduğu modüle giriş yaparken yetkisiz erişim hatası alıyor.")
                        .category(TicketCategory.AUTHENTICATION)
                        .priority(TicketPriority.HIGH)
                        .status(TicketStatus.OPEN)
                        .tags("yetki, erişim, authorization, kullanıcı")
                        .build(),

                Ticket.builder()
                        .title("Fatura indirme işlemi başarısız")
                        .description("Müşteri panelinde fatura PDF olarak indirilmeye çalışıldığında hata oluşuyor.")
                        .category(TicketCategory.BILLING)
                        .priority(TicketPriority.MEDIUM)
                        .status(TicketStatus.OPEN)
                        .tags("fatura, pdf, indirme, billing")
                        .build(),

                Ticket.builder()
                        .title("Ödeme onayı sisteme düşmüyor")
                        .description("Kullanıcı ödeme yapmasına rağmen ödeme durumu panelde güncellenmiyor.")
                        .category(TicketCategory.BILLING)
                        .priority(TicketPriority.HIGH)
                        .status(TicketStatus.IN_PROGRESS)
                        .tags("ödeme, onay, transaction, billing")
                        .build(),

                Ticket.builder()
                        .title("Yanlış fatura tutarı görüntüleniyor")
                        .description("Müşteri panelinde son faturanın toplam tutarı beklenen değerden farklı görünüyor.")
                        .category(TicketCategory.BILLING)
                        .priority(TicketPriority.CRITICAL)
                        .status(TicketStatus.OPEN)
                        .tags("fatura, tutar, ödeme, müşteri paneli")
                        .build(),

                Ticket.builder()
                        .title("Mobil uygulamada bildirim sesi gelmiyor")
                        .description("Bildirimler ekrana düşüyor ancak mobil cihazda bildirim sesi çalmıyor.")
                        .category(TicketCategory.MOBILE_APP)
                        .priority(TicketPriority.LOW)
                        .status(TicketStatus.OPEN)
                        .tags("mobil, bildirim, ses, notification")
                        .build(),

                Ticket.builder()
                        .title("Mobil uygulama profil ekranında hata veriyor")
                        .description("Kullanıcı profil bilgilerini görüntülemek istediğinde uygulama hata ekranına düşüyor.")
                        .category(TicketCategory.MOBILE_APP)
                        .priority(TicketPriority.MEDIUM)
                        .status(TicketStatus.IN_PROGRESS)
                        .tags("mobil, profil, hata, uygulama")
                        .build(),

                Ticket.builder()
                        .title("Mobil uygulama güncelleme sonrası yavaşladı")
                        .description("Son mobil uygulama güncellemesinden sonra ekran geçişlerinde belirgin yavaşlık oluştu.")
                        .category(TicketCategory.MOBILE_APP)
                        .priority(TicketPriority.HIGH)
                        .status(TicketStatus.OPEN)
                        .tags("mobil, performans, güncelleme, yavaşlık")
                        .build(),

                Ticket.builder()
                        .title("Veritabanı sorguları yavaş çalışıyor")
                        .description("Raporlama ekranlarında çalışan bazı SQL sorgularının yanıt süresi ciddi şekilde arttı.")
                        .category(TicketCategory.DATABASE)
                        .priority(TicketPriority.HIGH)
                        .status(TicketStatus.IN_PROGRESS)
                        .tags("database, sql, performans, sorgu")
                        .build(),

                Ticket.builder()
                        .title("PostgreSQL disk kullanımı arttı")
                        .description("Veritabanı sunucusunda disk kullanımının kritik seviyeye yaklaştığı gözlemlendi.")
                        .category(TicketCategory.DATABASE)
                        .priority(TicketPriority.CRITICAL)
                        .status(TicketStatus.OPEN)
                        .tags("postgresql, disk, database, kapasite")
                        .build(),

                Ticket.builder()
                        .title("Database backup işlemi tamamlanmadı")
                        .description("Gece çalışan yedekleme görevi hata alarak tamamlanmadan sonlandı.")
                        .category(TicketCategory.DATABASE)
                        .priority(TicketPriority.CRITICAL)
                        .status(TicketStatus.IN_PROGRESS)
                        .tags("database, backup, yedekleme, hata")
                        .build(),

                Ticket.builder()
                        .title("Bağlantı havuzu doldu")
                        .description("Uygulama loglarında database connection pool limitine ulaşıldığı görülüyor.")
                        .category(TicketCategory.DATABASE)
                        .priority(TicketPriority.HIGH)
                        .status(TicketStatus.OPEN)
                        .tags("connection pool, database, bağlantı, hikari")
                        .build(),

                Ticket.builder()
                        .title("API yanıt süresi yükseldi")
                        .description("Monitoring ekranlarında bazı API endpointlerinin yanıt süresinin arttığı gözlemlendi.")
                        .category(TicketCategory.SYSTEM_ERROR)
                        .priority(TicketPriority.HIGH)
                        .status(TicketStatus.IN_PROGRESS)
                        .tags("api, performans, latency, monitoring")
                        .build(),

                Ticket.builder()
                        .title("Servis 500 internal server error döndürüyor")
                        .description("Bazı kullanıcı işlemlerinde backend servisinden 500 internal server error cevabı dönüyor.")
                        .category(TicketCategory.SYSTEM_ERROR)
                        .priority(TicketPriority.CRITICAL)
                        .status(TicketStatus.OPEN)
                        .tags("500, backend, hata, servis")
                        .build(),

                Ticket.builder()
                        .title("Log kayıtları eksik oluşuyor")
                        .description("Uygulama loglarında bazı isteklerin takip numarası olmadan kaydedildiği fark edildi.")
                        .category(TicketCategory.SYSTEM_ERROR)
                        .priority(TicketPriority.MEDIUM)
                        .status(TicketStatus.OPEN)
                        .tags("log, monitoring, trace, sistem")
                        .build(),

                Ticket.builder()
                        .title("Raporlama ekranı boş geliyor")
                        .description("Kullanıcılar raporlama modülüne girdiklerinde veri yerine boş ekran gördüklerini bildiriyor.")
                        .category(TicketCategory.SYSTEM_ERROR)
                        .priority(TicketPriority.HIGH)
                        .status(TicketStatus.OPEN)
                        .tags("rapor, ekran, veri, sistem")
                        .build(),

                Ticket.builder()
                        .title("Genel sistem yavaşlığı")
                        .description("Farklı modüllerde kullanıcı işlemlerinin normalden uzun sürdüğü raporlandı.")
                        .category(TicketCategory.GENERAL)
                        .priority(TicketPriority.MEDIUM)
                        .status(TicketStatus.OPEN)
                        .tags("genel, performans, yavaşlık, kullanıcı deneyimi")
                        .build(),

                Ticket.builder()
                        .title("Kullanıcı arama ekranında sonuç bulamıyor")
                        .description("Kullanıcı arama kutusuna müşteri adını yazmasına rağmen beklenen kayıtların gelmediğini belirtiyor.")
                        .category(TicketCategory.GENERAL)
                        .priority(TicketPriority.MEDIUM)
                        .status(TicketStatus.OPEN)
                        .tags("arama, kullanıcı, sonuç, genel")
                        .build(),

                Ticket.builder()
                        .title("Dashboard grafik verileri güncellenmiyor")
                        .description("Ana dashboard ekranındaki grafikler son verileri göstermiyor.")
                        .category(TicketCategory.GENERAL)
                        .priority(TicketPriority.MEDIUM)
                        .status(TicketStatus.IN_PROGRESS)
                        .tags("dashboard, grafik, veri, güncelleme")
                        .build()
        );

        // Uygulama her yeniden başlatıldığında aynı sample ticketların tekrar eklenmesini engeller.
        // Title alanı burada basit bir uniqueness kontrolü gibi kullanılmıştır.
        // Eğer aynı title'a sahip ticket zaten varsa tekrar kaydedilmez.
        List<Ticket> missingTickets = tickets.stream()
                .filter(ticket -> !ticketRepository.existsByTitle(ticket.getTitle()))
                .toList();

        // Yalnızca veritabanında eksik olan sample ticketlar kaydedilir.
        // Böylece demo datası korunur ve duplicate kayıt oluşmaz.
        ticketRepository.saveAll(missingTickets);
    }
}
