# Wycena Rolet Zewnętrznych

Webowy system konfiguracji, kalkulacji kosztów i ofertowania rolet zewnętrznych.

## Struktura projektu
- `backend/` — aplikacja Java 21 + Spring Boot 4 (API, logika wyceny, PDF, migracje Flyway)
- `frontend/` — aplikacja React + TypeScript + Vite
- `database/` — narzędzia i dokumentacja bazy danych

## Uruchomienie lokalne (PostgreSQL + Redis)
```bash
cp .env.example .env
docker compose up -d
```

## Uruchomienie testów backendu
```bash
cd backend
mvn test
```

> **Uwaga dot. polskich znaków w PDF:** Aby `PdfService` używał osadzonych czcionek Unicode, umieść pliki `arialuni-Regular.ttf` oraz `arialuni-Bold.ttf` w katalogu `backend/src/main/resources/` (lub `backend/src/main/resources/fonts/`).
