package com.recepoztrk.freetextsearch.service;

import com.recepoztrk.freetextsearch.dto.TicketCreateRequest;
import com.recepoztrk.freetextsearch.dto.TicketResponse;
import com.recepoztrk.freetextsearch.entity.Ticket;
import com.recepoztrk.freetextsearch.entity.TicketPriority;
import com.recepoztrk.freetextsearch.entity.TicketStatus;
import com.recepoztrk.freetextsearch.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Ticket işlemlerine ait temel iş mantığını yöneten servis sınıfıdır.
 *
 * Bu sınıf, controller katmanından gelen ticket oluşturma ve listeleme isteklerini işler.
 * API'den gelen DTO modellerini Ticket entity'sine dönüştürür, repository üzerinden
 * PostgreSQL'e kaydeder ve dış API'ye dönecek TicketResponse modelini oluşturur.
 *
 * Projedeki rolü:
 * - Yeni ticket oluşturmak
 * - Tüm ticket kayıtlarını listelemek
 * - ID'ye göre tekil ticket getirmek
 * - Ticket entity'sini TicketResponse DTO'suna dönüştürmek
 *
 * Mimari not:
 * Controller katmanı HTTP request/response ile ilgilenir.
 * Repository katmanı veritabanı erişimi sağlar.
 * Bu servis ise ikisi arasındaki iş mantığını taşır.
 *
 * Akış:
 * TicketCreateRequest -> TicketService -> Ticket entity -> TicketRepository -> PostgreSQL
 * PostgreSQL -> Ticket entity -> TicketService -> TicketResponse -> API response
 */
@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;

    /**
     * Yeni bir ticket kaydı oluşturur.
     *
     * API'den gelen TicketCreateRequest DTO'su, burada Ticket entity'sine dönüştürülür.
     * Priority veya status alanları request içinde boş gelirse varsayılan değerler atanır:
     * - priority: MEDIUM
     * - status: OPEN
     *
     * Oluşturulan Ticket entity, TicketRepository üzerinden PostgreSQL'e kaydedilir.
     * Kayıt sonrası dış API'ye TicketResponse DTO'su döndürülür.
     *
     * Not:
     * Bu PoC'de yeni ticket PostgreSQL'e kaydedilir; ancak Meilisearch'e otomatik olarak
     * indexlenmez. Meilisearch index'inin güncellenmesi için /api/search/reindex endpointi
     * manuel olarak çağrılır. Production senaryoda bu işlem otomatik veya event-driven
     * şekilde yapılmalıdır.
     *
     * @param request API'den gelen yeni ticket oluşturma isteği
     * @return Oluşturulan ticket kaydının response modeli
     */
    public TicketResponse createTicket(TicketCreateRequest request) {
        Ticket ticket = Ticket.builder()
                .title(request.title())
                .description(request.description())
                .category(request.category())
                .priority(request.priority() != null ? request.priority() : TicketPriority.MEDIUM)
                .status(request.status() != null ? request.status() : TicketStatus.OPEN)
                .tags(request.tags())
                .build();

        Ticket savedTicket = ticketRepository.save(ticket);

        return toResponse(savedTicket);
    }

    /**
     * PostgreSQL'de bulunan tüm ticket kayıtlarını listeler.
     *
     * Repository'den dönen Ticket entity listesi doğrudan API'ye verilmez.
     * Her entity, TicketResponse DTO'suna dönüştürülerek dışarı döndürülür.
     *
     * @return Tüm ticket kayıtlarının response listesi
     */
    public List<TicketResponse> getAllTickets() {
        return ticketRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * ID değerine göre tekil ticket kaydını getirir.
     *
     * Eğer verilen ID ile eşleşen ticket bulunamazsa 404 NOT_FOUND hatası döndürülür.
     * Bu sayede API istemcisi, olmayan bir ticket istendiğinde açık bir hata cevabı alır.
     *
     * @param id Getirilecek ticket kaydının ID değeri
     * @return Bulunan ticket kaydının response modeli
     */
    public TicketResponse getTicketById(Long id) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Ticket not found with id: " + id
                ));

        return toResponse(ticket);
    }

    /**
     * Ticket entity'sini API dışına döndürülecek TicketResponse DTO'suna dönüştürür.
     *
     * Bu dönüşüm sayesinde veritabanı modeli doğrudan dış API'ye açılmaz.
     * Entity ile response modeli birbirinden ayrılmış olur.
     *
     * @param ticket PostgreSQL tarafındaki Ticket entity nesnesi
     * @return API response olarak döndürülecek TicketResponse modeli
     */
    private TicketResponse toResponse(Ticket ticket) {
        return new TicketResponse(
                ticket.getId(),
                ticket.getTitle(),
                ticket.getDescription(),
                ticket.getCategory(),
                ticket.getPriority(),
                ticket.getStatus(),
                ticket.getTags(),
                ticket.getCreatedAt(),
                ticket.getUpdatedAt()
        );
    }
}