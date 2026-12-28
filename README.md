# Hat-bodol · হাত বদল

**What you have can be what someone else needs.** A Java, database-backed, peer-to-peer product-exchange marketplace scoped to the supplied 22 December 2026 proposal. No payments or cash checkout. This repository contains application source, a local database setup, a PostgreSQL deployment recipe and automated tests.

## Quick start (Mac, Linux, Windows)

Requirements: Java Development Kit 21 (not just a JRE), Apache Maven 3.9+, and an Internet connection for dependency downloads. Use Node.js 26 where Vaadin's frontend bundle must be built; Vaadin can also manage a compatible Node installation. See [Vaadin production build documentation](https://vaadin.com/docs/latest/flow/production/production-build).

1. Extract the source ZIP, open a terminal in the `hat-bodol` directory (where `pom.xml` is), and check:

   ```shell
   java -version
   mvn -v
   ```

2. Build the runnable production JAR, then run it with the local persistent H2 database:

   ```shell
   mvn -Pproduction clean package
   java -jar target/hat-bodol-1.0.0-SNAPSHOT.jar
   ```

   If you already downloaded the supplied executable JAR, skip Maven and run `java -jar Hat-bodol.jar` from a writable project directory.

   Open **http://localhost:8080**. Create two accounts through Register, upload real photos of test items, and follow the flow below. Allow a moment for the embedded web server and database to initialize. The DB is saved in `data/`; registration starts with no fake accounts or listings.

   Windows PowerShell uses the same Maven command. Environment settings below use `$env:NAME="value"` instead of shell `export NAME=value`.

3. To initialize an administrator before the first local start, set secrets in your shell or a secret manager:

   ```shell
   export HATBODOL_ADMIN_EMAIL='admin@example.invalid'
   read -rs -p 'Initial admin password: ' HATBODOL_ADMIN_PASSWORD; echo
   export HATBODOL_ADMIN_PASSWORD
   java -jar target/hat-bodol-1.0.0-SNAPSHOT.jar
   ```

   Use your real admin email and a strong unique password (10–72 UTF-8 bytes; preferably >=16 characters). A configured address that belongs to an existing ordinary user cannot be automatically promoted. No default admin password is shipped. Do not paste credentials in chat. Run the initial setup privately; remove the bootstrap password from the environment after successful creation. Registration is for ordinary users; administration is restricted.

## Why Vaadin Flow

The proposal describes a shared timeline for general users in Bangladesh, not a desktop program on one computer. Vaadin Flow is a Java UI framework that renders browser applications: UI behavior, forms, event listeners, and navigation are Java; a thin CSS theme controls layout. Users do not need Java installed. It supports desktop and mobile layouts on the same URL. JavaFX and Swing are good desktop UI choices but would require client installation and a separately structured networking layer for this marketplace.

The Spring Boot app embeds its own web server. Java views and authenticated REST endpoints use a single shared domain/business service. Spring JDBC integrates with the relational database. The Java UI uses real persisted records, not sample JSON or browser-only storage.

## First complete trade

- Register two test users in two separate browser profiles. User A lists a keyboard; User B lists headphones and a book. Supply genuine JPEG/PNG images, description, condition, area, preference and optional approximate BDT value.
- B browses A's listing and offers one or more of B's own **active** products. A can reject, counter with another combination, or accept the latest terms.
- On acceptance, all agreed products become reserved together; other pending offers involving them become unavailable. Handover details and reminders are visible to the pair.
- Both users confirm the agreed handover (independently). Items remain reserved after the first confirmation; the second completes the exchange and makes reviews available.
- Each user may leave one review of the other. Try cancellation, reporting, block/unblock, and login with the configured admin to review reports.
- Profiles expose only a general location by default. Contact sharing is opt-in for an active agreed exchange. Use public meeting places and inspect goods before handover.

## Tests and production build

```shell
mvn test
mvn -Pproduction clean package
java -jar target/hat-bodol-1.0.0-SNAPSHOT.jar
```

Tests use isolated data. If your restricted environment does not permit the test JVM to attach, run `mvn -DforkCount=0 test` (verified during development). See `docs/TEST-RESULTS.md` for the recorded results on the delivered revision. Read `docs/QA-REVIEW.md` and `docs/LAUNCH-CHECKLIST.md` before exposing the service to real users. A production package is not proof of a secure public launch.

## Deployment (private pilot first)

An example multi-stage `Dockerfile` and `compose.yaml` create a local production instance with PostgreSQL and persistent named-volume storage, exposed only on 127.0.0.1. Create a copy of `.env.example` called `.env` and set real unique secrets locally. Do not deploy with placeholder values. Run:

```shell
docker compose config --quiet
docker compose up -d --build
docker compose logs -f app
```

Place a managed TLS reverse proxy in front of port 8080 with WebSocket support, forward only trusted proxy headers, configure DNS and HTTPS, and verify Secure/HttpOnly/SameSite cookies. Secure cookies are enabled by the production profile; use HTTPS when testing it. Do not expose the database or the raw app port publicly. For a non-Docker deployment, set `SPRING_PROFILES_ACTIVE=prod`, `HATBODOL_DB_URL`, `HATBODOL_DB_USER`, `HATBODOL_DB_PASSWORD` and optionally the initial admin bootstrap variables before starting the production JAR. Use an authenticated DB connection on a private network; use TLS for remote DB links. Back up the database and test restoring it. Photos are stored in the DB, so backups include images. Never run `docker compose down -v` on live data.

The application is designed for one app instance plus one DB in the initial pilot. Vaadin server-side UI sessions need sticky routing and a deliberate session strategy when scaling replicas. Review SQL migration/versioning before schema changes.

## Configuration and external services

| Setting | Usage |
|---|---|
| `PORT` | Listen port (default 8080) |
| `HATBODOL_DB_URL` | Local H2 file or PostgreSQL JDBC URL |
| `HATBODOL_DB_USER`, `HATBODOL_DB_PASSWORD` | Database credentials (production secret) |
| `HATBODOL_ADMIN_EMAIL`, `HATBODOL_ADMIN_PASSWORD` | First admin bootstrap; not hardcoded |
| `HATBODOL_SECURE_COOKIE` | Local false by default; production forces true |

Core product swap, in-app notices, and direct exchange conversation need no external API key. External email verification/recovery, outbound push/email notifications, identity verification and cloud image storage remain deliberate production/future integrations, not silently simulated. To enable email verification, first choose an email provider, create a verified sending domain and API key (secret manager), then implement and test token emails, expiry, rate limits and recovery; no claim of a live email integration is made.

See `API.md` for endpoint groups, `docs/PROPOSAL-TRACEABILITY.md` for feature mapping and data model, and `docs/LAUNCH-CHECKLIST.md` for owner decisions.

For a separate online demonstration with fictional product listings, see [Online demo deployment](docs/ONLINE-DEMO-DEPLOYMENT.md). The demo seed and test scripts use the same real backend as the browser application.
