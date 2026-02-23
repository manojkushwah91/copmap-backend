## CopMap Backend (Spring Boot)

Backend service for a police operations screening task. It models patrolling and bandobast operations, officer assignment, live monitoring, alerts, and audit trails.

### Domain overview

- **Patrolling**: Routine area coverage by beat officers; focus on continuous movement, coverage of hotspots, and visibility.
- **Bandobast / Nakabandi**: Event‑based deployments and checkpoints (e.g. rallies, VIP movement, roadblocks) with fixed posts and stronger supervision.
- **Roles**
  - **OFFICER**: Executes operations, sends locations and alerts from the field.
  - **PLANNER**: Creates operations and assigns officers.
  - **SUPERVISOR**: Monitors live operations and closes them with an audit trail.

### Architecture

- **Monolith** Spring Boot 3 / Java 17 application.
- **Database**: PostgreSQL with JSONB for geo areas.
- **Redis**: Caching, location snapshots, pub/sub notifications.
- **WebSockets (STOMP)**: `/ws` endpoint, `/app/location` for officer updates, `/topic/monitor/{opId}` for supervisor dashboards.
- **JWT Auth**: Stateless security with roles `OFFICER`, `PLANNER`, `SUPERVISOR`.
- **Reporting & Audit**: iText‑based PDF reports and `Audit` entity for lifecycle logging.

_Future split_: this monolith can split into `UserService`, `OperationService`, and `MonitorService` communicating via Kafka for live streams and audit replication.

### Features implemented

- **Operations**
  - Create PATROL / BANDOBAST operations with GeoJSON area and time window.
  - Assign officers with availability check (no duplicate assignment to same op; closed ops are immutable).
  - Close operations and evict them from Redis cache.
  - Generate PDF reports including assignments, recent locations, alerts, and audit trail.
- **Assignments**
  - `AssignmentService` encapsulates assignment rules.
  - Audit entries for create / assign / close.
- **Live monitoring**
  - `LocationService` persists locations, caches last location per officer/op in Redis (TTL 5 minutes), and broadcasts over WebSocket.
- **Alerts & notifications**
  - `AlertService` maps `AlertDTO` to entity (including `operationId` / `userId`).
  - Publishes to Redis `alerts` channel.
  - `NotificationService` subscribes and logs mock “email/FCM” notifications.
- **Security**
  - JWT‑based auth with `/auth/register` and `/auth/login`.
  - Role‑based method security on controllers.
- **Swagger/OpenAPI**
  - Springdoc UI at `/swagger-ui.html` (or `/swagger-ui/index.html`).
  - Controllers annotated with `@Operation` summaries.

### Running locally

#### Prerequisites

- Java 17+
- Maven 3.8+
- Docker + Docker Compose

#### Run with Maven only

```bash
mvn spring-boot:run
```

Services expected:

- PostgreSQL on `localhost:5432` with DB `copmap` (see `application.yml`).
- Redis on `localhost:6379`.

#### Build JAR

```bash
mvn clean package
```

This produces `target/backend-0.0.1-SNAPSHOT.jar`.

### Docker & Docker Compose

1. **Build the JAR** (required for the Dockerfile pattern):

```bash
mvn clean package
```

2. **Run the stack**:

```bash
docker-compose up --build
```

This starts:

- `copmap-postgres` (PostgreSQL)
- `copmap-redis` (Redis)
- `copmap-backend` (Spring Boot app on port `8080`)

### API overview

- **Auth**
  - `POST /auth/register` – create user with role.
  - `POST /auth/login` – returns JWT token.
- **Operations**
  - `POST /operations` – create operation (PLANNER).
  - `POST /operations/{id}/assign/{userId}` – assign officer (PLANNER).
  - `POST /operations/{id}/close` – close operation (SUPERVISOR).
  - `GET /operations/{id}/report` – download PDF report bytes.
- **Alerts**
  - `POST /alerts` – send an alert from the field (OFFICER).
- **WebSocket**
  - Endpoint: `/ws` (SockJS).
  - Client sends location DTO to `/app/location`.
  - Supervisors subscribe to `/topic/monitor/{opId}`.

### WebSocket example (pseudo‑flow)

1. Officer connects to `/ws` via STOMP.
2. Officer sends JSON:

```json
{
  "operationId": "OPERATION_UUID",
  "userId": "OFFICER_UUID",
  "latitude": 19.07,
  "longitude": 72.87,
  "timestamp": "2026-02-23T12:00:00"
}
```

to destination `/app/location`.
3. Supervisors subscribed to `/topic/monitor/OPERATION_UUID` receive live updates.

### Testing strategy

- **Service tests**: Alert and Audit services verified with mocked repositories / Redis.
- **Controller tests**: Basic web tests for operation and auth flows (HTTP mapping, status codes).
- **Next steps** (if extended):
  - Full security tests with JWT filters.
  - Performance tests around WebSocket load and Redis behavior.

### Bandobast vs Patrolling coverage

- **Patrolling**: Fully implemented as the general operation flow (create, assign, monitor, close, report).
- **Bandobast**: Uses the same operation model but could be further extended with:
  - Static posts and sectors.
  - Crowd‑density alerts and capacity thresholds.
  - Dedicated briefing/debriefing reports.

### Diagrams and demo

- **Diagrams**: Placeholder – architecture and sequence diagrams can be added here (e.g. using PlantUML or external links).
- **Demo video**: Placeholder link – add a short Loom/YouTube walkthrough of the API + WebSocket monitoring.

