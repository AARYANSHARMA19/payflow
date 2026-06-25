# PayFlow

A distributed **payment processing & fraud-detection API** built with Java 17 and
Spring Boot. It accepts payments over a JWT-secured REST API, scores each
transaction for fraud with a pluggable rule engine, persists the result, and
publishes a domain event for downstream consumers.

## Architecture

```
                +-------------------+      JWT       +------------------------+
   client  ---> |  AuthController   |  ---token--->  |   PaymentController     |
                | /api/auth/token   |                |   /api/payments         |
                +-------------------+                +-----------+------------+
                                                                 |
                                                  rate limit (in-memory / Redis)
                                                                 |
                                                     +-----------v-----------+
                                                     |    PaymentService     |
                                                     |  - idempotency check  |
                                                     |  - fraud scoring      |
                                                     |  - persist + publish  |
                                                     +-----+-----------+-----+
                                                           |           |
                                            +--------------v--+   +----v--------------------+
                                            | FraudScoring    |   | PaymentEventPublisher   |
                                            | Service (rules) |   | (in-memory / Kafka)     |
                                            +-----------------+   +-------------------------+
                                                           |
                                            PostgreSQL (H2 for local/test)
```

## Key features

- **Idempotent payments** — an `Idempotency-Key` header makes retries safe; a unique DB constraint plus race handling guarantees a single charge.
- **Pluggable fraud rules** — `AmountThresholdRule`, `VelocityRule`, `BlockedCountryRule` each implement `FraudRule`; scores are summed (capped at 100) and mapped to `APPROVE` / `REVIEW` / `DECLINE`. Add a rule by registering a new bean.
- **Stateless JWT security** — HMAC-signed tokens validated by a `OncePerRequestFilter`.
- **Pluggable infrastructure** — `RateLimiter` and `PaymentEventPublisher` have in-memory defaults (zero external dependencies) and Redis/Kafka implementations activated by the `prod` profile.
- **Tested** — JUnit 5 unit + integration tests and a data-driven Spock specification, following a test-driven workflow.

## Tech stack

Java 17 · Spring Boot 3.3 · Spring Security · Spring Data JPA · PostgreSQL · Redis · Apache Kafka · JUnit 5 · Spock · Docker · GitHub Actions

## Run it

### Locally (zero dependencies — H2 + in-memory beans)

```bash
mvn spring-boot:run
```

### Full stack (PostgreSQL + Redis + Kafka via Docker)

```bash
docker compose up --build
```

## Try the API

```bash
# 1. Get a token
TOKEN=$(curl -s -X POST localhost:8080/api/auth/token \
  -H 'Content-Type: application/json' \
  -d '{"username":"alice","password":"pw"}' | sed 's/.*"token":"\([^"]*\)".*/\1/')

# 2. Submit a payment (idempotent via the Idempotency-Key header)
curl -s -X POST localhost:8080/api/payments \
  -H "Authorization: Bearer $TOKEN" \
  -H "Idempotency-Key: order-1001" \
  -H 'Content-Type: application/json' \
  -d '{"customerId":"c1","amount":120.00,"currency":"EUR","country":"HU"}'
```

## Run the tests

```bash
mvn clean verify
```

## Configuration

Key properties (see `src/main/resources/application.yml`):

| Property | Meaning |
|----------|---------|
| `app.jwt.secret` | HMAC signing key (override via `APP_JWT_SECRET`). |
| `app.fraud.amount-threshold` | Amount above which the amount rule fires. |
| `app.fraud.velocity-threshold` | Recent-transaction count that fires the velocity rule. |
| `app.fraud.blocked-countries` | Country codes that are auto-declined. |
| `app.fraud.review-score` / `decline-score` | Score thresholds for the decision. |
| `app.ratelimit.requests-per-minute` | Per-caller request quota. |
