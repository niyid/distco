# Distco — Power Distribution Company field platform

One **Android app** (agents + supervisors/admins) and a **JSON-only API**. There is no web interface any more.
The app talks to whatever server address you enter in its Settings screen.

```
android/          Android Studio project (Kotlin + Jetpack Compose, minSdk 24)
distco-api/       NEW JSON API (plain Jakarta servlets, WAR) — replaces the three old web WARs
distco-common/    your model classes   (renamed from ibedc-common; code unchanged apart from the rename)
distco-domain/    your service layer   (renamed from ibedc-domain; code unchanged apart from the rename)
testing/          build-and-test harness (see "Testing")
pom.xml           parent/aggregator (merge in your old parent's dependencyManagement — see below)
RENAME.md         exactly what was renamed, what was deliberately NOT, and what you must restore
```

## Configurable backend URL
Settings screen (first launch, and "Server" / "Change server" later): enter `https://host/distcow` (no `/api/v1`),
**Test connection**, **Save**. Stored on the device; changing it signs you out. Nothing is compiled in.

## Features
| Role | Screens |
|---|---|
| Field agent | Street mapper (GPS path, poles, transformers, 6 photos), address survey, polygon survey (outline preview), customer survey, register pole/transformer, training test |
| Admin / supervisor / trainer | Dashboard (status + performance charts), schedules (list, start, verify/reject, verify all, photo viewer), new schedule, create training test, import agents/streets |
| Everyone | Login, server settings, network check (HTTP round trip to the server; replaces the old latency app, no SMS) |

Roles are the ones the old apps used: `ROLE_ADMIN`/`ROLE_SUPERVISOR`/`ROLE_TRAINER` = admin side, `ROLE_AGENT` = field side.

## API (`<server>/api/v1`, bearer token)
`GET /ping` · `POST /auth/login|logout`, `GET /auth/me` ·
agent: `GET /agent/summary`, `GET /agent/next?type=`, `POST /agent/items/{id}/skip|invalid`,
`POST /agent/address|polygon|customer|street/{itemId}` (multipart), `GET /agent/street/schedule`,
`POST /agent/poles|transformers`, `GET /agent/streets/nearby`, `GET /agent/lookup/persons`,
`GET /agent/cbt/current`, `POST /agent/cbt/{testId}/answer` ·
admin (`/admin/**`): districts, communities, agents, schedules (+preview, start, items, verify-all), item verify/reject,
photos, charts, import, cbts.
Changes vs. the old web behaviour: no server-side session (the app passes item ids); user id comes from the token
(the old street mapper sent a hard-coded `uid=1`); correct CBT answers are never sent to the device; person search
returns valid JSON (the old autocomplete string broke on names containing quotes).

## Build and deploy
* **Android**: open `android/` in Android Studio (JDK 17) → Sync → Run. Wrapper files are not included; Studio creates them.
* **Backend**: `mvn package` from the repo root (after merging your old parent pom, see below) → deploy `distco-api/target/distcow.war`
  to Tomcat 10.1+ or 11 (Jakarta EE 10/11, Servlet 6.x). Context path = WAR name → app URL `https://host/distcow`.
  `distco-api` does not import Spring: it finds `AgentService` in the same Spring context the old WARs used
  (`parentContextKey` = `distco.domain.context`, see `web.xml`).
* Parent pom: the original `com.ibedc:ibedc-app` parent was not in the upload. `pom.xml` here only lists the modules —
  copy your old parent's `dependencyManagement`/properties/plugins into it (rename its coordinates to `com.distco:distco-app`).

## Testing (what was actually run)
`testing/run-tests.sh` (needs JDK 17+, Tomcat 10.1 or 11 via `CATALINA_HOME`/`TC_CONF`, Jackson jars, python3 + `requests`) does:
1. compiles **your real** `distco-common` model and `AgentService` interface, then `distco-api` with `-Xlint:all` — third-party
   libraries that were not available (`techducat-*`, Hibernate/JPA annotations, JTS) are replaced by minimal stand-ins in `testing/stubs`;
2. deploys the API on **Tomcat 10.1.61 and Tomcat 11.0.18** (both pass 132/132) with a fake in-memory `AgentService` built from the real model classes;
3. runs **132 HTTP checks** (auth + role rules, every agent and admin endpoint, validation errors, enum/number parsing,
   photo and Excel uploads reaching the service byte-for-byte, 9 MB accepted / 11 MB rejected, 40 concurrent users, UTF-8, logout);
4. deploys a second context with the **production `web.xml` verbatim** (Spring entry points replaced by stand-ins) and runs 8 smoke checks,
   proving the descriptor loads, the OpenEntityManagerInView filter is mapped, and the reflective bean lookup finds `AgentService`.

Also done for the Android code: all 16 Kotlin files parsed with a real Kotlin grammar (0 syntax errors), XML resources validated, and a
static contract check — every field the customer form sends matches what the server reads (45/45), every dropdown option exists in your real enums.

### NOT verified — please read
* The Android app was **not compiled or run** (no Android SDK / Gradle repositories reachable here). A syntax parse is not a compile:
  expect a few type/import fixes on first build.
* `AgentServiceImpl` and everything under it (Hibernate queries, the database, the real `techducat-*` libraries, Spring wiring) was **never executed**.
  The API was tested against a fake service; real-data behaviour is untested.
* Tomcat versions tried: **10.1.61** and **11.0.18** (the Ubuntu-packaged build; Apache's hosts were blocked, so 11.0.29 itself was not tried).
  Tomcat 11 reports an oversize upload with a different exception than 10.1, which made an 11 MB photo return 500; `ApiServlet` now
  answers 413 with a JSON error on both.
* Not covered: TLS, load beyond 40 concurrent users, token expiry over HTTP (unit-tested separately), real GPS/camera behaviour.

Known limits: no offline queue (a failed save keeps the form so the agent can retry); street photos are fixed at six; pole/transformer
coordinates are not sent from the street mapper (the server accepts them as optional); tokens are in memory (single node, lost on restart);
`usesCleartextTraffic` is on so plain-http test servers work — turn it off for production.
