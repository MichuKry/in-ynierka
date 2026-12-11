# Baza danych (PostgreSQL + Redis)

Właściwe migracje schematu i dane startowe uruchamiane przez Flyway znajdują się w:
`backend/src/main/resources/db/migration/`

Ten katalog służy do skryptów administracyjnych, backupów i dodatkowych zrzutów testowych.

## Uruchomienie lokalnej bazy i Redisa
```bash
cp .env.example .env
docker compose up -d
```
