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
* **Prepare the machine** (once): `tools/setup-environment.sh` reads your `application.properties` and checks JDK 17+, Maven, MySQL and
  Tomcat 10.1+; creates the MySQL database and application user named in the file (it never drops anything, never replaces a working
  login, and refuses to touch the database while a `database.*` value is still `CHANGE_ME`; other placeholders only warn); creates `application.dataDir` with `lucene/` and `export/`;
  and warns if the SMS gateway or LDAP is not reachable. Options: `--install-mysql`, `--install-tomcat` (newest Tomcat 11 into `~/tomcat11`, checksum verified, port 8081;
  needed if your only Tomcat is 9.x, which cannot run this API because it is Jakarta-based; Tomcat 9 can stay for javax apps such as Cyclos),
  `--datadir DIR`, `--techducat-util DIR`, `--build`, `--skip-db`, `--inspect` (after the first start: writes the generated user/role table definitions, without data, to `~/distco-schema.txt`).
  Tested against MySQL 8.0 including re-runs, a changed password, an existing database, and a password containing `' $ \ #`.
* **Backend** (JDK 17+, Maven 3.9+, internet access to Maven Central):
  1. `tools/prepare-techducat-common.sh /path/to/techducat-util` — migrates `javax.persistence` → `jakarta.persistence` in
     techducat-common (33 files) and installs `com.techducat:techducat-common:1.0-SNAPSHOT` into `~/.m2`.
  2. `tools/redeploy.sh` builds, redeploys to `~/tomcat11`, waits for `GET /distcow/api/v1/ping` and shows the first errors from the log
     (`--no-build` to redeploy the existing WAR). Or by hand: `mvn package` in this repo → `distco-api/target/distcow.war` → deploy to Tomcat 10.1+ or 11 (Jakarta EE 10/11, Servlet 6.x).
     Context path = WAR name → app URL `https://host/distcow`.
  `distco-api` does not import Spring: `web.xml` loads the domain context (`classpath:applicationContext.xml`, inside `distco-domain.jar`) as the
  root Spring context and the API looks `AgentService` up in it.
* **Stack** (same as your techducat-common pom): Spring 6.1, Spring Security 6.1, Hibernate 6.2 + Hibernate Spatial, Hibernate Search 6.2
  (Lucene), Jakarta Persistence 3.1, MySQL Connector/J 8. The original ibedc-app was an Eclipse workspace project with no Maven build
  (libraries came from a `GLASSFISH_APP_LIB` user library: Spring 3.0.3, Hibernate 4.1.2). The poms here are new.

### Changes made to the domain layer for that stack
* `AgentServiceImpl`: JAI (not available as a Maven artifact) replaced by `javax.imageio` in `resizeImageUsingEncoding` (tested: scale-down only,
  alpha→JPEG, corrupt data → `IOException`); `javax.persistence.Query` → `jakarta`; backport `Collections` → `java.util.Collections`.
* `GeoPolygon`: JTS `com.vividsolutions` → `org.locationtech.jts`; `@Type(type=…)` removed (Hibernate Spatial 6 maps JTS types automatically).
* `applicationContext.xml`: removed `OracleLobHandler` and `CommonsDbcpNativeJdbcExtractor` (removed from Spring 5; the database is MySQL);
  `PropertyPlaceholderConfigurer` → `PropertySourcesPlaceholderConfigurer`; the file-path `EntityScanner` (it pointed at
  `/home/odada/workspace/.../bin/` folders, which cannot work inside a WAR) → `packagesToScan`; Hibernate Search 4 keys → Search 6 keys;
  `javax.persistence.validation.*` → `jakarta.*`; unused c3p0 settings removed (a plain `DataSource` is supplied, so they never applied);
  the unused `oxm` namespace removed.
* `beanRefContext.xml` deleted: it only existed for the old parent-context lookup, and its `Log4jConfigurer` bean uses a class removed in Spring 5.
* `META-INF/persistence.xml` removed (an empty unit; nothing looks it up).
* `application.properties`: MySQL driver `com.mysql.cj.jdbc.Driver`; `&amp;` → `&` in the JDBC URL; dialect `org.hibernate.dialect.MySQLDialect`;
  `jakarta.validation.groups.Default`; `entityScanner.locationPatterns` removed.
  **If you keep your own local copy of this file (real credentials), apply these 6 changes there by hand.**
* Tests moved to `src/test`; `AgentServiceTest` needs a live database, so Surefire skips it.
* `distco-api/web.xml` now sets `contextConfigLocation=classpath:applicationContext.xml`, so the domain context is the root context. The first real
  deployments showed that Spring 6 ignores the old `parentContextKey` / `locatorFactorySelector` parameters (the web layer then had no
  `EntityManagerFactory`) and that a web context needs a config file. The test harness now checks both.
* `distco-common/pom.xml` no longer runs the Jakarta Transformer (it was not a declared dependency, so the build would have failed).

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
* `AgentServiceImpl` and everything under it (Hibernate queries, the database, Spring wiring) was **never executed**, and was **never compiled
  against the modern libraries**: Maven Central is blocked where this was prepared. What *was* done: it was compiled with `javac` against the
  real legacy jars from your `GLASSFISH_APP_LIB` (Spring 3.0.3 / Hibernate 4.1.2). The only errors in Distco's own code were the JAI imports (now
  removed); the other errors were in `techducat-common`, whose sources are already written for Spring Security 6 and Hibernate Search 6.
  Expect compile errors in `techducat-common` itself (Hibernate 5→6 API changes) and possibly a few in `AgentServiceImpl` on the first
  `mvn package`. The poms were checked by Maven's model validator offline: no structural errors (it could not download the Spring BOMs here).
* `techducat-common` is only half migrated in your repo (33 files `javax.persistence`, 5 `jakarta.persistence`); `tools/prepare-techducat-common.sh` does the
  mechanical part. Its `EntityScanner`/`techducat-spring-util` are no longer used by Distco.
* Connection pooling: the `dataSource` bean is Spring's `DriverManagerDataSource`, which opens a new connection per use. It was like that before;
  consider HikariCP for production.
* Logging: `commons-logging.properties` and `log4j.xml` target Log4j 1.x, which is not on the new classpath; techducat-common brings logback.
* Tomcat versions tried: **10.1.61** and **11.0.18** (the Ubuntu-packaged build; Apache's hosts were blocked, so 11.0.29 itself was not tried).
  Tomcat 11 reports an oversize upload with a different exception than 10.1, which made an 11 MB photo return 500; `ApiServlet` now
  answers 413 with a JSON error on both.
* Not covered: TLS, load beyond 40 concurrent users, token expiry over HTTP (unit-tested separately), real GPS/camera behaviour.

Known limits: no offline queue (a failed save keeps the form so the agent can retry); street photos are fixed at six; pole/transformer
coordinates are not sent from the street mapper (the server accepts them as optional); tokens are in memory (single node, lost on restart);
`usesCleartextTraffic` is on so plain-http test servers work — turn it off for production.
