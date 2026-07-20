# Architecture

## Services

| Service | Port | Database | Responsibility |
|---|---|---|---|
| product-service | 8081 | productdb | Product catalog, categories |
| order-service | 8082 | orderdb | Order lifecycle, publishes order events |
| inventory-service | 8083 | inventorydb | Stock reservation, publishes inventory events |
| notification-service | 8084 | *(none — Kafka only)* | Consumes events, exposes a notification feed |

Each service is an independently deployable Spring Boot application with its
own Postgres database (where it needs one) — no service reaches into another
service's tables. All cross-service communication happens either via
synchronous REST (product-service is queried directly by order-service when
validating an order) or asynchronously via Kafka events.

## Event flow

```
 ┌────────────────┐        order-events        ┌────────────────────┐
 │  order-service  │ ───────────────────────▶  │ inventory-service   │
 │                 │                             │ (reserves stock)   │
 └────────┬────────┘                             └──────────┬─────────┘
          │                                                  │
          │ order-events                      inventory-events│
          │                                                  │
          ▼                                                  ▼
 ┌─────────────────────────────────────────────────────────────────┐
 │                     notification-service                        │
 │        (consumes both topics, builds the notification feed)     │
 └─────────────────────────────────────────────────────────────────┘

          ▲
          │ inventory-events (stock confirmed/rejected)
          │
 ┌────────┴────────┐
 │  order-service   │  (updates order status based on inventory result)
 └─────────────────┘
```

**Topics:**

- `order-events` — published by `order-service` (`OrderCreatedEvent`) when a new order is placed. Consumed by `inventory-service` and `notification-service`.
- `inventory-events` — published by `inventory-service` (`InventoryUpdatedEvent`) once stock is reserved or a shortfall is detected. Consumed by `order-service` (to update order status) and `notification-service`.

This gives the storefront an eventually-consistent order flow: placing an
order returns immediately with a `PENDING` status, and the frontend's order
status page polls `/api/orders/{id}` until inventory-service and the Kafka
round trip resolve it to `CONFIRMED` or `REJECTED`.

## Request flow (frontend)

```
Browser
  │
  ▼
Nginx (:80)
  ├── /            → static React build (index.html fallback for client routes)
  ├── /assets/*    → static, long-cache, hashed filenames from Vite
  ├── /api/products/*      → product-service:8081
  ├── /api/orders/*        → order-service:8082
  ├── /api/inventory/*     → inventory-service:8083
  └── /api/notifications/* → notification-service:8084
```

The browser never talks to a backend service directly — every request goes
through the same origin (Nginx on port 80), which avoids CORS entirely and
keeps the frontend config free of hardcoded backend hostnames.

## Data contracts (frontend ↔ backend)

The frontend was built directly against each service's actual DTOs rather
than a separate spec, so field names match exactly:

- **ProductResponse** — `id`, `name`, `description`, `price` (BigDecimal → JSON number), `category`, `imageUrl`, `stockQuantity`
- **OrderRequest / OrderItemRequest** — used when placing an order from the cart
- **OrderResponse** — includes `status` (`PENDING` / `CONFIRMED` / `REJECTED`), polled by the order status page
- **NotificationDto** — `id`, `type`, `message`, `timestamp`, rendered as a feed on the notifications page

## Observability

Every Spring Boot service ships OpenTelemetry traces to Tempo and exposes
Micrometer/Prometheus metrics via Actuator. Promtail ships container logs to
Loki. Grafana is pre-pointed at all three (Prometheus, Loki, Tempo) as data
sources, so a single Grafana instance gives you metrics, logs, and traces for
the whole system without extra setup.

## Why per-service databases instead of one shared database

Each stateful service owns its schema outright, which is what actually makes
these independently deployable services rather than a distributed monolith
sharing one database. It costs a little duplication (e.g. order-service
calls product-service for product data instead of joining tables directly)
but means any one service's schema can change without a cross-team migration
across all four services.
