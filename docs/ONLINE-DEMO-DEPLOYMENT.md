# Hat-bodol web demo deployment
The Java Vaadin/Spring Boot application is already a browser website, not a desktop application. The app JAR runs on a server; visitors need only a web browser. Demo and real launch must use different databases.

## Recommended first hosted demo: Railway
Current documentation: [CLI deployment](https://docs.railway.com/cli/up), [PostgreSQL](https://docs.railway.com/databases/postgresql), [public domain](https://docs.railway.com/networking/domains/working-with-domains), [free-plan limits](https://docs.railway.com/pricing/free-plan).
- Sign in to the owner's Railway account, using the Free/Trial plan only if budget and resource limits permit. The free plan is usage-limited, can sleep, and cannot promise always-on service. Do not silently enable paid plans.
- Create a project and a new dedicated PostgreSQL database for the **demo**. Keep the DB private. Add a separate Java application service; upload this repository using Railway CLI (`railway up`) or link a private GitHub repository. The existing root Dockerfile builds the Java production application. Railway detects it automatically. No repository or hosting account is shipped within this source.
- In app service settings, configure the health check path `/login`, timeout 120s, one replica, restart on failure. Keep the platform's runtime port (`PORT`) and use private networking. For the Postgres service named `Postgres`, configure the app's environment using references (replace the service name if different):

```dotenv
SPRING_PROFILES_ACTIVE=prod
HATBODOL_DB_URL=jdbc:postgresql://${{Postgres.PGHOST}}:${{Postgres.PGPORT}}/${{Postgres.PGDATABASE}}?sslmode=require
HATBODOL_DB_USER=${{Postgres.PGUSER}}
HATBODOL_DB_PASSWORD=${{Postgres.PGPASSWORD}}
```

  Set initial admin email/password through provider secrets; do not include real values in Git, the demo archive, or chat. Use a strong unique password, then remove the secret after the first successful admin bootstrap. If private TLS or reference names differ, confirm actual provider settings instead of disabling certificate/encryption protection by default.

- Deploy the application, wait for healthy status, generate its HTTPS domain and verify the login screen. Inspect cookie flags and reverse proxy headers. Do not expose the database or origin port. Configure provider-side throttling/abuse controls before public traffic and use separate private admin credentials.
- Seed only after confirming the target points to the dedicated demonstration database. Use synthetic listings:
```shell
python3 -m pip install Pillow
python3 scripts/seed-demo.py --base https://<verified-demo-domain> --demo-only
```
  Seed records contain no real customer data; photos are generated illustrations. This script creates eight active items, three fictional owners and an independent viewer. Re-running duplicates listings; run exactly once on a fresh deployment. It performs real registration, login and uploads. Visitors may register fictional test accounts, and use two accounts for complete exchanges. Do not enter real personal contact details on the public demo.

- On a separate disposable test environment on the same host, run the remote test suite and confirm the full browser workflow across two independent sessions:
```shell
python3 scripts/http-security-smoke.py --base https://<verified-test-domain> --disposable --remote-demo
python3 scripts/http-trade-smoke.py --base https://<verified-test-domain> --disposable --remote-demo
```
  Scripts intentionally create records. They never delete data; do not use the public demo DB if preserving its curated listings. Confirm logs, restart and data persistence, browser mobile layout and moderator authorization. Take a backup and verify restore. After a successful separate staging test, seed the public demo and perform non-destructive checks before providing its actual URL.

## Status at 24 December 2026
- Existing production JAR and PostgreSQL tests passed on the development computer. Eight demo listings seeded and verified in a fresh local database; 12 HTTP security checks and 10 exchange checks passed again.
- External Railway hosting account access is required; the local environment could not resolve the provider's anonymous SSH trial, and the browser displayed a sign-in wall. No hosting resources, billing, domain, or external deployment were confirmed. Do not represent a local or example address as publicly accessible.
- Demo launch is not general production certification. Before enrolling real users, follow the privacy, product policy, identity/email recovery, abuse protection and operations checklist in LAUNCH-CHECKLIST.md.

**Additional local TLS verification:** Started the production Spring profile on loopback with a temporary trusted self-signed certificate and disposable H2 data. A certificate-verified HTTPS request passed and the session cookie included Secure, HttpOnly and SameSite=Lax. All 12 security and 10 exchange assertions passed over HTTPS, and eight demo listings were created and read from an independent authenticated session. The self-signed certificate and synthetic databases are not distribution artifacts. Provider-managed HTTPS and public-network browser access are still unverified.
