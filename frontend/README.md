# Frontend – wycena rolet

```
npm install
cp .env.example .env
npm run dev
```

Aplikacja startuje na http://localhost:5173 (ten adres jest dopuszczony w CORS backendu).

- `VITE_API_URL` – adres API, domyślnie `http://localhost:8080/api/v1`.
- `VITE_USE_MOCK=true` – cennik i wycena liczone lokalnie, bez backendu.
- Przy `VITE_USE_MOCK=false` cennik pochodzi z `GET /api/v1/pricelist`, a cena z `POST /api/v1/quote/calculate`. Jeśli backend nie odpowiada, formularz przełącza się na cennik lokalny.
