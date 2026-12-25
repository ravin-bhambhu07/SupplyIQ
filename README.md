# SupplyIQ

An AI-powered supply chain platform built from scratch as Spring Boot microservices.

A user places an order. The system checks stock, saves the order, and publishes an event. Inventory, shipment and an immutable audit ledger react to that event, and the order status moves `PLACED → CONFIRMED → SHIPPED`. An AI assistant answers questions about supplier documents (RAG) and about order status.

> **Status:** work in progress. `order-service` is being built. The other services are added phase by phase (see [Roadmap](#roadmap)).

---

## Architecture

```
                         Client (Postman / UI)
                                  │
                                  ▼
┌────────────────────┐   ┌──────────────────────────┐     ┌──────────────┐
│ discovery-server   │◄──│       api-gateway        │     │   LLM API    │
│ config-server      │   │ JWT · routing · rate limit│     │ (external)   │
└────────────────────┘   └────────────┬─────────────┘     └──────▲───────┘
                                      │ lb://                    │
     ┌──────────┬───────────┬─────────┴──┬────────────┬──────────┤
     ▼          ▼           ▼            ▼            ▼          ▼
  ┌──────┐  ┌───────┐  ┌──────────┐  ┌─────────┐  ┌────────┐  ┌───────────┐
  │ auth │  │ order │─►│inventory │  │shipment │  │ audit  │  │    ai     │
  │      │  │       │  │          │  │         │  │ ledger │  │ assistant │
  └──────┘  └───────┘  └────▲─────┘  └────▲────┘  └───▲────┘  └─────▲─────┘
                │   Feign    │             │           │             │
                │       ┌────┴─────────────┴───────────┴─────────────┴──┐
                └──────►│                    Kafka                      │
                        │       orders · ledger-events · documents      │
                        └───────────────────────────────────────────────┘
```

- Every request enters through the **API Gateway**, which checks the JWT and routes to the service through service discovery (`lb://`).
- `order-service` calls `inventory-service` synchronously through **OpenFeign**, with Resilience4j. Everything else talks through **Kafka** events.
- **Database per service:** each service owns its own PostgreSQL database and container. No service reads another service's database.
- Shared infrastructure is limited to what is shared in production too: Kafka and tracing (Zipkin).

## Services

| Service | Responsibility | Status |
|---|---|---|
| `order-service` | Order create/fetch, state machine, Feign call to inventory, transactional outbox, Kafka producer, Redis cache | 🚧 In progress |
| `audit-ledger-service` | Consumes order events, writes append-only ledger entries through a pluggable `LedgerClient`, publishes `ledger-events` | ⏳ Planned |
| `auth-service` | Register/login, JWT issue and validation, roles | ⏳ Planned |
| `api-gateway` | Routing, JWT filter, Redis rate limiting, CORS | ⏳ Planned |
| `inventory-service` | Stock check API (Feign target), stock update consumer | ⏳ Planned |
| `shipment-service` | Creates shipments from order events | ⏳ Planned |
| `discovery-server` | Eureka service registry | ⏳ Planned |
| `config-server` | Centralized configuration | ⏳ Planned |
| `ai-assistant-service` | Spring AI + RAG over supplier documents (pgvector), order status tool | ⏳ Later |

## Tech stack

- **Java 21**, **Spring Boot 4.2**, Maven (each service is a standalone Maven project)
- Spring Data JPA, Bean Validation, Spring Security + JWT
- Spring Cloud: Eureka, Config Server, Gateway, OpenFeign, LoadBalancer
- Resilience4j (circuit breaker, retry, timeout)
- Apache Kafka (outbox, idempotent consumers, DLT)
- Redis (cache, rate limiting, distributed lock)
- PostgreSQL 16 (pgvector for the AI assistant)
- Spring AI (RAG)
- Docker / Docker Compose locally, AWS EKS as the deployment target

## Repository layout

```
supplychain/
├── README.md
├── .gitignore
└── order-service/
    ├── docker-compose.yml   # this service's own PostgreSQL
    ├── .env                 # local secrets (git-ignored, create it yourself)
    ├── pom.xml
    └── src/
```

Each service has its own `pom.xml`, Maven wrapper and `docker-compose.yml`, so it can be built, run and deployed on its own.

## Running locally

**Prerequisites:** JDK 21, Docker with Compose v2.

### order-service

1. Create `order-service/.env`. Write the value without quotes:
   ```
   ORDER_DB_PASSWORD=<choose-a-password>
   ```
2. Start the database:
   ```bash
   cd order-service
   docker compose up -d
   docker compose ps        # wait for (healthy)
   ```
3. Run the service:
   ```bash
   ./mvnw spring-boot:run
   ```
   It starts on **http://localhost:8081**. PostgreSQL is exposed on host port **5532**.

### Configuration

Values are read from environment variables, with local defaults:

| Variable | Default | Notes |
|---|---|---|
| `ORDER_DB_URL` | `jdbc:postgresql://localhost:5532/order_db` | |
| `ORDER_DB_USERNAME` | `order_user` | |
| `ORDER_DB_PASSWORD` | none (required) | Read from `.env` locally, from a Secret in production |

## Roadmap

| # | Phase | Covers |
|---|---|---|
| 0 | Setup | Project structure, per-service Docker Compose, externalized config ✅ |
| 1 | Order Service basics | Entity, repository, DTO, mapper, service, controller |
| 2 | Validation + errors | `@Valid`, `@RestControllerAdvice`, custom exceptions |
| 3 | Config | `@ConfigurationProperties`, profiles |
| 4 | Business logic | `@Transactional`, order state machine, pagination |
| 5 | Testing | Mockito, `@WebMvcTest`, `@DataJpaTest` |
| 6 | Security | auth-service, JWT, roles |
| 7 | Service discovery | Eureka |
| 8 | Config Server | Centralized config |
| 9 | Feign + LoadBalancer | order → inventory |
| 10 | Resilience | Circuit breaker, retry, timeout, fallback |
| 11 | API Gateway | Routes, JWT filter, rate limiting, CORS |
| 12 | Kafka | Producer/consumer, manual ack, DLT, idempotency, outbox |
| 13 | Audit Ledger | `LedgerClient`, append-only ledger, read model |
| 14 | Redis | Caching, idempotency key, distributed lock |
| 15 | AI Assistant | Spring AI, RAG, pgvector |
| 16 | Observability | Actuator, tracing, Swagger |
| 17 | Deployment | Dockerfiles, Kubernetes / EKS |
