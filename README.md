# 🏐 Sportsball Shop

A small event-driven e-commerce demo built as four independent Spring Boot
microservices, a React frontend, and a full local observability stack
(Prometheus, Grafana, Loki, Tempo) — all wired together with Docker Compose.

## Architecture at a glance

- **product-service** — product catalog, categories
- **order-service** — order creation, status, publishes `OrderCreatedEvent`
- **inventory-service** — consumes order events, reserves stock, publishes `InventoryUpdatedEvent`
- **notification-service** — consumes order + inventory events, exposes a notification feed
- **frontend** — React + Vite SPA, served by Nginx, which also reverse-proxies `/api/*` to the four services above
- **Kafka** — event bus connecting the three backend services
- **Postgres** — one database per stateful service (`productdb`, `orderdb`, `inventorydb`)

See [ARCHITECTURE.md](./ARCHITECTURE.md) for the full request/event flow.

## Prerequisites

- Docker + Docker Compose v2
- Nothing else — Java, Node, and Postgres all run inside containers

## Quickstart

```bash
# 1. Copy environment defaults (safe to use as-is for local dev)
cp .env.example .env

# 2. Build and start everything
docker compose up --build

# or, once images are built:
./scripts/run.sh
```

First boot takes a minute or two — Postgres needs to initialize its three
databases, Kafka needs to elect a controller, and each Spring Boot service
waits on its dependencies' healthchecks before starting.

Once everything is healthy:

| What | URL |
|---|---|
| Storefront | http://localhost |
| Product API | http://localhost/api/products |
| Order API | http://localhost/api/orders |
| Inventory API | http://localhost/api/inventory |
| Notifications API | http://localhost/api/notifications |
| Kafka UI | http://localhost:8085 |
| Grafana | http://localhost:3000 (admin/admin by default) |
| Prometheus | http://localhost:9090 |

All frontend traffic goes through Nginx on port 80 — the app never talks to
backend ports (8081–8084) directly in the browser; those are only reachable
container-to-container or if you expose them yourself for debugging.

## Local frontend development

If you want hot-reload while working on the React app without rebuilding the
container each time:

```bash
cd frontend
npm install
npm run dev
```

This starts Vite on `:5173` and proxies `/api/*` to `http://localhost:80`, so
run `docker compose up` for the backend + Nginx first, then `npm run dev` on
top of it.

## Stopping / resetting

```bash
docker compose down          # stop containers, keep data volumes
docker compose down -v       # stop and wipe Postgres/Kafka/Grafana data too
```

## Project layout

```
sportsball-shop/
├── frontend/              React + Vite SPA, Nginx + Dockerfile
├── services/
│   ├── product-service/
│   ├── order-service/
│   ├── inventory-service/
│   └── notification-service/
├── infra/                 Prometheus, Grafana, Loki, Promtail, Tempo, Postgres init
├── scripts/               run.sh convenience script
├── docker-compose.yml
├── .env.example
└── ARCHITECTURE.md
```
