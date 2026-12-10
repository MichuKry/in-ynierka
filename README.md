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

Lub przez Docker (bez lokalnej instalacji Javy i Mavena):
```bash
docker compose --profile test up
```
Po pierwszym uruchomieniu kontener `wycena-backend-test` jest widoczny w Docker Desktop GUI w grupie projektu — kolejne uruchomienia testów wykonasz jednym kliknięciem przycisku **Start (▶)** przy `wycena-backend-test`.
