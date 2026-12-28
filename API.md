# Hat-bodol HTTP interface

All paths are same-origin. Except the two public endpoints below, a valid authenticated session cookie is required. Use HTTPS in production. Do not disable CSRF: fetch /api/public/csrf for the per-session token and send its named header in every state-changing API request, and fetch a fresh token after sign-in. UI login uses the Spring Security form login. Never share or persist another user's session cookie. JSON requests use application/json except file uploads, which use multipart/form-data. Error responses from domain validation include {"message":"..."} and an appropriate HTTP status (400 validation, 403 authorization, 404 missing, 409 conflict). IDs are JSON integer values. For the current user obtain GET /api/profile.

| Verb | Path | Body or parameters |
|---|---|---|
| GET | /api/public/csrf | returns parameter/header/token |
| POST | /api/public/register | email, password, name, location |
| GET | /api/profile | Current profile |
| PUT | /api/profile | name, location, bio, contact, shareContact (boolean) |
| GET | /api/users/{id} | Contact only if active accepted exchange and consent |
| GET | /api/users/{id}/reviews | Published reviews |
| GET | /api/products | Optional query, category, condition, location |
| GET | /api/products/mine | Own listings |
| GET | /api/products/{id} | Listing |
| POST | /api/products | Multipart: title, category, description, condition, estimatedValue (optional decimal BDT), preference, image (JPEG/PNG max 5 MB) |
| PUT | /api/products/{id} | Same multipart fields; image optional |
| DELETE | /api/products/{id} | Own active listing only |
| GET | /api/products/{id}/photos | Authorized image URLs |
| POST | /api/products/{id}/photos | Multipart image; maximum 5 photos total |
| GET | /media/{id} | Protected primary image |
| GET | /media/gallery/{id} | Protected gallery image |
| GET | /media/revision/{revisionId}/{productId} | Immutable primary photo visible only to offer participants |
| GET | /api/offers | Participating offers and revision history |
| GET | /api/offers/{id} | Participating offer |
| POST | /api/offers | targetId, itemIds (array of IDs), message |
| POST | /api/offers/{id}/counter | expectedRevisionId (latest revision ID), offeredIds (actor-owned IDs), requestedIds (other party IDs), message |
| POST | /api/offers/{id}/decision | expectedRevisionId (latest revision ID), decision: ACCEPT, REJECT or CANCEL |
| GET | /api/exchanges | Own exchanges |
| GET | /api/exchanges/{id} | Participating exchange |
| POST | /api/exchanges/{id}/plan | expectedPlan (current plan, initially empty), plan (nonblank handover details) |
| POST | /api/exchanges/{id}/confirm | expectedPlan (current displayed plan); actor confirms completed handover |
| POST | /api/exchanges/{id}/cancel | No body; disputed if handover confirmation exists |
| POST | /api/exchanges/{id}/reviews | rating integer 1–5, feedback |
| GET | /api/exchanges/{id}/messages | Participating chat |
| POST | /api/exchanges/{id}/messages | text |
| GET | /api/notifications | Own notices |
| POST | /api/notifications/{id}/read | No body |
| POST | /api/reports | kind PRODUCT/LISTING, USER, EXCHANGE or REVIEW; targetId; reason |
| GET | /api/blocks | Own blocked user list |
| POST | /api/blocks/{id} | Block user |
| DELETE | /api/blocks/{id} | Unblock user |
| GET | /api/admin/reports | Admin only |
| GET | /api/admin/reports/{id} | Admin-only relevant report evidence, redacted contact |
| GET | /media/admin/{id} | Admin-only moderated listing primary image |
| POST | /api/admin/reports/{id} | action and note. RESOLVE/DISMISS, REMOVE_LISTING, SUSPEND_USER, HIDE_REVIEW, CANCEL_EXCHANGE, RESUME_EXCHANGE |
| GET | /api/admin/users | Admin only |
| POST | /api/admin/users/{id}/suspension | suspended (boolean) |
| DELETE | /api/admin/products/{id} | Remove unsafe listing |

Category values: Fashion & lifestyle, Electronics, Books & education, Home & living, Sports & hobbies, Other.
Condition values: NEW, LIKE_NEW, GOOD, FAIR, POOR.
An item can appear in competing pending offers but is exclusively reserved when an agreement is accepted; a competing offer becomes UNAVAILABLE. Product editing invalidates affected pending offers. Every revision keeps immutable product detail and primary photo snapshots; live status is included separately.
