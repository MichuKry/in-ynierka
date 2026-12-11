# Wycena Rolet Zewnętrznych

Webowy system konfiguracji, kalkulacji kosztów i ofertowania rolet zewnętrznych (projekt inżynierski CDV, licencja MIT w pliku [LICENSE](./LICENSE)).

## Struktura projektu
- `backend/` — aplikacja Java 21 LTS + Spring Boot `4.0.10` (API REST, silnik wyceny na `BigDecimal`, PDF OpenPDF, migracje Flyway)
- `frontend/` — aplikacja React + TypeScript + Vite *(szkielet przygotowany pod implementację UI)*
- `database/` — dokumentacja i narzędzia bazy danych

Pełny podział ról, reguły obliczeniowe i plan realizacji znajdują się w [PODZIAL_ROL_I_ZADAN.md](./PODZIAL_ROL_I_ZADAN.md).

## Aktualny stan prac

### Zrealizowane (Backend + Baza)
- **Baza danych (Flyway + PostgreSQL 17):**
  - [V1__init_schema.sql](./backend/src/main/resources/db/migration/V1__init_schema.sql) — 7 tabel relacyjnych (`users`, `clients`, `price_list_items`, `offers`, `offer_items`, `item_parts`, `item_addons`),
  - [V2__seed_pricelist.sql](./backend/src/main/resources/db/migration/V2__seed_pricelist.sql) — dane startowe cennika (26 pozycji w 6 kategoriach) oraz przykładowy kontrahent testowy.
- **Logika domenowa, PDF i JSON:**
  - `PricingService` — kalkulacje na `BigDecimal` (zaokrąglenie dopiero na sumie końcowej oferty), minimalna powierzchnia `1,5 m²`, dobór profilu `PA39`/`PA43`, dobór mocy silnika (`6–30 Nm`), rolety dzielone, 5 typów stawek (`m2`, `mbS`, `mbW`, `szt`, `%`), waluty `PLN`/`EUR`, VAT `23%`/`8%`, zestawienia składników oraz duplikowanie ofert,
  - `PriceListService` — odczyt cennika i mapowań z PostgreSQL,
  - `PdfService` — generowanie ofert PDF w pamięci (OpenPDF `3.0.7` z osadzonymi czcionkami `arialuni-Regular.ttf` / `arialuni-Bold.ttf`),
  - `OfferJsonService` — eksport i import ofert w JSON.
- **Warstwa REST API (`/api/v1`) i CORS:**
  - `GET /api/v1/pricelist` *(opcjonalnie `?category=modele|kolory|silniki|doplaty|automatyka`)* — pozycje cennika z PostgreSQL,
  - `GET / POST / PUT / DELETE /api/v1/clients` oraz `GET /api/v1/clients/{id}` — zarządzanie kontrahentami (archiwizacja przy powiązanych ofertach),
  - `POST /api/v1/quote/calculate` oraz `POST /api/v1/quote/calculate-offer` — wycena pozycji/oferty na żywo,
  - `GET / POST / PUT / DELETE /api/v1/offers`, `GET /api/v1/offers/{id}`, `POST /api/v1/offers/{id}/duplicate`, `GET /api/v1/offers/{id}/pdf`, `GET /api/v1/offers/{id}/export`, `POST /api/v1/offers/import`,
  - Dokumentacja OpenAPI (SpringDoc `3.2.1`): `/swagger-ui.html` oraz `/v3/api-docs`.

### Kolejne kroki (w toku)
- **Backend:** autoryzacja Spring Security (`/api/v1/auth/*`), integracja kursu EUR z NBP API + cache w Redisie, testy kontenerowe i CI/CD.
- **Frontend:** uruchomienie aplikacji Vite + React + TypeScript w `frontend/` oraz spięcie ekranów z `/api/v1`.

## Uruchomienie lokalne

1. **Uruchom bazę PostgreSQL 17 i Redis 7:**
   ```bash
   docker compose up -d
   ```
   *(Domyślne dane w `docker-compose.yml` i `backend/src/main/resources/application.yml` są spójne dla pracy lokalnej. Jeśli utworzysz własny plik `.env` na bazie `.env.example`, wczytaj go w powłoce przed startem backendu: `set -a; source .env; set +a`.)*

2. **Uruchom backend (Java 21 + Maven):**
   ```bash
   cd backend
   mvn spring-boot:run
   ```
   Po starcie aplikacja działa pod `http://localhost:8080`, a Swagger UI pod `http://localhost:8080/swagger-ui.html`.

## Uruchomienie testów backendu
```bash
cd backend
mvn test
```
Zestaw zawiera **35 testów** jednostkowych i kontrolerów (w tym 20 scenariuszy referencyjnych *golden-master*).
