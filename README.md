# short-url (odn.li)

A URL shortener built as a working implementation of the [Bitly system design example from hellointerview.com](https://www.hellointerview.com/learn/system-design/problem-breakdowns/bitly) — the whiteboard design taken all the way to running code, real infrastructure wiring, and the bugs that only show up when you actually build it. First in a series of small apps based on hellointerview system design breakdowns.

The production deployment lives at **odn.li** ("Odin" with the vowels dropped — a domain that demonstrates the product), with the API on **api.odn.li**.

## Architecture

The core idea from the hellointerview design: redirects vastly outnumber link creations, so the read path and write path are split into independently scalable services.

```mermaid
graph LR
    Browser -->|"odn.li"| frontdoor
    frontdoor -->|"page requests"| anubis[anubis bot check]
    anubis --> ux[user-experience<br/>static htmx page]
    frontdoor -->|"GET /{slug}"| gw[api-gateway]
    Browser -->|"api.odn.li"| gw
    gw -->|GET| rs[redirect-service :87]
    gw -->|POST| ms[manage-service :86]
    ms --> pg[(Postgres)]
    ms --> rd[(Redis)]
    rs --> pg
    rs --> rd
```

| Service | Role |
|---|---|
| `frontdoor` | Edge nginx. Routes page traffic through the bot check; rewrites naked-domain slugs (`odn.li/abc123`) to the API's `/redirects/{slug}` route so short links stay short. |
| `anubis` | Proof-of-work bot challenge in front of the page. |
| `user-experience` | The frontend: a single static HTML page (htmx, no build step) served by nginx. |
| `api-gateway` | nginx routing by HTTP method: `GET` → redirect-service, everything else → manage-service. Also answers CORS preflights. |
| `manage-service` | Spring Boot (Java 21). Owns writes: `POST /redirects` creates links with generated slugs or custom aliases. |
| `redirect-service` | Spring Boot (Java 17). Owns reads: `GET /redirects/{slug}` → `302` to the original URL, cache-first. |
| `postgres` | Single `redirects` table. |
| `redis` | The global slug counter and the redirect read-cache. |

### Design decisions worth reading about

- **Slug generation** is a Redis `INCR` counter passed through a multiplicative permutation before base62 encoding: `slug = base62((count mod 62^6) × A mod 62^6)` with `A` coprime to 62⁶. The permutation is a bijection, so uniqueness is guaranteed with no collision checking, while consecutive counters produce unrelated-looking 6-character slugs (`0d5VOC`, `0jDTIV`) instead of enumerable ones (`100001`, `100002`).
- **One contract, two services**: the `RedirectSchema` wire format is defined once in `openapi-contracts/` and pulled into both services' OpenAPI specs by relative `$ref`. Docker builds receive the folder as a named [additional build context](https://docs.docker.com/reference/compose-file/build/#additional_contexts), keeping each service's build context small. Controller interfaces and DTOs are generated at build time by `openapi-generator-maven-plugin`.
- **Redirects are `302`, not `301`** — browsers cache 301s aggressively, which would bypass the service (and any future analytics) on repeat visits.
- **The gateway routes by method**, not by path — the same `/redirects` prefix fans out to whichever service owns that verb.
- **The frontend derives everything from its own hostname** (`localhost` → `localhost:3006`, anything else → `https://api.{hostname}`), so the identical static page works locally and in production with zero configuration.

## Running locally

Prerequisites: Docker with Compose.

```sh
cp .env.example .env    # adjust if you like; defaults work
docker compose up --build
```

Then:

- **Frontend**: http://localhost:3005 (you'll pass a brief bot-check first)
- **API**: http://localhost:3006

## API

Create a short link:

```sh
curl -X POST http://localhost:3006/redirects \
  -H "Content-Type: application/json" \
  -d '{"original-url": "https://example.com/a/very/long/path"}'
```

```json
{"original-url":"https://example.com/a/very/long/path","id":1,"redirect-slug":"0d5VOC", ...}
```

Follow it (`-i` to see the redirect):

```sh
curl -i http://localhost:3005/0d5VOC
# HTTP/1.1 302  Location: https://example.com/a/very/long/path
```

Optional fields on create:

- `"redirect-slug"` + `"custom-alias": true` — claim your own alias (1–6 characters, `A-Za-z0-9_-`; `400` if taken or invalid)
- `"expiration"` — ISO date-time; must be in the future (`400` otherwise). The Redis cache entry expires with it.

## Tests

Each service has a Mockito-based unit suite (slug permutation math, routing rules, validation, cache behavior). The Docker images build with `-DskipTests`, so run them directly with Maven (JDK 17+ for redirect-service, 21+ for manage-service):

```sh
cd manage-service && mvn test
cd redirect-service && mvn test
```

## Repository layout

```
├── api-gateway/        # method-routing nginx + CORS
├── frontdoor/          # edge nginx: bot-check routing + naked-domain slugs
├── user-experience/    # the htmx frontend (static, no build step)
├── manage-service/     # Spring Boot write path
├── redirect-service/   # Spring Boot read path
├── openapi-contracts/  # the shared schema both services generate from
├── sql/                # Postgres image + schema init
└── docker-compose.yaml
```
