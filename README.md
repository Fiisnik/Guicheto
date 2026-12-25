# Guicheto

Click & Collect shared by several food shops. The customer orders, pays and picks up at the chosen time. No product is sold twice, and no shop sees another shop's data.

**Work in progress.** Today, the repository contains the design and the foundation of the backend: startup, a database with two roles, access closed by default, quality checks. A merchant can log in and gets a token tied to their shop. The rest is not written yet.

## Run

You need Docker. Copy `.env.example` to `.env`, choose three passwords and the token secret in it (`openssl rand -base64 48`), then:

```
docker compose up --build
```

- Application health: http://localhost:8080/actuator/health
- API description: http://localhost:8080/swagger-ui.html

No account is created by default, and there is no screen to create one yet.

`docker compose down -v` stops everything and erases the database.

## Test

You need Java 25 and Docker. Maven downloads itself.

```
cd backend
./mvnw verify                 everything, as before pushing code
./mvnw verify -DskipITs       quality checks and fast tests, without Docker
./mvnw verify -Pcontainers    only the PostgreSQL tests
./mvnw spotless:apply         formats the code
```

In PowerShell: `.\mvnw.cmd`. The CI runs the two middle commands, in parallel.

## Understand

- [Backend architecture](docs/architecture.md)
- [Business glossary](docs/glossary.md)
- [User stories and acceptance criteria](docs/user-stories.md)
