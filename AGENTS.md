# Enerlytics coding guide

## Build and run

- Use JDK 25. Each of the seven Spring Boot services has its own Maven wrapper and POM. There is no root Maven build.
- From the root, run `docker compose up -d` for infrastructure and `docker compose down` to stop it. Start the Java services separately.
- In a service directory, run `.\mvnw.cmd test`, `.\mvnw.cmd package`, or `.\mvnw.cmd spring-boot:run` in PowerShell.
- For batch writes and alert eligibility, run `.\mvnw.cmd -Dtest=UsageServiceTest test` from `usageservice`. The test mocks external clients.
- User, device and alert services target MySQL on port 3306, schema `enerlytics`. Check each service's `src/main/resources/application.yaml` for connection settings.
- In `user-service`, `.\mvnw.cmd spring-boot:test-run` adds H2 to the classpath. Check the effective datasource before testing. The YAML explicitly selects MySQL despite the README's H2 instructions.

## HTTP boundaries

- `apigateway` (9000) forwards `/api/v1/{user,device,ingestion,insight}/**` to `user-service` (8080), `deviceservice` (8081), `ingestionservice` (8082) and `insightservice` (8085), respectively.
- When changing public paths, check the matching `*ServiceRoutes.java` predicate, destination and fallback alongside the controller. Gateway destinations are hardcoded in Java.
- Use `UserController` for current user routes. It supports POST at `/api/v1/user` and GET, PUT and DELETE at `/{id}` relative to that path.
- Call `usageservice` (8083) directly at `GET /api/v1/usage/{userId}`. The gateway has no usage route. Check `UsageClient` in insight and `DeviceClient` and `UserClient` in usage when changing upstream APIs.
- Insight exposes `/overview/{userId}` and `/saving-tips/{userId}` under `/api/v1/insight`. Configure `MISTRAL_API_KEY` for Mistral calls.

## Trace readings and alerts

1. POST readings to `/api/v1/ingestion`. Both `IngestionService` and the usage listener use Kafka topic `energy-usage` despite the ingestion YAML value `energy-usage-events`.
2. `UsageService` writes batches to InfluxDB (8072). Keep the measurement `energy_usage`, tag `deviceId` and field `energyConsumed` in sync with both Flux queries.
3. Every ten seconds, usage resolves device ownership and user thresholds over HTTP and publishes qualifying alerts to `energy-alerts`.
4. `AlertService` (8084) consumes alerts. Inspect messages in Kafka UI (8070) and email in Mailpit (8025, SMTP 1025). Host Kafka clients use port 9094.

## Contract and simulation checks

- Event classes are service-local. Change both copies of `EnergyUsageEvent` (ingestion and usage) or `AlertingEvent` (usage and alert) together. Check consumer DTOs separately for HTTP changes.
- Before debugging unexpected readings, inspect both ingestion simulators. `simulation.enabled=false` gates `ContinousDataSimulator`, but `ParallelDataSimulator` has its own scheduled method without that condition.
