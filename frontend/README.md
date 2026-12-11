# Frontend – wycena rolet

```
npm install
cp .env.example .env
npm run dev
```

Aplikacja startuje na http://localhost:5173 (ten adres jest dopuszczony w CORS backendu).

- `VITE_API_URL` – adres API (domyślnie backend Spring na porcie 8081).
- `VITE_USE_MOCK=true` – wszystko liczone lokalnie, bez backendu.
- Przy `VITE_USE_MOCK=false`: jeśli backend nie odpowiada, cennik nie ma cen albo nie ma jeszcze `/quote/calculate`, frontend przełącza się na cennik i wycenę lokalną (komunikat w konsoli przeglądarki).
