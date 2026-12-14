# User service

Use JDK 25. From this directory, run `./mvnw.cmd spring-boot:test-run` in PowerShell
or launch `LocalUserServiceApplication` in IntelliJ after reloading Maven.
The local launcher uses in-memory H2 by default. Data disappears on shutdown.
The server listens on port 8080 and currently has no application routes.

For MySQL, set `SPRING_DATASOURCE_URL` (for example, `jdbc:mysql://localhost:3306/enerlytics`
for an existing database), `SPRING_DATASOURCE_USERNAME` and `SPRING_DATASOURCE_PASSWORD`
in the run environment. Launch `UserServiceApplication` or run `./mvnw.cmd spring-boot:run`.
These settings also override H2 during tests and local runs, so keep them scoped
to the MySQL run configuration.
