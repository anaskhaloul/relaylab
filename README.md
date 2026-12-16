# RelayLab

RelayLab is a webhook delivery reliability simulator. Publish sample events to simulated receivers, inspect every response attempt, pause receivers, retry deliveries, and observe capped exponential backoff. It deliberately never sends traffic to external URLs.

## Start the application

Requirements: Docker Desktop with its Linux engine running.

```powershell
docker compose up --build
```

Open <http://localhost:8084>. The app loads example receivers and event history on first start. Data is stored in an in-memory H2 database and resets when the container is recreated.

## What to try

1. Send an `order.created` or `payment.flagged` sample event.
2. Check its status and attempt history in Recent deliveries.
3. Failed attempts are retried automatically with exponential delays, up to five total attempts.
4. Retry an eligible event immediately or pause a receiver to see which destinations accept new events.
5. Reuse an idempotency key to avoid creating duplicate deliveries for the same receiver.

Receiver success rates are configurable seed values and are sampled locally. A success is represented as HTTP 202; a failure is represented as a simulated HTTP 503. The UI clearly marks this as simulation, and the service does not perform outbound network calls.

## API

| Method | Path | Purpose |
|---|---|---|
| GET | `/api/dashboard` | Delivery metrics, receiver list, and recent delivery attempts |
| GET | `/api/endpoints` | List simulated receivers |
| PUT | `/api/endpoints/{id}/toggle` | Pause or activate a receiver |
| GET | `/api/deliveries` | Recent delivery history |
| POST | `/api/events` | Publish an event to matching active receivers |
| POST | `/api/deliveries/{id}/retry` | Run an eligible retry immediately |

Example event body:

```json
{
  "eventType": "order.created",
  "idempotencyKey": "order-1044-created",
  "payload": { "orderId": 1044, "total": 79.95 }
}
```

## Stack and scope

Java 8, Spring Boot 2.7, Spring MVC, Spring Data JPA, H2, HTML, CSS, and JavaScript. The project demonstrates REST API design, persistence, idempotency, event routing, scheduled retries, and a small operational dashboard. It is an educational simulator, not a production webhook gateway; durable storage, authentication, signature verification, and real receiver transport are intentionally out of scope.
