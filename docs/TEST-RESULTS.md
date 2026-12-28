# Verification record — 24 December 2026

## Built and exercised

- JDK **21.0.13.1**, Maven **3.9.11**, Vaadin Flow **25.4.1**, Spring Boot **4.2.1**.
- Production Maven package: **BUILD SUCCESS**, executable Spring Boot JAR. Vaadin runtime log verified production mode.
- `mvn -DforkCount=0 test`: **5 tests, 0 failures, 0 errors, 0 skipped**. Tested against database-backed service using H2 PostgreSQL mode, including concurrency, transactional reservation, offered-side shared-item conflict, stale revision/plan, review and contact eligibility, block/media permissions, admin evidence, suspension, cancellation before and after confirmation, and dispute resolution.
- Live HTTP security smoke against the production JAR: **12 checks passed**. Includes anonymous API/media denial, CSRF registration, session login, non-admin rejection, missing token rejection, Vaadin-looking query parameter cannot bypass CSRF, valid token update.
- Live HTTP trade smoke: **10 assertions passed** across distinct session cookies, persisted listing and search, valid JPEG re-encoding, nonparticipant offer denial, stale counter denial, correct accepted direction, reservation, both confirmations, review duplicate prevention and notifications.
- File-based H2 database reopened between app startups; prior active listing appeared in a later browser session. Synthetic local test records were not shipped in the source ZIP or runnable JAR.

## PostgreSQL verification

**PASS** against an actual PostgreSQL **17.12** server, initialized in a disposable local environment. The production JAR started with the `prod` Spring profile and PostgreSQL JDBC connection, initialized the schema and administrator, and both live HTTP security and trade scripts passed. The test used a loopback-only override of the Secure cookie to allow local HTTP; HTTPS cookie behavior on a deployed public host was not verified.

## Browser validation

**PASS** in Chromium 156 against the actual packaged application: register a new account, log in, navigate the marketplace and My items, open the listing editor, and check a 390 px wide mobile layout for horizontal page overflow. Desktop, editor and mobile screenshots were inspected. The API suite exercised photo upload and exchange logic; a full human browser interaction for every offer/moderation screen was not exhaustively tested.

## Reproduce

Start a **disposable** local instance (never run against production data), then:

```shell
python3 scripts/http-security-smoke.py --disposable
python3 scripts/http-trade-smoke.py --disposable
```

For browser checks, install Playwright in an isolated development directory or set `NODE_PATH` to one containing Playwright; install its Chromium browser. Run:

```shell
node scripts/browser-smoke.cjs --disposable http://127.0.0.1:8080
```

These smoke tests create synthetic accounts and listings. They are test scripts, not seed data in production.

## Not yet a public launch certification

Production HTTPS and target-host operational configuration, backup/restore, accessibility and load assessment, moderator staffing, privacy/terms, email verification/recovery, and abuse/rate-limit deployment policy remain before a broad public launch. See the launch checklist. The original proposal lists AI matching, paid checkout, managed delivery and identity verification as future options; this version deliberately excludes them.
