# Backend archive

This archive contains the Spring Boot backend source, Maven wrapper, and the packaged JAR produced during verification.

## Verified in the packaging environment

- `.\mvnw.cmd test` completed with `BUILD SUCCESS`.
  - `Tests run: 1, Failures: 0, Errors: 0, Skipped: 0`
  - The Spring Boot test connected to the configured local PostgreSQL database at `jdbc:postgresql://localhost:5432/clubwie`.
- `.\mvnw.cmd -DskipTests package` completed and produced `target/ClubWie-0.0.1-SNAPSHOT.jar`.

No database was reset or dropped.

## Run locally

Requirements: Java 17+ and PostgreSQL.

If `java -version` does not show Java 17+, set `JAVA_HOME` to a Java 17+ installation before running Maven or the JAR.

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/clubwie"
$env:DB_USER = "postgres"
$env:DB_PASSWORD = "your-password"
$env:ADMIN_EMAIL = "admin@example.com"
$env:ADMIN_PASSWORD = "a-strong-password"
$env:CORS_ORIGINS = "http://localhost:4200,http://localhost:4201,http://localhost:4202"

java -jar .\target\ClubWie-0.0.1-SNAPSHOT.jar
```

The seeded admin is created only when the admin table is empty.

## Backend changes in this delivery

- Only one admin level exists: `ADMIN`. No `SUPER_ADMIN` was introduced.
- Added actualities API: `GET/POST/PUT/DELETE /api/actualities`.
- Added member-self endpoints: `GET /member/me`, `GET /member/me/events`, `PUT /member/me`.
- Security rules distinguish admin, member, and public endpoints.
- Members can only unregister themselves from events; admins can unregister any member.
- CORS defaults to the three local frontend origins.
