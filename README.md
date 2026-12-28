# energy-project

## Local observability

Run `docker compose up -d observability` to start Grafana, the OpenTelemetry
Collector, Prometheus, Tempo and Loki together. The full Compose startup
includes them too. Only Grafana and OTLP/HTTP are published on loopback.

Start or restart each Java service with `.\mvnw.cmd spring-boot:run` in its
directory using JDK 25. Maven prepares and attaches the OpenTelemetry agent.
It exports JVM and HTTP metrics every 10 seconds, distributed traces and
Logback records to `http://localhost:4318`. HTTP and Kafka instrumentation
propagate trace context. Logs written inside a span include its trace ID.

For an IntelliJ Application configuration or packaged JAR/WAR, run
`.\mvnw.cmd process-classes` first and add these VM options using the
absolute agent path and the service's Spring application name.

```text
-javaagent:<service-directory>/target/otel-agent.jar -Dotel.service.name=apigateway -Dotel.metric.export.interval=10000
```

Open [Enerlytics overview](http://localhost:3000/d/enerlytics) in Grafana.
Request [gateway Swagger](http://localhost:9000/swagger-ui.html) several
times over 30 seconds so Prometheus has multiple samples for rates.
In Explore, search Tempo with `{ resource.service.name = "apigateway" }`
or Loki with `{service_name="apigateway"}`. Copy a log's trace ID into
Tempo to inspect its request. The device service uses `device-service`.

This stack is for local development. The named volume persists telemetry
across restarts. Logs may contain user IDs and consumption data. Keep access
local. Set `OTEL_SDK_DISABLED=true` before launching to disable export or
`OTEL_EXPORTER_OTLP_ENDPOINT` to select another collector.

## Swagger and OpenAPI

Start the Java applications separately after starting infrastructure with `docker compose up -d`.
Open [gateway Swagger UI](http://localhost:9000/swagger-ui.html) and select a service.
The gateway fetches each document on demand, so the selected service must be running.
Documentation is public. For **Try it out** through the gateway, click **Authorize**
and paste a Keycloak access token without the Bearer prefix. API requests still require a valid JWT.
A 502 while loading a document means the gateway could not retrieve that service's specification.

| Service | Direct Swagger UI | Direct OpenAPI JSON | Gateway specification |
| --- | --- | --- | --- |
| user | [UI](http://localhost:8080/swagger-ui.html) | [JSON](http://localhost:8080/v3/api-docs) | [user](http://localhost:9000/v3/api-docs/user) |
| device | [UI](http://localhost:8081/swagger-ui.html) | [JSON](http://localhost:8081/v3/api-docs) | [device](http://localhost:9000/v3/api-docs/device) |
| ingestion | [UI](http://localhost:8082/swagger-ui.html) | [JSON](http://localhost:8082/v3/api-docs) | [ingestion](http://localhost:9000/v3/api-docs/ingestion) |
| usage | [UI](http://localhost:8083/swagger-ui.html) | [JSON](http://localhost:8083/v3/api-docs) | Direct only |
| insight | [UI](http://localhost:8085/swagger-ui.html) | [JSON](http://localhost:8085/v3/api-docs) | [insight](http://localhost:9000/v3/api-docs/insight) |

Each direct service also serves YAML at `/v3/api-docs.yaml`. Direct requests bypass the gateway.
Run `./check-openapi.ps1` in PowerShell from the repository root with all six HTTP applications running.
It reads only documentation endpoints.

### Walk through a reading

1. Create a profile with `POST /api/v1/user`. Use its returned ID as `userId` in
   `POST /api/v1/device/create`. Omit server-assigned IDs on both requests.
2. Send a reading to `POST /api/v1/ingestion` using the returned device ID and a current UTC timestamp.

   ```json
   {"deviceId":42,"energyConsumed":0.75,"timestamp":"2026-12-28T09:30:00Z"}
   ```

3. A 201 response starts asynchronous processing. Allow time for Kafka delivery and the InfluxDB batch write.
   Query `GET http://localhost:8083/api/v1/usage/1?days=3` with the actual user ID and a positive day count.
4. Configure `MISTRAL_API_KEY` before starting insightservice. Use `GET /api/v1/insight/overview/{userId}`
   or `GET /api/v1/insight/saving-tips/{userId}` for a three-day analysis.

### Alert service (8084)

This Kafka consumer has no application HTTP operations. Usage publishes qualifying
alerts to `energy-alerts` for users with alerts enabled. Example message:

```json
{"userId":1,"message":"Energy threshold exceeded","threshold":15.0,"energyConsumed":16.2,"email":"ada@example.org"}
```

The threshold and measured consumption use the same energy unit. Inspect events in
[Kafka UI](http://localhost:8070) and delivered email in [Mailpit](http://localhost:8025).

# Get started

## How to start
First thing you need to do is to run the docker containers.

run the following command in the root directory of the project
```
docker compose up -d
```

to stop the container do
```
docker compose down
```

You might have deleted the previous volumes if you are encountering an error.
