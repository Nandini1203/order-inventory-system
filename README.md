# Real-Time Order Processing System

An event-driven microservices system built with **Java, Spring Boot, MySQL, Apache Kafka, Prometheus, and Grafana**. Simulates a real-world order → inventory workflow: a customer places an order, the order is validated against live stock via an asynchronous event, and the result flows back — all observable on a live Grafana dashboard.

## Architecture

```
                 ┌──────────────────┐
   POST /orders  │                  │   order-events (Kafka)   ┌──────────────────┐
 ───────────────▶│  order-service   │──────────────────────────▶  inventory-service │
                 │   (port 8081)    │                           │    (port 8082)   │
                 │                  │◀──────────────────────────│                  │
                 └────────┬─────────┘  order-status-events      └────────┬─────────┘
                          │                (Kafka)                       │
                          ▼                                              ▼
                    MySQL (order_db)                            MySQL (inventory_db)

           Both services expose /actuator/prometheus
                          │
                          ▼
                     Prometheus  ──────▶  Grafana Dashboard (port 3000)
```

### Flow
1. Client calls `POST /api/orders` on **order-service** → order saved with status `PENDING`.
2. order-service publishes an `OrderEvent` to the `order-events` Kafka topic.
3. **inventory-service** consumes the event, checks stock for the product:
   - Enough stock → decrements it, publishes `CONFIRMED` on `order-status-events`.
   - Not enough stock → publishes `REJECTED` with a reason.
4. order-service consumes the status event and updates the order's status accordingly.
5. Both services expose Micrometer/Prometheus metrics (request rates, order counts, JVM stats), scraped by Prometheus and visualized in a pre-provisioned Grafana dashboard.

## Tech Stack

| Concern            | Technology                          |
|---------------------|--------------------------------------|
| Language / Framework | Java 17, Spring Boot 3               |
| Messaging            | Apache Kafka                         |
| Persistence          | MySQL 8 (database-per-service)       |
| Observability        | Micrometer, Prometheus, Grafana      |
| API Docs             | springdoc-openapi (Swagger UI)       |
| Containerization     | Docker, Docker Compose               |

## Running it locally

**Prerequisites:** Docker & Docker Compose installed.

```bash
git clone <your-repo-url>
cd order-inventory-system
docker-compose up --build
```

This spins up: MySQL, Zookeeper, Kafka, order-service, inventory-service, Prometheus, and Grafana.

Give it ~30-60 seconds on first run for Kafka and MySQL to become healthy.

| Service            | URL                                              |
|---------------------|---------------------------------------------------|
| Order Service API   | http://localhost:8081/swagger-ui.html             |
| Inventory Service API | http://localhost:8082/swagger-ui.html           |
| Prometheus           | http://localhost:9090                            |
| Grafana              | http://localhost:3000 (login: `admin` / `admin`) |

Grafana dashboard **"Order Processing System"** is auto-provisioned — no manual setup needed.

## API Examples

**Place an order:**
```bash
curl -X POST http://localhost:8081/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerName": "Priya Sharma",
    "productId": 1,
    "productName": "Wireless Mouse",
    "quantity": 2
  }'
```

**Check order status (after a moment, once Kafka roundtrip completes):**
```bash
curl http://localhost:8081/api/orders/1
```

**View all products & stock:**
```bash
curl http://localhost:8082/api/products
```

**Trigger a rejection (order more than available stock):**
```bash
curl -X POST http://localhost:8081/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerName": "Test Rejection",
    "productId": 4,
    "productName": "27-inch Monitor",
    "quantity": 999
  }'
```

## Project Structure

```
order-inventory-system/
├── order-service/          # Places orders, publishes/consumes Kafka events
├── inventory-service/       # Manages stock, seeded with sample products
├── monitoring/
│   ├── prometheus.yml
│   └── grafana/provisioning/   # Datasource + auto-loaded dashboard
├── docker-compose.yml
└── README.md
```

## Design Decisions Worth Mentioning in an Interview

- **Database-per-service**: order-service and inventory-service each own their data — no shared DB, communication only via events.
- **Async, event-driven communication**: order placement doesn't block on inventory checks; Kafka decouples the two services and makes the system resilient to inventory-service downtime (events queue up and get processed once it's back).
- **Eventual consistency**: an order starts `PENDING` and transitions to `CONFIRMED`/`REJECTED` once the inventory check completes — a deliberate tradeoff explained in the flow above.
- **Observability built-in**: custom Micrometer counters (`orders.confirmed`, `orders.rejected`) plus Spring's built-in HTTP/JVM metrics, visualized without any manual Grafana configuration.

## Possible Extensions
- Add an API Gateway (Spring Cloud Gateway) in front of both services
- Add a `notification-service` that consumes `order-status-events` and logs/sends confirmation
- Add JWT-based authentication
- Add a dead-letter topic for failed Kafka message processing
- Add integration tests using Testcontainers (Kafka + MySQL)
