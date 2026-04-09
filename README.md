# MoniQ

MoniQ is an internal admin panel for small businesses in Guatemala. This repository contains:

- `src/`: React + Vite frontend
- `apps/api`: Spring Boot backend MVP
- `docs/`: product, domain, architecture, and integration contracts

## Development with Docker

The fastest real end-to-end validation path is the `dev` Docker profile. It starts:

- `web`: Vite frontend in live-reload mode
- `api`: Spring Boot backend with profile `dev`
- `db`: PostgreSQL 16

### Start the full stack

```powershell
docker compose --profile dev up --build
```

### Service URLs

- Frontend: `http://localhost:5173`
- Backend API: `http://localhost:8080/api/v1`
- Swagger UI: `http://localhost:8080/api/v1/docs/swagger`
- Actuator health: `http://localhost:8080/api/v1/actuator/health`
- PostgreSQL: `localhost:5432`

### Stop the stack

```powershell
docker compose --profile dev down
```

### Reset the database volume

```powershell
docker compose --profile dev down -v
```

## Local Frontend Only

If you want to run only the frontend outside Docker:

```powershell
pnpm install
pnpm dev
```

The frontend reads `VITE_API_BASE_URL`. See `.env.example`.

## Notes

- The backend seeds a demo workspace plus `owner/admin` users when the database is empty and `MONIQ_SEED_ENABLED=true`.
- `compose.yml` is tuned for dev, not production.
- The frontend Vite server is configured for container-friendly host binding and polling-based file watching.
