# Pilot and public-launch checklist

This source is a functional marketplace implementation. A live public service requires hosting and business decisions plus validation in that actual target environment. Do not describe an untested deployment as launch-ready.

## Before inviting a pilot
- Choose target geography/community, support contact, moderator owner and initial operating hours.
- Approve user-facing acceptable-use, prohibited-item, privacy and terms documents; local legal/compliance review is required before public launch. Current policy is a conservative starter, not legal advice.
- Configure a unique admin account, strong secrets, PostgreSQL backups and restore drill; enable HTTPS. Do not use real user's project PDF or photo library as listings.
- Validate registration, login/logout, suspension, profile contact permission, real image upload, search and offer states on two actual devices. Check responsive UI at mobile and desktop viewport.
- Run concurrency (simultaneous acceptance) and failure/rollback tests; verify both confirmation paths, cancellation/disputes, abuse reports and duplicate review prevention. Include malformed inputs and unauthenticated/unauthorized access.
- Document safe meetup guidance; no payments. Require photo ownership and accurate condition; restrict weapons, regulated drugs, stolen, counterfeit or illegal goods, dangerous or explicit items. Have human review available.
- Put limits on login attempts, registration abuse, upload frequency, API and messaging requests at the hosting reverse proxy; enforce request limits and storage budgets. Check accessibility, privacy and security with independent review.
- Set retention policy for account data, listings, photos, messages, offers and reports; define a safe account deletion process and support route. Obtain local legal review. Add email verification and password recovery before a broad launch. Admins need durable audit logs and a documented dispute workflow.

## Owner decisions and credentials still needed
- Domain/hosting provider, deployment region, DB credentials and admin email/password (use secret manager; never share in chat).
- Legal entity/operator, privacy/support contact, prohibited-product policy and staffing/moderation plan.
- Whether email verification/recovery, email/push messages, or identity checks are required for a pilot; choose provider before integrating. No paid API needed for current in-app flows.
- Pilot feedback and performance baselines. AI matching, payment, delivery and multi-party offers are proposal future work.

## Success metrics
Record active listings, accepted offers / offers created, completed exchanges, median time to first offer, returning traders, cancellation and report rates. Start with small invited groups and keep reporting aggregated. Do not collect unnecessary personal information.

## Security and operations
Use trusted TLS and DB network, no public H2 console or DB port, production Java/Vaadin versions, monitor application logs without logging sensitive data, patch dependencies, audit moderation, repeat backup restore tests, and test at expected peak load.
