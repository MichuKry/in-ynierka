# Wycena Rolet Zewnętrznych — Podział Ról, Technologii i Plan Realizacji

**Projekt:** Wycena Rolet Zewnętrznych *(Webowy System Konfiguracji, Kalkulacji Kosztów i Ofertowania — Praca Inżynierska CDV)*  
**Docelowy stos technologiczny:**
- **Backend:** Java LTS (21/25) + Spring Boot 4.x, OpenPDF (LGPL), springdoc (OpenAPI), Bean Validation, Spring Security, Flyway, Testcontainers
- **Baza danych & Cache:** PostgreSQL + Redis
- **Frontend:** Vite + React + TypeScript, TanStack Query, `react-hook-form` + `zod`, Tailwind CSS + `shadcn/ui`, MSW, `openapi-typescript`
- **Infrastruktura / CI:** Docker + Docker Compose, GitHub Actions, `servnas` + Caddy (HTTPS)

**Skład zespołu (4 osoby):**
- **Backend + Baza danych (2 osoby):** Michał, Hubert
- **Frontend (2 osoby):** Marcin, Weronika

> **Legenda:** `💡` = usprawnienie architektoniczne / funkcja podnosząca jakość i bezpieczeństwo MVP

---

## 0. START — cała czwórka (Dzień 1 / M0)

Zadania wykonywane wspólnie na starcie projektu przed rozpoczęciem równoległego kodowania:

- **Struktura repozytorium:** podział na katalogi `backend/`, `frontend/`, `database/` + wspólny `.gitignore`.
- **Kontrakt API (Sekcja 6):** `💡` definiowany od razu jako specyfikacja **OpenAPI** (`springdoc`), z której frontend automatycznie generuje typy TypeScript (`openapi-typescript`) oraz mocki MSW. *(W M0 zweryfikować kompatybilność wersji `springdoc-openapi` z wybranym Spring Bootem 4.x).*
- **Bezpieczeństwo konfiguracji:** wszystkie hasła, sekrety i dane połączeniowe przekazywane wyłącznie przez zmienne środowiskowe (`.env` poza repozytorium).
- **Lokalne środowisko developerskie:** `docker-compose` uruchamiający **PostgreSQL + Redis** dla całego zespołu.
- **Zamrożenie reguł obliczeń (Sekcja 7 i 9.1–9.2):** `💡`
  - Wymiary w `mm` jako `int` w DB i API, przeliczanie na metry wyłącznie w `PricingService`.
  - **Zaokrąglenia (`BigDecimal`):** wszystkie składowe i pozycje liczone bez zaokrąglania pośredniego; zaokrąglenie `HALF_UP` do 2 miejsc po przecinku wykonywane **dopiero na sumie oferty**.
  - **Rolety dzielone:** próg profilu `PA43` (`> 6 m²` lub szer. `> 2,5 m`, od powierzchni ze skrzynką) oraz minimalna powierzchnia `1,5 m²` sprawdzane **dla każdej części z osobna**.
  - **Metadane cennika:** w `price_list_items` przechowujemy `torque_nm` (moc silnika), `color_group` (powiązanie kolorów z grupą cenową) oraz `box_height_mm` (wysokość skrzynki modelu).
  - **VAT:** konfigurowalny dla oferty (`23%` domyślnie lub `8%`).

---

## 1. BACKEND — Hubert (Logika biznesowa, silnik wyceny, PDF, dane cennika, testy)

**Główna odpowiedzialność:** Warstwa logiki domenowej, precyzyjny silnik kalkulacji na `BigDecimal`, generowanie ofert PDF w OpenPDF, przygotowanie danych startowych cennika oraz testy weryfikacyjne silnika wyceny.

### Zakres zadań:
1. **Modele domenowe i DTO:**
   - Zaprojektowanie czystych modeli domenowych: `Offer`, `OfferItem`, `OfferItemPart`, `BlindColours` *(1 kolor całościowy lub 6 niezależnych: `boxOut`, `boxIn`, `profile`, `botList`, `leaders`, `adapter`)*, `PriceListItem`, `OrderComponentSummary`, `OfferListItem`.
2. **`PricingService` (silnik wyceny):**
   - `💡` **Wszystkie obliczenia finansowe na `BigDecimal`** (pełna precyzja bez błędów zmiennoprzecinkowych).
   - Wymiary przyjmowane w **mm (`int`)**; konwersja na metry wyłącznie wewnątrz serwisu wyceny.
   - Implementacja reguł z Sekcji 7:
     - minimalna powierzchnia rozliczeniowa $1{,}5\,\text{m}^2$ (`wysokość obliczeniowa = 1,5 / szerokość`, jeśli powierzchnia jest mniejsza),
     - ciężar pancerza = $\text{szerokość} \times \text{wysokość ze skrzynką} \times 3\,\text{kg/m}^2$,
     - automatyczny dobór mocy silnika ($\le 6\text{ kg} \to 6\text{ Nm}$, $\le 10 \to 10\text{ Nm}$, $\le 15 \to 15\text{ Nm}$, $\le 20 \to 20\text{ Nm}$, $> 20 \to 30\text{ Nm}$),
     - automatyczny wybór profilu **PA43** zamiast **PA39**, gdy powierzchnia $> 6\,\text{m}^2$ lub szerokość $> 2{,}5\,\text{m}$,
     - 5 typów cen: `m2`, `mbS`, `mbW` *(wysokość bez skrzynki)*, `szt`, `%` *(od ceny modelu, min. 100 zł)*,
     - `PRZENIESIENIE NAPĘDU = 100 zł/szt` przy roletach dzielonych.
3. **`PriceListService`:**
   - Warstwa odczytu i mapowania pozycji cennika z PostgreSQL (`modele`, `kolory`, `silniki`, `dopłaty`, `automatyka`).
4. **`PdfService`:**
   - `💡` Generowanie ofert handlowych w pamięci przy użyciu **OpenPDF (`com.lowagie`, licencja LGPL)** jako strumień HTTP bez tworzenia plików tymczasowych na dysku.
   - Pełna obsługa polskich znaków przez osadzone czcionki `arialuni-Regular.ttf` / `arialuni-Bold.ttf`.
5. **Eksport i import ofert w JSON:**
   - Czytelny, przenośny format JSON do zapisywania i wczytywania kompletnych wycen między środowiskami lub jako kopie robocze.
6. **Dane startowe (Seed cennika i przykładowych klientów):**
   - Przygotowanie skryptów zasilających cennik (m.in. modele `SN/SR ALU NATYNKOWA`, `RONDO`, profile `PA39`/`PA43`, stawki bazowe `190–220 zł/m²`, silniki, kolory, dodatki, automatyka) oraz przykładowe dane testowe.
7. **Testy weryfikacyjne silnika wyceny:**
   - `💡` **Testy referencyjne (*golden-master*):** ~20 reprezentatywnych scenariuszy ofert (rolety standardowe, dzielone, poniżej $1{,}5\,\text{m}^2$, progi profili PA39/PA43, różne typy cen i rabaty/dopłaty) weryfikujących spójność i powtarzalność wyliczeń.
8. **Współpraca z Marcinem przy duplikowaniu ofert (`9.12`):**
   - Logika głębokiego kopiowania oferty wraz z pozycjami i podziałami.

---

## 2. BACKEND — Michał (Szkielet, API, Security, Baza, Redis, CI/CD & Deploy)

**Główna odpowiedzialność:** Fundament aplikacji Spring Boot, schemat Flyway, bezpieczeństwo, endpointy REST + walidacja, integracja z NBP i Redisem, testy kontenerowe oraz wdrożenie na `servnas`.

### Zakres zadań:
1. **Szkielet aplikacji backendowej:**
   - `💡` **Java LTS (21/25) + Spring Boot 4.x**, konfiguracja `application.yml` oparta o zmienne środowiskowe, Logback, globalna obsługa wyjątków (`@ControllerAdvice`).
   - Konfiguracja `springdoc-openapi` do automatycznej publikacji kontraktu `/api/v1`.
2. **Warstwa migracji bazy (Flyway):**
   - Znormalizowany schemat SQL (szczegóły w Sekcji 3).
3. **Kontrolery REST + DTO + Bean Validation:**
   - `/api/v1/clients`, `/api/v1/offers` (+ `duplicate`, import/eksport JSON), `/api/v1/pricelist`, `/api/v1/quote/calculate`, `/api/v1/offers/{id}/pdf`, `/api/v1/auth/*`.
4. **`ClientService`:**
   - Pełny CRUD kontrahentów oparty na bezpiecznych, parametryzowanych zapytaniach (ochrona przed SQL Injection).
   - Obsługa relacji klucza obcego `offers.client_id FK` przy usuwaniu kontrahenta (blokada `409 Conflict` lub miękkie archiwizowanie).
5. **Obsługa VAT i waluty `PLN` / `EUR`:**
   - Przeliczanie na całej ofercie (`totalPrice`).
   - `💡` Pobieranie średniego kursu EUR z **NBP API (tabela A)** + cache w Redis + **snapshot kursu w ofercie** (oraz możliwość ręcznego nadpisania), aby PDF był w 100% odtwarzalny.
   - `💡` Konfigurowalny VAT: domyślnie `23%`, opcja `8%` *(montaż w budownictwie mieszkaniowym)*.
6. **Spring Security:**
   - Autoryzacja (`login` / `logout` / `me` — sesje lub JWT).
   - `💡` Rate-limit na endpoint logowania oraz CORS ograniczony wyłącznie do originu frontendu.
7. **Konfiguracja i wykorzystanie Redis:**
   - Cache cennika (z invalidacją), przechowywanie sesji, cache kursu walut NBP, konfiguracja `maxmemory` i polityki `eviction`.
8. **Jakość, CI/CD i Wdrożenie (`servnas`):**
   - `💡` **Testcontainers** (PostgreSQL + Redis) do testów integracyjnych bazy danych.
   - `💡` **CI na GitHub Actions:** automatyczne uruchamianie `mvn test` oraz builda przy pushach/PR.
   - `💡` **Deploy na `servnas`:** `docker-compose` + **Caddy** (automatyczny HTTPS); porty PostgreSQL i Redis ukryte w sieci wewnętrznej (niepubliczne).
   - `💡` **Backup:** nocny `pg_dump` na osobny dysk + comiesięczny test odtworzenia (`cron` na `servnas`).

---

## 3. BAZA DANYCH — Michał + Hubert

| Osoba | Obszar odpowiedzialności | Szczegóły techniczne |
| :--- | :--- | :--- |
| **Michał** | **Schemat Flyway, Redis, Backup** | • Tabele w spójnej konwencji `snake_case`: `clients`, `offers`, `offer_items`, `item_parts`, `item_addons`, `price_list_items` (`category`, `name`, `pa39_price`, `pa43_price`, `price_type` + metadane), `users`.<br>• Relacje i klucze obce: `client_id FK`, `custom_order`, `custom_order_value`.<br>• `💡` `offers`: numer `WYC/RRRR/MM/NNN`, `status` (`SZKIC`/`ZAKOŃCZONA`), `created_at`, `updated_at`, `created_by`.<br>• `💡` `offer_items`: snapshot ceny z momentu dodania (`unit_price`, `price_type`).<br>• `💡` Wymiary w **mm jako `int`**, ceny **`BigDecimal` / `numeric`**.<br>• Konfiguracja Redis (`maxmemory`, `eviction`) + nocny backup `pg_dump` z testem odtworzenia. |
| **Hubert** | **Dane słownikowe i weryfikacja** | • Skrypty seedujące cennik (`modele`, `kolory`, `silniki`, `dopłaty`, `automatyka`) oraz bazowe dane testowe klientów.<br>• Weryfikacja spójności modelu danych z wymaganiami kalkulacji (rolety pojedyncze, dzielone, narzuty kolorów). |

> [!WARNING]
> **Doprecyzowanie schematu `price_list_items` przed M1:**  
> Oprócz podstawowych pól pozycji cennika (`category`, `name`, `pa39_price`, `pa43_price`, `price_type`) w słowniku potrzebne są dodatkowe metadane:
> 1. **Moc silnika (`torque_nm` / `metadata JSONB`)** — niezbędna do automatycznego doboru napędu (`6/10/15/20/30 Nm`) i wyświetlania na froncie.
> 2. **Powiązanie kolorów z grupą cenową** — konkretne kolory RAL i okleiny drewnopodobne muszą mapować się na odpowiednią stawkę narzutu w cenniku.
> 3. **Parametry modeli/skrzynek** — wysokość skrzynki w `mm` potrzebna do wyliczenia wysokości pancerza/prowadnic (`mbW = wysokość całkowita - skrzynka`).

---

## 4. FRONTEND — Marcin (Szkielet, Główny Flow, Klienci, Zarządzanie Ofertami)

**Główna odpowiedzialność:** Architektura aplikacji React, integracja z wygenerowanym kontraktem API, obsługa koszyka wyceny (`OffersPage`), zarządzanie klientami, lista/zapis/duplikowanie ofert oraz współdzielone komponenty UI.

### Zakres zadań:
1. **Szkielet frontendu i narzędzia:**
   - `💡` **Vite + React + TypeScript**, **TanStack Query**, **`react-hook-form` + `zod`**, **Tailwind CSS + `shadcn/ui`**.
   - Konfiguracja **MSW (Mock Service Worker)** na bazie schematu OpenAPI + generowanie typów TS przez `openapi-typescript`.
2. **`OffersPage`:**
   - Główna tabela wyceny z pozycjami rolet.
   - Podsumowanie wartości oferty, przełączniki **VAT (`23%`/`8%`)** oraz waluty **PLN / EUR**.
   - Operacje CRUD na pozycjach oferty + funkcja kopiuj/wklej pozycji.
3. **`ClientForm`:**
   - Formularz dodawania/edycji kontrahenta.
   - `💡` Walidacja po stronie klienta (Zod): **NIP (weryfikacja sumy kontrolnej / checksum)**, email, numer telefonu.
4. **Zarządzanie ofertami:**
   - `OfferListDialog` — lista zapisanych ofert z wyszukiwaniem i wyborem.
   - `SaveOfferDialog` — zapis oferty, prezentacja numeru `WYC/RRRR/MM/NNN` i statusu.
5. **Dokumenty i wymiana danych:**
   - Pobieranie PDF z `💡` **podglądem dokumentu w przeglądarce przed pobraniem**.
   - Eksport oraz import oferty w formacie **JSON**.
6. **Usprawnienia UX (MVP):**
   - `💡` **Autosave szkicu oferty** (`localStorage` + debounce wysyłki do backendu — ochrona przed utratą danych przy zamknięciu/awarii).
   - `💡` **„Duplikuj ofertę”** — przycisk w UI spięty z endpointem klonowania oferty.
7. **Biblioteka wspólnych komponentów dla Weroniki:**
   - Spójne reużywalne komponenty: tabela, modal (`Dialog`), pola formularzy, przyciski, komunikaty błędów.

---

## 5. FRONTEND — Weronika (Konfigurator Rolety, Walidacje, SplitWizard, Styling, E2E)

**Główna odpowiedzialność:** Złożone formularze konfiguracji pojedynczej rolety i rolet dzielonych, podgląd ceny na żywo, spójność wizualna całości oraz testy przepływu użytkownika.

### Zakres zadań:
1. **`BlindForm`:**
   - Wybór modelu rolety, wprowadzanie wymiarów w **mm** + wielkości skrzynki.
   - Przełącznik (toggle) profilu **`PA39` / `PA43`** (z domyślną rekomendacją z backendu).
   - Konfigurator kolorów: tryb `1` kolor dla całości albo `6` kolorów osobno (skrzynka zewn., skrzynka wewn., profil, listwa dolna, prowadnice, adapter).
   - Wybór dodatków (`dopłaty`), automatyki (`automatyka`), napędu oraz ilości sztuk.
   - Wyliczanie **ceny na żywo** przez zdebouncowane zapytanie do `POST /api/v1/quote/calculate`.
2. **Walidacje formularza i podpowiedzi techniczne:**
   - Wymagane pola, informacja o minimalnej powierzchni rozliczeniowej `1,5 m²`, prezentacja sugerowanego silnika (Nm).
   - `💡` Limity wymiarowe oraz komunikaty walidacyjne pobierane/weryfikowane z backendu.
3. **`SplitWizard`:**
   - Wielokrokowy kreator konfiguracji rolety dzielonej: *„Pancerz nr N”*, nawigacja *Wstecz / Dalej / Anuluj*.
   - Walidacja: suma szerokości części $\le$ maksymalna szerokość rolety nadrzędnej.
   - Dla każdej części wybór silnika albo checkbox **„Przeniesienie napędu”** (`100 zł/szt`).
4. **`CustomOrderDialog`:**
   - Okno dodawania/edycji niestandardowych próśb (`custom_order`) oraz dopłaty kwotowej (`custom_order_value`).
5. **Styling całości i RWD:**
   - Dopracowanie wyglądu wszystkich ekranów, responsywność, ikona aplikacji `blinds-icon.png`.
6. **Spięcie flow + testy E2E:**
   - Połączenie konfiguratora z `OffersPage` oraz weryfikacja *happy path* E2E (od utworzenia oferty do wygenerowania PDF).

---

## 6. KONTRAKT API (`/api/v1`)

> `💡` Prefiks `/api/v1`; dokumentacja generowana automatycznie przez `springdoc` → typy TS przez `openapi-typescript`.

| Metoda i Endpoint | Przeznaczenie | Uwagi / Uzupełnienia do uzgodnienia w M0 |
| :--- | :--- | :--- |
| `GET /api/v1/pricelist?category=modele\|kolory\|silniki\|doplaty\|automatyka` | Pobranie pozycji cennika (cache Redis) | Zwraca też metadane (`moc` silników, powiązanie kolorów z grupą cenową, wymiary skrzynek). |
| `GET/POST/PUT/DELETE /api/v1/clients` | Zarządzanie bazą kontrahentów | `DELETE` musi uwzględniać FK z tabeli `offers` (`409` lub soft-delete). |
| `GET/POST/PUT/DELETE /api/v1/offers` + `GET /api/v1/offers/{id}` | Lista, tworzenie, edycja i pobranie pełnej oferty | Zwraca m.in. numer `WYC/...`, status, snapshot kursu EUR, stawkę VAT. |
| `POST /api/v1/offers/{id}/duplicate` *(uzupełnienie z pkt 4 / 9.12)* | Duplikowanie istniejącej oferty | Tworzy nową kopię w statusie `SZKIC` z aktualnym numerem. |
| `GET /api/v1/offers/{id}/export` / `POST /api/v1/offers/import` *(opcjonalnie)* | Eksport i import ofert w JSON | Lub eksport bezpośrednio z `GET /offers/{id}` i import walidowany przez `POST /offers`. |
| `POST /api/v1/quote/calculate` | Kalkulacja ceny na żywo (debounce z `BlindForm`) | Zwraca: cenę całkowitą, rozbicie składowych, wagę (kg), sugerowany silnik (Nm), profil (`PA39`/`PA43`) i ew. komunikaty limitów. |
| `GET /api/v1/offers/{id}/pdf` | Generowanie oferty PDF w OpenPDF (in-memory) | Zwraca `application/pdf` do podglądu w przeglądarce / pobrania. |
| `POST /api/v1/auth/login`, `/logout`, `GET /api/v1/auth/me` | Sesyjna / tokenowa obsługa logowania | Chronione rate-limiterem na `/login`. |

---

## 7. ŚCIĄGA — Reguły biznesowe i brzegowe (dla obu zespołów)

1. **Minimalna powierzchnia rozliczeniowa:** $1{,}5\,\text{m}^2$ (jeśli mniejsza $\to$ wysokość obliczeniowa $= 1{,}5 / \text{szerokość}$) — stosowana **dla każdej części z osobna** w przypadku rolet dzielonych.
2. **Ciężar pancerza:** $\text{szerokość} \times \text{wysokość ze skrzynką} \times 3\,\text{kg/m}^2$.
3. **Dobór silnika (Nm):** $\le 6\text{ kg} \to 6\text{ Nm}$, $\le 10 \to 10\text{ Nm}$, $\le 15 \to 15\text{ Nm}$, $\le 20 \to 20\text{ Nm}$, $> 20 \to 30\text{ Nm}$.
4. **Dobór profilu:** pancerz $> 6\,\text{m}^2$ (powierzchnia ze skrzynką) lub szerokość $> 2{,}5\,\text{m} \to \text{PA43}$, inaczej $\text{PA39}$ — oceniane **dla każdej części z osobna**.
5. **Typy cen:** `m2`, `mbS`, `mbW` *(wysokość bez skrzynki)*, `szt`, `%` *(od ceny modelu, minimum `100 zł`)*.
6. **Przeniesienie napędu:** stała stawka `100 zł/szt`.
7. **Waluta, VAT i dopłata ręczna:** baza w PLN Netto + przełącznik VAT (`23%` / `8%`) i `PLN` / `EUR` dla całej wyceny; `custom_order_value` wprowadzane w PLN netto (przeliczane z całą ofertą przez kurs i VAT).
8. **Kolory:** jeden kolor dla całości albo `6` osobnych elementów.
9. `💡` **Zaokrąglenia:** zaokrąglanie (`HALF_UP` do 2 miejsc) wykonywane **dopiero na sumie oferty** i zamrożone w testach jednostkowych.

---

## 8. KAMIENIE MILOWE

- **M0:** Repo (`backend/`, `frontend/`, `database/`) + kontrakt OpenAPI + `docker-compose` (PostgreSQL + Redis) + bezpieczna konfiguracja zmiennych środowiskowych + `💡` zamrożone zasady pieniędzy/jednostek/zaokrągleń.
- **M1:** Schemat Flyway + seed, CRUD klientów i ofert na backendzie, `OffersPage` + `ClientForm` na mockach MSW po stronie frontu.
- **M2:** `PricingService` + `POST /api/v1/quote/calculate`, `BlindForm` + `SplitWizard`, pełna integracja front-back.
- **M3:** `PdfService` (OpenPDF), import/eksport JSON, autoryzacja (Spring Security), cache w Redis, testy referencyjne, deploy na `servnas` + Caddy + `💡` nocny backup.

---

## 9. 💡 KLUCZOWE DECYZJE ARCHITEKTONICZNE NA MVP

1. **Pieniądze na `BigDecimal`:** precyzja finansowa bez błędów zaokrągleń zmiennoprzecinkowych; reguły zaokrągleń zamrożone w testach. `[Michał + Hubert]`
2. **Wymiary w `mm` jako `int`:** w API i DB; przeliczanie na metry wyłącznie wewnątrz `PricingService`. `[Michał + Hubert]`
3. **Snapshot cen w ofercie:** `offer_items` zapisuje `unit_price` i `price_type` z momentu dodania — późniejsza zmiana cennika nie zmienia historycznych ofert ani PDF. `[Hubert]`
4. **OpenPDF (LGPL):** generowanie PDF bezpośrednio w pamięci serwera z wykorzystaniem `com.lowagie` i osadzonych czcionek TTF. `[Hubert]`
5. **Testy referencyjne (*golden-master*):** ~20 scenariuszy ofertowych zabezpieczających kalkulacje przed regresją. `[Hubert]`
6. **Numeracja i statusy ofert:** jednoznaczny numer `WYC/RRRR/MM/NNN` + status `SZKIC` / `ZAKOŃCZONA`. `[Michał]`
7. **Autosave szkicu:** `localStorage` + debounce do backendu chroniący przed utratą pracy przy zamknięciu karty przeglądarki. `[Marcin]`
8. **Walidacje dwustronne:** NIP checksum, email, telefon, limity wymiarów (Zod na froncie + Bean Validation na backendzie). `[Weronika/Marcin + Michał]`
9. **EUR z NBP API:** kurs średni (tabela A) cache'owany w Redis + snapshot w ofercie + ręczny override. `[Michał]`
10. **Konfigurowalny VAT:** `23%` domyślnie + opcja `8%` *(montaż w budownictwie mieszkaniowym)*. `[Michał]`
11. **Java LTS + Testcontainers + CI:** uruchamiane w GitHub Actions od pierwszego tygodnia. `[Michał]`
12. **Duplikuj ofertę:** jeden endpoint + przycisk w UI przyspieszający przygotowywanie podobnych wycen. `[Hubert + Marcin]`
13. **Deploy na `servnas` + backup:** `docker-compose` + Caddy (HTTPS), DB niepubliczna, nocny `pg_dump` na inny dysk + test odtworzenia. `[Michał]`

---

## 10. 💡 ROADMAPA PO MVP

- Pełny cykl statusów: `SZKIC` → `WYSŁANA` → `ZAAKCEPTOWANA` → `PRODUKCJA` → `ZREALIZOWANA` + dashboard.
- Dwa osobne dokumenty PDF: oferta handlowa dla klienta (logo, warunki, płatność) vs techniczna karta produkcyjna (wagi, profile, silniki, rozkrój).
- Panel admina: edytor cennika w UI + automatyczna invalidacja cache w Redis.
- Wysyłka PDF mailem bezpośrednio z aplikacji (SMTP) + historia wysyłek.
- Audyt zmian ofert (kto/kiedy) + *soft-delete*.
- Wyszukiwarka/filtry ofert + autouzupełnianie klienta.
- PWA / widok mobilny dla handlowca w terenie.
- GlitchTip (lekki, self-hosted Sentry) do monitoringu błędów.
- Wersja PDF po angielsku dla klientów rozliczanych w EUR.

---

## 11. 💡 ZAKRES ŚWIADOMIE WYŁĄCZONY Z MVP (ochrona terminu)

- Monolit zamiast mikroserwisów; `docker-compose` zamiast Kubernetesa.
- Zwykły login (sesje w Redis / JWT) zamiast OAuth/SSO.
- Brak *live-collaboration* i WebSocketów.
- Generowanie PDF wprost przez OpenPDF (bez renderowania HTML/Headless Chrome).
- Redis wyłącznie jako cache / sesje / kurs walut (nie druga baza danych).
- Interfejs użytkownika wyłącznie po polsku na start *(podgląd 2D SVG oraz techniczna karta produkcyjna pozostają poza zakresem MVP — etap po MVP w pkt 10)*.
