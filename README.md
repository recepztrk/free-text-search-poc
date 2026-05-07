# 2026-Q2-STAJ 
# Free Text Search PoC

## Elasticsearch Alternatifi Olarak Meilisearch Tabanlı Arama Sistemi

Bu proje, bir sistemde **Free Text Search** amacıyla kullanılan **Elasticsearch** için daha sade, daha kolay entegre edilebilir ve düşük operasyonel karmaşıklığa sahip bir alternatifin değerlendirilmesi amacıyla geliştirilmiş bir **Proof of Concept** çalışmasıdır.

Proje kapsamında Elasticsearch alternatifi olarak **Meilisearch** kullanılmıştır. Ayrıca karşılaştırma ve baseline amacıyla **PostgreSQL Full-Text Search** de sisteme eklenmiştir.

Bu proje tam kapsamlı bir ticket/destek talebi yönetim sistemi değildir. Ticket domain’i, free text search senaryosunu gerçekçi şekilde test etmek için seçilmiş örnek veri alanıdır.

---

## Projenin Amacı

Bu PoC çalışmasının temel amacı şu soruya teknik olarak cevap aramaktır:

> Free text search için Elasticsearch yerine Meilisearch kullanılabilir mi ve PostgreSQL Full-Text Search’e göre nasıl sonuçlar üretir?

Bu kapsamda geliştirilen sistem şu yetenekleri sağlar:

- Ticket verilerini PostgreSQL’de tutma
- Ticket verilerini Meilisearch index’ine aktarma
- Meilisearch üzerinden free text search yapma
- PostgreSQL Full-Text Search ile baseline arama yapma
- Aynı sorguyu iki arama motoru üzerinde karşılaştırma
- Typo tolerance ve filtreleme davranışlarını test etme
- Swagger UI üzerinden API endpointlerini görsel olarak test etme

---

## Kullanılan Teknolojiler

| Teknoloji | Kullanım Amacı |
|---|---|
| Java 21 | Backend geliştirme dili |
| Spring Boot 3.5.14 | REST API ve uygulama çatısı |
| Maven | Bağımlılık ve build yönetimi |
| PostgreSQL 16 | Ana veri kaynağı |
| Meilisearch v1.13 | Elasticsearch alternatifi search engine |
| Docker Compose | PostgreSQL ve Meilisearch servislerini çalıştırma |
| Spring Data JPA | Entity-repository tabanlı veri erişimi |
| Spring JDBC | PostgreSQL FTS sorgularını çalıştırma |
| Spring RestClient | Meilisearch REST API entegrasyonu |
| Lombok | Boilerplate kod azaltma |
| Bean Validation | Request doğrulama |
| Swagger / OpenAPI | API dokümantasyonu ve test arayüzü |

---

## Genel Mimari

Proje üç ana bileşen üzerine kuruludur:

```text
Spring Boot API
      |
      |---- PostgreSQL
      |        Ana veri kaynağı
      |
      |---- Meilisearch
               Arama indeksi
```

Genel veri akışı:

```text
Ticket kayıtları PostgreSQL’de tutulur.
        ↓
Reindex endpointi çağrılır.
        ↓
PostgreSQL’deki ticketlar TicketSearchDocument formatına dönüştürülür.
        ↓
Meilisearch tickets index’ine gönderilir.
        ↓
Kullanıcı /api/search endpointine sorgu gönderir.
        ↓
Meilisearch sonuçları relevance sırasına göre döndürür.
```

Bu mimaride PostgreSQL **source of truth** yani ana veri kaynağıdır. Meilisearch ise ana database olarak değil, arama için optimize edilmiş ayrı bir **search index** katmanı olarak kullanılır.

PostgreSQL Full-Text Search ise ayrı bir search engine kullanmadan, PostgreSQL içinde baseline arama yapmak için eklenmiştir.

---

## Teknik Tasarım Kararları

### DTO ve Entity Ayrımı

API’ye gelen veriler doğrudan JPA entity sınıflarıyla alınmamıştır. Bunun yerine request ve response DTO’ları kullanılmıştır.

Örnek:

```text
TicketCreateRequest  → API input modeli
Ticket               → PostgreSQL entity modeli
TicketResponse       → API output modeli
SearchRequest        → Search API input modeli
SearchResponse       → Search API output modeli
```

Bu yaklaşım sayesinde dış API kontratı ile veritabanı modeli birbirinden ayrılmıştır.

---

### TicketSearchDocument Kullanımı

PostgreSQL’deki `Ticket` entity’si doğrudan Meilisearch’e gönderilmemiştir. Bunun yerine arama için gerekli alanları taşıyan ayrı bir model kullanılmıştır:

```text
Ticket entity
      ↓
TicketSearchDocument
      ↓
Meilisearch tickets index
```

Bu ayrımın nedeni, database modeli ile search index modelini birbirinden ayırmaktır. Gerçek sistemlerde entity içinde arama için gereksiz, teknik veya hassas alanlar bulunabilir. Search engine’e yalnızca aranması ve filtrelenmesi gereken alanları göndermek daha kontrollü bir yaklaşımdır.

---

### Meilisearch REST API Entegrasyonu

Projede Meilisearch Java SDK yerine Spring Boot `RestClient` kullanılmıştır.

Bu yaklaşım sayesinde:

- Meilisearch REST API doğrudan çağrılmıştır.
- HTTP request/response akışı daha şeffaf hale gelmiştir.
- SDK bağımlılığına bağlı runtime problemleri azaltılmıştır.
- Meilisearch endpointleri üzerinde daha kontrollü entegrasyon yapılmıştır.

Meilisearch bağlantısı `MeilisearchConfig` sınıfında merkezi olarak tanımlanmıştır.

---

### Meilisearch Index Ayarları

Meilisearch üzerinde `tickets` index’i için arama ve filtreleme davranışı açıkça yapılandırılmıştır.

Aranabilir alanlar:

```text
title
description
tags
category
```

Filtrelenebilir alanlar:

```text
category
priority
status
```

Bu sayede kullanıcı serbest metin sorgusu yazarken title, description, tags ve category alanları üzerinde arama yapılabilir. Aynı zamanda category, priority ve status alanları ile sonuçlar daraltılabilir.

---

### PostgreSQL FTS Baseline

PostgreSQL Full-Text Search tarafında özel SQL sorgusu yazılmıştır. Bu sorguda şu PostgreSQL FTS bileşenleri kullanılmıştır:

```text
to_tsvector
websearch_to_tsquery
@@
ts_rank_cd
```

Kısaca:

- `to_tsvector`: Ticket metinlerini aranabilir dokümana dönüştürür.
- `websearch_to_tsquery`: Kullanıcı sorgusunu PostgreSQL’in anlayacağı query formatına çevirir.
- `@@`: Doküman ile sorgu eşleşmesini kontrol eder.
- `ts_rank_cd`: Sonuçlara PostgreSQL tarafında relevance skoru verir.

PostgreSQL FTS bu projede ana search çözümü değil, Meilisearch sonucunu karşılaştırmak için kullanılan baseline yaklaşımdır.

---

## Proje Klasör Yapısı

```text
com.recepoztrk.freetextsearch
├── bootstrap
│   └── SampleDataLoader
│
├── config
│   ├── MeilisearchConfig
│   └── OpenApiConfig
│
├── controller
│   ├── HealthController
│   ├── TicketController
│   ├── SearchAdminController
│   └── TicketSearchController
│
├── dto
│   ├── TicketCreateRequest
│   ├── TicketResponse
│   ├── SearchRequest
│   ├── SearchResultResponse
│   ├── SearchResponse
│   └── SearchComparisonResponse
│
├── entity
│   ├── Ticket
│   ├── TicketCategory
│   ├── TicketPriority
│   └── TicketStatus
│
├── repository
│   └── TicketRepository
│
├── search
│   ├── MeilisearchTicketIndexer
│   ├── document
│   │   └── TicketSearchDocument
│   └── meilisearch
│       ├── MeilisearchHit
│       └── MeilisearchSearchApiResponse
│
├── service
│   ├── TicketService
│   ├── MeilisearchSearchService
│   ├── PostgresFtsSearchService
│   └── SearchComparisonService
│
└── FreeTextSearchPocApplication
```

---

## Domain Model

Demo senaryosu olarak kurumsal destek talebi / ticket domain’i kullanılmıştır.

Ticket alanları:

```text
id
title
description
category
priority
status
tags
createdAt
updatedAt
```

Kategori değerleri:

```text
NETWORK
EMAIL
AUTHENTICATION
BILLING
MOBILE_APP
DATABASE
SYSTEM_ERROR
GENERAL
```

Priority değerleri:

```text
LOW
MEDIUM
HIGH
CRITICAL
```

Status değerleri:

```text
OPEN
IN_PROGRESS
RESOLVED
CLOSED
```

Bu yapı sayesinde hem serbest metin araması hem de kategori, öncelik ve durum bazlı filtreleme test edilebilmektedir.

---

## Docker Servisleri

Proje PostgreSQL ve Meilisearch servislerini Docker Compose ile çalıştırır.

Servisler:

```text
Spring Boot  → http://localhost:8080
PostgreSQL   → localhost:5433
Meilisearch  → http://localhost:7700
Swagger UI   → http://localhost:8080/swagger-ui.html
```

PostgreSQL host tarafında `5433` portundan çalıştırılmıştır. Bunun nedeni local makinede mevcut olabilecek başka PostgreSQL servisleriyle `5432` port çakışmasını önlemektir.

---

## Kurulum ve Çalıştırma

### 1. Projeyi klonla

```bash
git clone <repo-url>
cd free-text-search-poc
```

### 2. Docker servislerini başlat

```bash
docker compose up -d
```

Çalışan servisleri kontrol etmek için:

```bash
docker compose ps
```

Beklenen containerlar:

```text
fts-postgres
fts-meilisearch
```

### 3. Meilisearch health kontrolü

```bash
curl -H "Authorization: Bearer masterKey" http://localhost:7700/health
```

Beklenen cevap:

```json
{
  "status": "available"
}
```

### 4. Spring Boot uygulamasını çalıştır

IntelliJ IDEA üzerinden:

```text
FreeTextSearchPocApplication → Run
```

veya terminalden:

```bash
./mvnw spring-boot:run
```

Başarılı çalışırsa uygulama `8080` portunda ayağa kalkar.

### 5. Health endpoint kontrolü

```bash
curl http://localhost:8080/api/health
```

Beklenen cevap:

```text
Free Text Search PoC is running
```

---

## Swagger UI

Swagger arayüzüne şu adresten erişilebilir:

```text
http://localhost:8080/swagger-ui.html
```

OpenAPI JSON çıktısı:

```text
http://localhost:8080/v3/api-docs
```

Swagger UI üzerinden ticket endpointleri, search endpointleri, reindex endpointi ve compare endpointi test edilebilir.

---

## API Endpointleri

### Health

| Method | Endpoint | Açıklama |
|---|---|---|
| GET | `/api/health` | Uygulamanın ayakta olup olmadığını kontrol eder |

---

### Ticket API

| Method | Endpoint | Açıklama |
|---|---|---|
| POST | `/api/tickets` | Yeni ticket oluşturur |
| GET | `/api/tickets` | Tüm ticketları listeler |
| GET | `/api/tickets/{id}` | ID’ye göre ticket getirir |

Örnek ticket oluşturma isteği:

```json
{
  "title": "VPN bağlantısı kopuyor",
  "description": "Kullanıcı uzaktan bağlantı sırasında VPN bağlantısının sık sık kesildiğini bildiriyor.",
  "category": "NETWORK",
  "priority": "HIGH",
  "status": "OPEN",
  "tags": "vpn, bağlantı, network, uzaktan erişim"
}
```

Yeni ticket oluşturulduğunda kayıt PostgreSQL’e eklenir. Ancak mevcut PoC’de Meilisearch index’i otomatik güncellenmez. Yeni ticket’ın Meilisearch aramasında görünmesi için `/api/search/reindex` endpointi tekrar çalıştırılmalıdır.

Production senaryoda bu işlem manuel olmamalıdır. Ticket oluşturma/güncelleme sonrasında otomatik veya event-driven indexing yapılmalıdır.

---

### Search Admin API

| Method | Endpoint | Açıklama |
|---|---|---|
| POST | `/api/search/setup` | Meilisearch index ayarlarını yapılandırır |
| POST | `/api/search/reindex` | PostgreSQL’deki ticketları Meilisearch’e aktarır |
| GET | `/api/search/documents` | Meilisearch’te indexlenmiş dokümanları listeler |

Index ayarlarını yapılandırmak için:

```bash
curl -X POST http://localhost:8080/api/search/setup
```

Reindex endpointi:

```bash
curl -X POST http://localhost:8080/api/search/reindex
```

Örnek response:

```json
{
  "engine": "MEILISEARCH",
  "index": "tickets",
  "indexedCount": 50,
  "message": "Tickets sent to Meilisearch index"
}
```

Not: `/api/search/documents` endpointi Meilisearch’te indexlenmiş dokümanları kontrol etmek içindir. Meilisearch documents API varsayılan olarak sınırlı sayıda doküman döndürebilir. Bu nedenle bu endpointte görülen kayıt sayısı toplam index boyutunu her zaman tam olarak temsil etmeyebilir.

---

### Search API

| Method | Endpoint | Açıklama |
|---|---|---|
| POST | `/api/search` | Meilisearch ile free text search yapar |
| POST | `/api/search/postgres` | PostgreSQL Full-Text Search ile baseline arama yapar |
| POST | `/api/search/compare` | Aynı sorguyu Meilisearch ve PostgreSQL FTS üzerinde karşılaştırır |

---

## Search Request Formatı

Search endpointleri ortak olarak aşağıdaki request formatını kullanır:

```json
{
  "query": "vpn bağlantı",
  "category": "NETWORK",
  "priority": "HIGH",
  "status": "OPEN",
  "page": 0,
  "size": 10
}
```

Zorunlu alan:

```text
query
```

Opsiyonel alanlar:

```text
category
priority
status
page
size
```

Varsayılan değerler servis katmanında şu şekilde ele alınır:

```text
page = 0
size = 10
```

`size` değeri validation ile en fazla 50 olacak şekilde sınırlandırılmıştır.

---

## Meilisearch Arama Endpointi

Endpoint:

```text
POST /api/search
```

Örnek istek:

```json
{
  "query": "vpn bağlantı",
  "page": 0,
  "size": 10
}
```

Örnek cevap:

```json
{
  "engine": "MEILISEARCH",
  "query": "vpn bağlantı",
  "page": 0,
  "size": 10,
  "totalHits": 2,
  "processingTimeMs": 2,
  "results": [
    {
      "id": 1,
      "title": "VPN bağlantısı kopuyor",
      "description": "Kullanıcı uzaktan bağlantı sırasında VPN bağlantısının sık sık kesildiğini bildiriyor.",
      "category": "NETWORK",
      "priority": "HIGH",
      "status": "OPEN",
      "tags": "vpn, bağlantı, network, uzaktan erişim",
      "rankingScore": 0.9998110355253212
    }
  ]
}
```

Meilisearch tarafında API’ye gelen `SearchRequest`, servis katmanında Meilisearch request body formatına dönüştürülür.

Örnek dönüşüm:

```json
{
  "q": "vpn bağlantı",
  "limit": 10,
  "offset": 0,
  "showRankingScore": true
}
```

Filtreli isteklerde category, priority ve status alanları Meilisearch filter syntax’ına çevrilir.

Örnek:

```json
{
  "query": "bağlantı",
  "category": "NETWORK",
  "priority": "HIGH",
  "page": 0,
  "size": 10
}
```

Meilisearch tarafındaki mantıksal filter ifadesi:

```text
category = "NETWORK" AND priority = "HIGH"
```

---

## PostgreSQL Full-Text Search Endpointi

Endpoint:

```text
POST /api/search/postgres
```

Bu endpoint, ayrı bir search engine kullanmadan PostgreSQL’in full-text search özellikleriyle baseline arama yapar.

Kullanılan temel PostgreSQL FTS bileşenleri:

```text
to_tsvector
websearch_to_tsquery
@@
ts_rank_cd
```

Örnek istek:

```json
{
  "query": "vpn bağlantı",
  "page": 0,
  "size": 10
}
```

Örnek cevap:

```json
{
  "engine": "POSTGRES_FTS",
  "query": "vpn bağlantı",
  "page": 0,
  "size": 10,
  "totalHits": 2,
  "processingTimeMs": 17,
  "results": [
    {
      "id": 1,
      "title": "VPN bağlantısı kopuyor",
      "description": "Kullanıcı uzaktan bağlantı sırasında VPN bağlantısının sık sık kesildiğini bildiriyor.",
      "category": "NETWORK",
      "priority": "HIGH",
      "status": "OPEN",
      "tags": "vpn, bağlantı, network, uzaktan erişim",
      "rankingScore": 0.17
    }
  ]
}
```

PostgreSQL FTS tarafında title, description, tags ve category alanları tek bir aranabilir doküman gibi ele alınır.

Basitleştirilmiş SQL mantığı:

```sql
to_tsvector(
    'simple',
    coalesce(title, '') || ' ' ||
    coalesce(description, '') || ' ' ||
    coalesce(tags, '') || ' ' ||
    coalesce(category, '')
)
```

Kullanıcı sorgusu:

```sql
websearch_to_tsquery('simple', :query)
```

Eşleşme kontrolü:

```sql
document @@ query
```

Ranking:

```sql
ts_rank_cd(document, query)
```

Bu projede PostgreSQL FTS için `simple` text search configuration kullanılmıştır. Demo verisi Türkçe ve İngilizce kelimeler içerdiği için İngilizce stemming kurallarını kullanmak yanıltıcı sonuçlar üretebilir.

---

## Compare Endpoint

Endpoint:

```text
POST /api/search/compare
```

Bu endpoint aynı sorguyu hem Meilisearch hem PostgreSQL FTS üzerinde çalıştırır ve iki sonucu tek response içinde döndürür.

Örnek istek:

```json
{
  "query": "baglanti kopuyo",
  "page": 0,
  "size": 10
}
```

Bu test özellikle önemlidir. Çünkü sorgu hem Türkçe karakter içermemektedir hem de yazım hatası barındırmaktadır.

Beklenen davranış:

```text
Meilisearch:
- İlgili sonucu bulur.
- Typo tolerance sayesinde "VPN bağlantısı kopuyor" sonucunu döndürür.

PostgreSQL FTS:
- Aynı sorguda sonuç bulamayabilir.
```

---

## Ranking Score Notu

Arama sonuçlarında `rankingScore` alanı bulunmaktadır.

Bu değer, arama motorunun ilgili sonucu sorguyla ne kadar alakalı gördüğünü ifade eder. Ancak Meilisearch ve PostgreSQL FTS skorları aynı yöntemle hesaplanmaz.

Meilisearch tarafında ranking score şu tür ranking kurallarından etkilenir:

```text
words
typo
proximity
attribute
exactness
```

PostgreSQL tarafında ise skor `ts_rank_cd` fonksiyonundan gelir.

Önemli not:

```text
Meilisearch rankingScore değeri ile PostgreSQL FTS rankingScore değeri doğrudan sayısal olarak karşılaştırılmamalıdır.
Her skor kendi search engine'i içinde sonuçları sıralamak için anlamlıdır.
```

Yanlış yorum:

```text
Meilisearch 0.99 verdi, PostgreSQL 0.17 verdi.
Demek ki Meilisearch 5 kat daha iyi.
```

Doğru yorum:

```text
İki motorun skor üretme sistemi farklıdır.
Skorlar kendi motorları içinde relevance sıralaması için anlamlıdır.
```

---

## Demo Test Senaryoları

Aşağıdaki sorgular Swagger UI üzerinden `/api/search/compare` endpointinde test edilebilir.

### 1. Temel Arama Testi

```json
{
  "query": "vpn bağlantı",
  "page": 0,
  "size": 10
}
```

Beklenen sonuç:

```text
Meilisearch: VPN kayıtlarını getirir.
PostgreSQL FTS: VPN kayıtlarını getirir.
```

Yorum:

```text
İki motor da doğru yazılmış temel sorgularda başarılı sonuç döndürebilir.
```

---

### 2. Typo Tolerance Testi

```json
{
  "query": "baglanti kopuyo",
  "page": 0,
  "size": 10
}
```

Beklenen sonuç:

```text
Meilisearch: VPN bağlantısı kopuyor sonucunu getirir.
PostgreSQL FTS: Sonuç bulamayabilir.
```

Yorum:

```text
Meilisearch, Türkçe karakter eksikliği ve yazım hatasına rağmen doğru sonucu bulabilir.
Bu davranış free text search senaryolarında önemli bir avantajdır.
```

---

### 3. Filtreli Arama Testi

```json
{
  "query": "bağlantı",
  "category": "NETWORK",
  "priority": "HIGH",
  "page": 0,
  "size": 10
}
```

Beklenen sonuç:

```text
Meilisearch: NETWORK + HIGH filtrelerine uyan sonucu getirir.
PostgreSQL FTS: Aynı filtrelerle sonucu getirir.
```

Yorum:

```text
İki motor da structured filtering tarafında kullanılabilir.
Asıl fark typo tolerance ve relevance davranışında ortaya çıkar.
```

---

### 4. Teknik Terim Arama Testi

```json
{
  "query": "database hata",
  "page": 0,
  "size": 10
}
```

Beklenen sonuç:

```text
Database, migration veya bağlantı hatasıyla ilgili kayıtlar döner.
```

Yorum:

```text
Teknik destek domain’inde hem Türkçe hem İngilizce terimler birlikte aranabilir.
```

---

## Meilisearch ve PostgreSQL FTS Karşılaştırması

| Kriter | Meilisearch | PostgreSQL FTS |
|---|---|---|
| Kurulum | Ayrı search engine olarak çalışır | PostgreSQL içinde gömülü çalışır |
| Operasyon maliyeti | Elasticsearch’e göre düşük, PostgreSQL FTS’e göre ek servis gerektirir | Ek servis gerektirmez |
| Typo tolerance | Güçlü | Varsayılan haliyle sınırlı |
| Türkçe karakter toleransı | Daha başarılı sonuç verebilir | Daha sınırlıdır |
| Relevance ranking | Search engine odaklıdır | Temel ranking sunar |
| Filtering | Destekler | SQL koşullarıyla desteklenir |
| PoC geliştirme | Hızlı ve pratiktir | Basit ihtiyaçlar için hızlıdır |
| Büyük analytics/log senaryoları | Elasticsearch kadar kapsamlı değildir | Uygun değildir |
| Application search | Uygundur | Orta düzey ihtiyaçlar için uygundur |

---

## Örnek Karşılaştırma Sonucu

Sorgu:

```text
baglanti kopuyo
```

Meilisearch sonucu:

```text
Top result: VPN bağlantısı kopuyor
Total hits: 3
```

PostgreSQL FTS sonucu:

```text
Total hits: 0
```

Yorum:

```text
Meilisearch, yazım hatalı ve Türkçe karaktersiz sorguda doğru sonucu bulabilmiştir.
PostgreSQL FTS ise aynı sorguda sonuç bulamamıştır.
Bu fark, Meilisearch’ün kullanıcı dostu free text search senaryolarında daha avantajlı olduğunu göstermektedir.
```

---

## Neden Meilisearch?

Meilisearch bu proje kapsamında şu nedenlerle seçilmiştir:

```text
- Elasticsearch’e göre daha sade kurulum sunar.
- Docker ile hızlıca ayağa kaldırılabilir.
- REST API üzerinden kolay entegre edilir.
- Typo tolerance desteği güçlüdür.
- Prefix search ve search-as-you-type senaryolarına uygundur.
- Relevance ranking varsayılan olarak kullanıcı odaklıdır.
- Filtering ve faceting desteği vardır.
- Hızlı PoC geliştirmek için uygundur.
```

Bu proje için ihtiyaç büyük ölçekli log analizi veya karmaşık analytics değildir. İhtiyaç, uygulama içi free text search senaryosunu test etmektir. Bu yüzden Meilisearch, Elasticsearch’e göre daha hafif ve pratik bir alternatif olarak değerlendirilmiştir.

Daha güçlü alternatifler de vardır. Örneğin:

- Elasticsearch’e en yakın açık kaynak alternatif için OpenSearch değerlendirilebilir.
- Klasik enterprise full-text search için Apache Solr değerlendirilebilir.
- Gelişmiş vector, hybrid search ve ranking senaryoları için Vespa değerlendirilebilir.

Ancak bu PoC’de amaç en kapsamlı search platformunu kurmak değil; Spring Boot tabanlı bir uygulamada hızlı entegre edilebilen, typo tolerance sağlayan ve free text search senaryosunu gösterebilen bir çözüm geliştirmektir. Bu nedenle Meilisearch bu proje için uygun aday olarak seçilmiştir.

---

## Sınırlılıklar

Bu proje bir PoC çalışmasıdır. Production-ready bir search altyapısı değildir.

Mevcut sınırlılıklar:

```text
- Authentication / authorization yoktur.
- Gerçek production verisi kullanılmamıştır.
- Büyük veri load testi yapılmamıştır.
- Meilisearch cluster yapısı kurulmamıştır.
- Event-driven veya async indexing mekanizması yoktur.
- Yeni ticket oluşturulduğunda otomatik indexleme yerine manuel reindex endpointi kullanılmaktadır.
- Gelişmiş synonym, stop words ve relevance tuning ayarları sınırlıdır.
- Semantic search veya vector search kapsam dışıdır.
```

Bu sınırlılıklar bilinçlidir. Projenin amacı, Elasticsearch alternatifi olarak Meilisearch’ün temel free text search senaryosunda çalışabilirliğini göstermektir.

---

## Geliştirilebilecek Noktalar

İleride proje şu yönlerde geliştirilebilir:

```text
- Yeni ticket oluşturulduğunda otomatik Meilisearch indexleme
- Event-driven veya queue tabanlı indexleme
- Synonym ayarları
- Türkçe stop words tanımları
- Highlight desteği
- Daha gelişmiş relevance tuning
- Error response standardizasyonu
- Integration testler
- Docker Compose healthcheck tanımları
- PostgreSQL FTS için generated tsvector column ve GIN index optimizasyonu
- Büyük veriyle performans karşılaştırması
- Authentication ve admin endpoint güvenliği
```

Özellikle synonym ayarlarıyla şu tarz eşleştirmeler yapılabilir:

```text
şifre → parola, password, sifre
mail → e-posta, eposta, email
bağlantı → connection, baglanti
veritabanı → database, postgresql
ödeme → payment, transaction
```

Bu, gerçek kullanıcı sorgularında sonuç kalitesini artırabilir.

---

## Sonuç

Bu proje ile Elasticsearch’e alternatif olarak Meilisearch kullanan çalışan bir free text search PoC geliştirilmiştir.

Geliştirilen sistem şu yetenekleri sağlamaktadır:

```text
- PostgreSQL’de ticket verilerini tutma
- Ticketları Meilisearch index’ine aktarma
- Meilisearch ile free text search yapma
- PostgreSQL FTS ile baseline arama yapma
- Aynı sorguyu iki motor üzerinde karşılaştırma
- Typo tolerance farkını gösterme
- Swagger UI üzerinden demo edilebilir API sunma
```

Sonuç olarak Meilisearch, özellikle uygulama içi arama, destek kaydı arama, site içi arama ve kullanıcı dostu search box deneyimi gereken senaryolarda Elasticsearch’e göre daha sade ve hızlı uygulanabilir bir alternatif olarak değerlendirilebilir.

Ancak Elasticsearch veya OpenSearch; büyük ölçekli log analizi, karmaşık aggregation, yoğun analytics ve gelişmiş distributed search ihtiyaçlarında hâlâ daha uygun seçenekler olabilir.

Bu nedenle Meilisearch, Elasticsearch’ün her senaryoda birebir yerine geçen bir çözüm değil; daha sade application search ihtiyaçları için güçlü ve pratik bir alternatiftir.