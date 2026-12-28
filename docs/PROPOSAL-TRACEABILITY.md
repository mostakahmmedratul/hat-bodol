# Hat-bodol — scope and architecture

Source: Hat-bodol_Project_Proposal(1).pdf (22 December 2026), pp. 1–7.
The marketplace is for product exchange, not paid sales. An optional estimated value in BDT is informative; no forced equality, payment, checkout, or cash balance is enforced.

## Architecture

- **Java 21 / Vaadin Flow 25.4**: server-driven Java UI components rendered as responsive browser views; one deployment for Mac, PC, and mobile browser users.
- **Spring Boot / Spring Security / Spring JDBC**: shared domain service behind both the Java views and HTTP endpoints. Passwords are BCrypt hashes; browser sessions and CSRF guard state changes. Server-side eligibility and ownership checks are authoritative, not hidden buttons.
- **H2 file database** for local development; **PostgreSQL** intended for a hosted deployment. All users share the same database. JPEG/PNG input is validated and re-encoded before storage; do not trust the MIME type or original filename.
- **Immutable offer revision rows** record the participants, timestamp, note and offered/requested item details. Current listing data may change later; historical revision data are retained.
- A database serialization lock is used during competing reservation/offer decisions. Accept is atomic, validates active listing ownership, reserves all agreed items and prevents a second accepted offer on any of them.
- International and mobile access is by browser; no JavaFX client or desktop installation for each participant is necessary.

## Entity relationships

```mermaid
erDiagram
    ACCOUNTS ||--o{ PRODUCTS : owns
    ACCOUNTS ||--o{ OFFERS : participates
    PRODUCTS ||--o{ OFFERS : target
    OFFERS ||--o{ REVISIONS : has
    REVISIONS ||--|{ REVISION_ITEMS : records
    PRODUCTS ||--o{ REVISION_ITEMS : referenced_by
    OFFERS ||--o| EXCHANGES : creates
    REVISIONS ||--o{ EXCHANGES : agreed_terms
    EXCHANGES ||--o{ REVIEWS : permits
    EXCHANGES ||--o{ MESSAGES : contains
    ACCOUNTS ||--o{ NOTICES : receives
    ACCOUNTS ||--o{ BLOCKS : restricts
    ACCOUNTS ||--o{ REPORTS : files
```

## State rules (proposal sections 7–9)

1. A user creates an account and lists an item they own. Marketplace lists only active, visible listings.
2. A sends a nonempty bundle of their active listings for B's target item. Pending offers are negotiable; competing pending offers may coexist. The proposal's p. 6 risk mitigation describes reservation during accepted/pending handover. The accepted combination reserves all items atomically; pending competitors become unavailable. Nothing is exchanged yet.
3. At each turn, the receiving participant may accept, reject or counter; counter items and their sender are recorded as a new immutable revision. Either participant may cancel the pending offer. No automatic value equality.
4. Acceptance creates one exchange with both items/bundles reserved. Participants coordinate an agreed handover plan in the exchange.
5. One confirmation never completes an exchange. Both confirmations are required; only then are agreed listings marked exchanged. Cancellation before confirmation releases eligible items. Cancellation after a confirmation enters administration review to avoid silently re-listing something already handed over.
6. Each participant can rate the other only once, after completed exchange. Reviews can be reported and moderated. No public contact details by default; sharing is opt-in, limited to relevant counterparties during a handover.
7. Reports, blocks, listing removal, account suspension and dispute handling are available. Use public meeting locations, inspect the items, and never share sensitive credentials.

## Proposal-to-module mapping

| Proposal feature | Implementation / responsibility |
|---|---|
| Registration, login, profiles | Spring Security, accounts, Java login/register/profile views |
| Products and photos, condition/value/wants | Product management and Java listing views |
| Browse/search/filter | Active marketplace with category/condition/location and newest ordering |
| Offers, bundles, counters | Offers, revisions and revision items |
| Handover status, confirmations, cancellation | Exchange and transaction service |
| Reviews and reputation | Review service and profile reputation |
| Notifications and communication | In-app notices and exchange-specific messages |
| Trust, safety, reporting | Block, report, moderation and admin controls |
| Future AI, wishlist, managed delivery, payments | Deferred by proposal, not included in core exchange platform |

Public-launch requirements are separate from feature completeness: establish a real prohibited-items policy appropriate to the intended market, define moderation response and privacy/data-retention policies, configure infrastructure and backups, conduct load, security and usability assessments, and run the proposal's focused pilot.
