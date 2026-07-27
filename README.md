# Delivery Platform

A courier delivery platform built as five Spring Boot microservices. Customers place delivery
orders, an admin assigns them to a free courier, and once the parcel is delivered the courier is
paid automatically and the customer is notified at every step.

Java 21, Spring Boot 3.3, MySQL 8, RabbitMQ, Liquibase, Gradle multi-project build.

## Services

| Service           | Port | Database          | Responsibility                                                        |
|-------------------|------|-------------------|-----------------------------------------------------------------------|
| `ms-user`         | 8081 | `user_db`         | Registration, login, JWT access/refresh tokens, user profiles         |
| `ms-courier`      | 8082 | `courier_db`      | Courier registry and availability (`FREE` / `BUSY` / `OFFLINE`)       |
| `ms-order`        | 8083 | `order_db`        | Order lifecycle, pricing, courier assignment, transactional outbox    |
| `ms-payment`      | 8084 | `payment_db`      | Courier payouts and running balances                                  |
| `ms-notification` | 8085 | `notification_db` | Turns order events into per-customer notifications                    |

Each service owns its own schema, migrated by Liquibase on start-up, and exposes Swagger UI at
`http://localhost:<port>/swagger` and a health check at `/actuator/health`.

## Order lifecycle

```
CREATED ──assign──> ASSIGNED ──pickup──> PICKED_UP ──deliver──> DELIVERED
   │                    │
   └────────reject──────┴──> REJECTED
```

Only `ms-order` writes order state. Every transition also writes a row to its `outbox_events`
table inside the same database transaction, so an event can never be published for a state change
that was rolled back. A scheduled dispatcher polls that table and publishes to the
`delivery.exchange` topic exchange, then marks the row `SENT`.

Consumers react to the published events:

| Routing key      | `ms-courier`             | `ms-payment`                          | `ms-notification`     |
|------------------|--------------------------|---------------------------------------|-----------------------|
| `order.created`  | –                        | –                                     | notifies the customer |
| `order.assigned` | marks the courier `BUSY` | –                                     | notifies the customer |
| `order.picked-up`| –                        | –                                     | notifies the customer |
| `order.delivered`| marks the courier `FREE` | records the payment, credits the balance | notifies the customer |
| `order.rejected` | marks the courier `FREE` | –                                     | notifies the customer |

Every consumer queue has a dead-letter queue on `delivery.dlx`, and the payment and notification
handlers are idempotent, so a redelivered message never pays a courier or notifies a customer twice.

## Pricing and payouts

Order price is `base-fee + (per-km × distanceKm)`, floored at `min-price` (defaults: 2.50, 0.90,
3.00). On delivery the courier earns `payment.earning-rate` of the order price (default 80%); the
rest is the platform's margin. The courier's `balance` tracks their earnings and `turnover` tracks
the gross value they have delivered.

## Security

`ms-user` issues HS512-signed JWTs holding the subject email, role and user id. The other four
services validate the same shared secret statelessly — there is no session and no call back to
`ms-user` to verify a token. When `ms-order` calls `ms-courier` over Feign it forwards the caller's
`Authorization` header.

Roles are `ADMIN`, `COURIER` and `CUSTOMER`. Registration always creates a `CUSTOMER`; promoting
someone to `ADMIN` is a deliberate database operation:

```bash
docker compose exec mysql mysql -uroot -ppassword -D user_db -e "UPDATE users SET role='ADMIN' WHERE email='you@example.com';"
```

Log in again afterwards — the new role only appears in a freshly issued token.

## Running it

Build the jars first, since each `Dockerfile` copies the artifact the Gradle build produces:

```bash
./gradlew clean build
```

Then start everything:

```bash
docker compose up -d --build
```

MySQL and RabbitMQ come up first and the services wait for both to report healthy. RabbitMQ's
management UI is at `http://localhost:15672` (guest/guest). MySQL is published on host port `3308`.

Check that all five are up:

```bash
for p in 8081 8082 8083 8084 8085; do curl -s localhost:$p/actuator/health; echo; done
```

To run a single service against the infrastructure only, start just `mysql` and `rabbitmq` and use
the `local` profile, which is the default and points at `localhost:3308`:

```bash
docker compose up -d mysql rabbitmq
./gradlew :ms-order:bootRun
```

### Profiles

`local` (default) and `dev` carry working defaults for a developer machine. `prod` requires
everything to be supplied through the environment — `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`,
`DB_PASSWORD`, `RABBITMQ_HOST`, `RABBITMQ_USER`, `RABBITMQ_PASS`, `JWT_SECRET`, and
`COURIER_SERVICE_URL` for `ms-order`. `docker compose` runs the services on `prod`.

The committed JWT secret is a development default. Set `JWT_SECRET` to a real secret of at least
64 bytes before deploying anywhere that matters.

## Tests

```bash
./gradlew test
```

Tests run entirely on an in-memory H2 database with the Rabbit listeners disabled, so no Docker
containers are needed. The suite covers pricing, the legal and illegal state transitions, order
ownership checks, payout maths, and the idempotency of the payment and notification consumers.

## A full walkthrough

```bash
# register a customer and keep the access token
TOKEN=$(curl -s -X POST localhost:8081/api/v1/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"username":"cust1","email":"cust@delivery.az","password":"Passw0rd!"}' \
  | python3 -c 'import sys,json;print(json.load(sys.stdin)["accessToken"])')

# place an order
curl -s -X POST localhost:8083/api/v1/orders \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"pickupAddress":"28 May 5","deliveryAddress":"Nizami 10","distanceKm":12.5}'

# see the notifications it produced
curl -s localhost:8085/api/v1/notifications/my -H "Authorization: Bearer $TOKEN"
```

Assigning, picking up and delivering that order needs an `ADMIN` token, and a courier has to exist
first (`POST /api/v1/couriers`). Events are published by a poller, so allow a few seconds before
the courier status, payment and notifications reflect a transition.
