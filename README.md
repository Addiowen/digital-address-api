# Digital Address Kenya — API Infrastructure

GPS-based digital address infrastructure for East Africa.
Solve last-mile delivery with structured, unique, verifiable addresses.

---

## Quick Start (Docker)

```bash
cd docker
docker-compose up -d
```

API:            http://localhost:8080
Swagger UI:     http://localhost:8080/swagger-ui/index.html
Admin Portal:   http://localhost:3000

---

## Tech Stack

| Layer         | Technology                          |
|---------------|-------------------------------------|
| Backend       | Spring Boot 3.2 (Java 17)           |
| Database      | PostgreSQL 15 + PostGIS 3.3         |
| Cache         | Redis 7                             |
| Auth          | API Keys + JWT                      |
| Container     | Docker + Kubernetes (EKS/AKS)       |
| API Docs      | OpenAPI 3 / Swagger UI              |
| Frontend      | React 18                            |

---

## Address Code Format

```
NRB-KAS-04F3A
│    │   └── 5-char random (alphanumeric, no ambiguous chars)
│    └────── Sub-county code (3 chars)
└─────────── County code (3 chars)
```

**Capacity**: 31⁵ = ~28.6 million unique codes per county-subcounty prefix.

---

## Core API Endpoints

| Method | Endpoint                                  | Description                    |
|--------|-------------------------------------------|--------------------------------|
| POST   | /api/v1/addresses                         | Create digital address         |
| GET    | /api/v1/addresses/{code}                  | Retrieve by code               |
| GET    | /api/v1/addresses/nearest?lat=&lng=       | Nearest address to coordinates |
| GET    | /api/v1/addresses/nearby?lat=&lng=&radius=| Radius search                  |
| GET    | /api/v1/addresses                         | List tenant addresses          |
| POST   | /api/v1/addresses/{code}/deliveries       | Record delivery event          |
| DELETE | /api/v1/addresses/{code}                  | Soft-delete address            |
| POST   | /api/v1/admin/tenants                     | Onboard business               |
| GET    | /api/v1/admin/stats                       | Platform statistics            |

---

## Authentication

Include your API key in every request:
```
X-API-Key: dak_live_A3kR9mXp2vQzL8nF4wYtG6dJ5hBC7sWE
```

Admin endpoints require JWT Bearer token.

---

## Pricing Tiers

| Tier       | Monthly   | Addresses | API Calls/mo |
|------------|-----------|-----------|--------------|
| Starter    | $49       | 1,000     | 5,000        |
| Growth     | $299      | 50,000    | 200,000      |
| Enterprise | Custom    | Unlimited | Custom SLA   |

---

## Environment Variables

| Variable               | Description                        | Default               |
|------------------------|------------------------------------|-----------------------|
| DB_URL                 | PostgreSQL JDBC URL                | localhost:5432/...    |
| DB_USERNAME            | Database username                  | dakuser               |
| DB_PASSWORD            | Database password                  | (required)            |
| REDIS_HOST             | Redis hostname                     | localhost             |
| JWT_SECRET             | JWT signing secret (min 256-bit)   | (required in prod)    |
| SPRING_PROFILES_ACTIVE | Spring profile                     | prod                  |

---

## Running Tests

```bash
mvn test
```

---

## Deploy to Kubernetes

```bash
kubectl apply -f k8s/deployment.yaml
```

---

## License

Proprietary — Digital Address Kenya © 2026
