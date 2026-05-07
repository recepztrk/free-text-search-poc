package com.recepoztrk.freetextsearch.controller;

import com.recepoztrk.freetextsearch.dto.TicketCreateRequest;
import com.recepoztrk.freetextsearch.dto.TicketResponse;
import com.recepoztrk.freetextsearch.service.TicketService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Ticket kayıtları için REST API endpointlerini sağlayan controller sınıfıdır.
 *
 * Bu controller, ticket oluşturma ve ticket kayıtlarını görüntüleme işlemlerini
 * HTTP endpointleri üzerinden dış dünyaya açar. İş mantığını doğrudan içermez;
 * gelen requestleri TicketService sınıfına iletir.
 *
 * Projedeki rolü:
 * - Yeni ticket oluşturma endpointini sağlamak
 * - Tüm ticket kayıtlarını listelemek
 * - ID'ye göre tekil ticket kaydı getirmek
 * - Swagger UI üzerinde ticket işlemlerini görünür hale getirmek
 *
 * Mimari not:
 * Controller katmanı yalnızca HTTP request/response yönetiminden sorumludur.
 * Ticket oluşturma, entity dönüşümü ve veritabanı erişimi TicketService ve
 * TicketRepository katmanlarında gerçekleştirilir.
 *
 * Base path:
 * /api/tickets
 */
@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
@Tag(name = "Tickets", description = "Ticket oluşturma ve listeleme endpointleri")
public class TicketController {

    private final TicketService ticketService;

    /**
     * Yeni bir ticket oluşturur.
     *
     * API istemcisinden gelen TicketCreateRequest doğrulanır ve TicketService'e iletilir.
     * Başarılı kayıt sonrasında HTTP 201 CREATED status kodu ile oluşturulan ticket
     * bilgisi döndürülür.
     *
     * Endpoint:
     * POST /api/tickets
     *
     * @param request Yeni ticket oluşturma isteği
     * @return Oluşturulan ticket kaydı
     */
    @PostMapping
    public ResponseEntity<TicketResponse> createTicket(@Valid @RequestBody TicketCreateRequest request) {
        TicketResponse response = ticketService.createTicket(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * PostgreSQL'de kayıtlı tüm ticketları listeler.
     *
     * Bu endpoint demo sırasında mevcut sample ticket verilerini görmek için de kullanılır.
     *
     * Endpoint:
     * GET /api/tickets
     *
     * @return Ticket response listesi
     */
    @GetMapping
    public List<TicketResponse> getAllTickets() {
        return ticketService.getAllTickets();
    }

    /**
     * ID değerine göre tekil ticket kaydı getirir.
     *
     * Eğer verilen ID ile eşleşen ticket yoksa TicketService tarafında 404 NOT_FOUND
     * hatası üretilir.
     *
     * Endpoint:
     * GET /api/tickets/{id}
     *
     * @param id Getirilecek ticket kaydının ID değeri
     * @return İlgili ticket response modeli
     */
    @GetMapping("/{id}")
    public TicketResponse getTicketById(@PathVariable Long id) {
        return ticketService.getTicketById(id);
    }
}