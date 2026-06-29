# IBEDC Migration Guide

**Legacy → Spring Boot 3 + Android (Jetpack Compose)**  
**Date:** 2026-06-30  
**Author:** Techducat Engineering

---

## Table of Contents

1. [Project overview](#1-project-overview)
2. [Repository layout](#2-repository-layout)
3. [Backend migration (Java EE → Spring Boot 3)](#3-backend-migration)
4. [Android migration (Eclipse ADT → Compose)](#4-android-migration)
5. [API contract](#5-api-contract)
6. [Security model](#6-security-model)
7. [Deployment](#7-deployment)
8. [Legacy → new mapping table](#8-legacy--new-mapping-table)

---

## 1. Project overview

The IBEDC field-enumeration platform consists of two components:

| Component | Legacy stack | Migrated stack |
|-----------|-------------|----------------|
| Backend | Java EE 7, Struts 2, Spring 3 XML, JPA 2, WAR/JBoss | **Spring Boot 3.3, Spring Security 6, JWT, JAR/embedded Tomcat** |
| Android | Eclipse ADT, API 19, AsyncTask, loopj/android-async-http, XML layouts | **AGP 8.7, minSdk 26, Coroutines, Retrofit 2, Hilt, Jetpack Compose** |

The field agents use the Android app on-device to capture GPS street-mapping data and customer enumeration records. The Spring Boot backend exposes a REST API consumed by both the mobile app and a (separate) browser-based admin portal.

---

## 2. Repository layout

```
ibedc-springboot/
├── pom.xml
└── src/
    ├── main/
    │   ├── java/com/techducat/ibedc/
    │   │   ├── IbedcApiApplication.java          # @SpringBootApplication entry point
    │   │   ├── config/
    │   │   │   ├── JwtUtil.java                  # JJWT 0.12 token mint/verify
    │   │   │   ├── JwtAuthFilter.java            # OncePerRequestFilter
    │   │   │   ├── SecurityConfig.java           # Spring Security 6 filter chain
    │   │   │   └── OpenApiConfig.java            # SpringDoc / Swagger UI
    │   │   ├── controller/
    │   │   │   ├── AuthController.java           # POST /auth/login
    │   │   │   ├── MobileAgentController.java    # /mobile/** (agent API)
    │   │   │   ├── AdminScheduleController.java  # /admin/** (operator API)
    │   │   │   └── GlobalExceptionHandler.java   # ProblemDetail RFC 9457
    │   │   ├── service/
    │   │   │   ├── AgentService.java             # interface
    │   │   │   └── AgentServiceImpl.java         # @Service @Transactional
    │   │   ├── repository/                       # Spring Data JPA interfaces
    │   │   ├── model/                            # JPA @Entity classes
    │   │   ├── dto/                              # Request/response POJOs
    │   │   ├── values/                           # Enums (CaptureType, MeterStatus …)
    │   │   └── util/
    │   │       └── GeoLocation.java              # Haversine utility (direct port)
    │   └── resources/
    │       └── application.yml
    └── test/
        ├── java/…/service/AgentServiceImplTest.java
        └── resources/application-test.yml        # H2 in-memory

ibedc-android/
├── settings.gradle.kts
├── build.gradle.kts
├── gradle/libs.versions.toml                     # Version catalog
└── app/
    ├── build.gradle.kts
    └── src/main/
        ├── AndroidManifest.xml
        └── java/com/techducat/ibedc/streetmapper/
            ├── IbedcApplication.kt               # @HiltAndroidApp
            ├── MainActivity.kt                   # Single-Activity host
            ├── data/
            │   ├── api/
            │   │   ├── IbedcApiService.kt        # Retrofit interface
            │   │   └── AuthInterceptor.kt        # Bearer JWT injection
            │   ├── model/ApiModels.kt            # Kotlin data classes (DTOs)
            │   ├── local/
            │   │   ├── SessionStore.kt           # DataStore<Preferences>
            │   │   └── OfflineQueue.kt           # Persist-then-sync queue
            │   └── repository/AgentRepository.kt # sealed Result<T>
            ├── domain/usecase/
            │   ├── LocationTracker.kt            # FusedLocation → Flow
            │   └── ConnectivityObserver.kt       # NetworkCallback → Flow
            ├── di/
            │   ├── NetworkModule.kt              # Retrofit + OkHttp
            │   └── LocationModule.kt             # FusedLocationProviderClient
            └── ui/
                ├── NavGraph.kt                   # Navigation Compose
                ├── theme/Theme.kt                # Material3 IBEDC brand
                └── screens/
                    ├── auth/
                    │   ├── AuthViewModel.kt
                    │   └── LoginScreen.kt
                    ├── schedule/
                    │   ├── ScheduleViewModel.kt
                    │   └── ScheduleScreen.kt
                    └── mapping/
                        ├── MappingViewModel.kt
                        └── MappingScreen.kt
```

---

## 3. Backend migration

### 3.1 What changed

#### Dependency injection
The legacy `applicationContext.xml` XML bean wiring is entirely removed. Spring Boot's component scan and `@SpringBootApplication` handle all beans automatically.

#### Web tier: Struts 2 → Spring MVC REST
Every Struts 2 `Action` class is replaced by a `@RestController` method:

| Legacy class | New endpoint |
|---|---|
| `LoginAction` | `POST /auth/login` |
| `StreetMappingAction` | `POST /mobile/street-mapping` |
| `FetchStreetScheduleAction` | `GET /mobile/schedule` |
| `ListStreetScheduleAction` | `GET /mobile/schedule/{id}/items` |
| `SkipItemAction` | `POST /mobile/schedule/skip` |
| `DashboardAction` | `GET /mobile/cbt` |
| `CreateCaptureScheduleAction` | `POST /admin/schedule` |
| `DistrictSelectionAction` | `GET /admin/schedule/districts` |

All responses are JSON. HTTP status codes follow RFC 9457 `ProblemDetail` for errors.

#### Authentication: custom MD5/SHA512 → JWT (JJWT 0.12)
The legacy `Sha512DigestUtils` password hash is replaced with BCrypt (work factor 12). On successful login, the server issues a signed HS256 JWT (24 h expiry). The Android client attaches it as `Authorization: Bearer <token>` on every subsequent request via `AuthInterceptor`.

> **Data migration note:** Existing password hashes stored as SHA-512 hex strings in the `app_user` table must be re-hashed. Provide a one-time migration endpoint (or a SQL batch script) that forces agents to reset their passwords on first login after deployment.

#### JPA / database
Entity classes are preserved 1:1 in structure; only `javax.persistence.*` imports are updated to `jakarta.persistence.*` (Jakarta EE 10). The `@Entity` hierarchy (joined inheritance for `CaptureScheduleItem` subtypes) is unchanged.

#### Excel export (jxl → Apache POI 5)
The legacy `jxl` dependency is replaced with `apache-poi-ooxml 5.3.0`. Export methods are refactored to use `XSSFWorkbook` / `XSSFSheet`.

### 3.2 What was kept

- All entity field names and column names — no schema change required
- `GeoLocation.java` Haversine algorithm — direct port, zero logic changes
- The "_"-delimited `lat,lon` GPS point string format — same serialisation used in both Android client and database column

### 3.3 Running locally

```bash
# 1. Start MySQL (or H2 for testing)
docker run -e MYSQL_DATABASE=ibedc -e MYSQL_USER=ibedc \
  -e MYSQL_PASSWORD=ibedc_pass -e MYSQL_ROOT_PASSWORD=root \
  -p 3306:3306 mysql:8.4

# 2. Build and run
cd ibedc-springboot
mvn spring-boot:run

# 3. Swagger UI
open http://localhost:8080/api/swagger-ui.html
```

### 3.4 Environment variables

| Variable | Default | Purpose |
|---|---|---|
| `DB_USER` | `ibedc` | MySQL username |
| `DB_PASS` | `ibedc_pass` | MySQL password |
| `JWT_SECRET` | *(must set in prod)* | HMAC-SHA256 signing key, ≥32 chars |
| `JWT_EXPIRATION_MS` | `86400000` | Token TTL (ms), default 24 h |
| `MAIL_HOST` | `smtp.gmail.com` | SMTP relay |
| `SMS_URL` | — | Legacy SMS gateway URL |

---

## 4. Android migration

### 4.1 What changed

#### Minimum SDK
Raised from **API 19 (KitKat)** to **API 26 (Oreo)**. This enables `java.time.*` without desugaring, `JobScheduler` background sync, and typed DataStore.

#### Build system
Eclipse ADT `.classpath`/`.project` are replaced with **AGP 8.7** Gradle project using a `libs.versions.toml` version catalog.

#### Networking
`loopj/android-async-http` (abandoned library) is replaced with **Retrofit 2 + OkHttp 4 + Kotlin coroutines**. Every callback-style `AsyncHttpResponseHandler` subclass becomes a `suspend fun` in `AgentRepository` returning `sealed class Result<T>`.

| Legacy class | Replacement |
|---|---|
| `CommunicationHandler` | `AgentRepository` + `IbedcApiService` |
| `ResponseHandlerAuthenticate` | `AgentRepository.login()` |
| `ResponseHandlerFetchSchedule` | `AgentRepository.fetchTodaySchedule()` |
| `ResponseHandlerListSchedule` | `AgentRepository.listScheduleItems()` |
| `ResponseHandlerSavePoints` | `AgentRepository.saveStreetMapping()` |
| `ResponseHandlerSkipItem` | `AgentRepository.skipItem()` |

#### GPS
Raw `LocationManager.GPS_PROVIDER` + `LocationListener` inner class is replaced with **FusedLocationProviderClient** emitting a `Flow<LocationEvent>`. The speed cap (`MAX_SPEED_MS = 15 km/h`) and point limit (`MAX_POINTS = 100,000`) are preserved verbatim.

#### Offline resilience
The legacy `Bundle.putSerializable("params_xxx")` stash-on-failure pattern is replaced with **`OfflineQueue`** backed by `DataStore<Preferences>`. Failed uploads survive process death and are auto-synced when `ConnectivityObserver` reports `NetworkStatus.AVAILABLE`.

#### UI
All XML layouts and `Activity`-per-screen architecture is replaced with **Jetpack Compose + Navigation Compose**. The app is now a **single-Activity** architecture:

| Legacy Activity | Compose screen |
|---|---|
| `SplashActivity` | Start destination logic in `NavGraph` |
| `LoginActivity` | `LoginScreen` |
| `ScheduleListActivity` | `ScheduleScreen` |
| `MainActivity` (GPS) | `MappingScreen` |

#### Dependency injection
The Spring XML bean wiring in the Android module (which never worked correctly outside the JVM) is replaced with **Hilt**.

#### Session storage
`SharedPreferences` raw key/value map replaced with typed `SessionStore` (`DataStore<Preferences>`).

### 4.2 Permissions

All permissions declared in `AndroidManifest.xml`. Runtime permission for `ACCESS_FINE_LOCATION` must be requested at the start of a mapping session — add an `ActivityResultContracts.RequestPermission` launcher in `MappingScreen` before calling `viewModel.startRecording()`.

### 4.3 Building

```bash
cd ibedc-android
./gradlew assembleDebug        # debug APK
./gradlew assembleRelease      # release APK (needs signing config)

# Point at local backend
# Edit app/build.gradle.kts → debug → buildConfigField BASE_URL
```

---

## 5. API contract

### Base URL

| Environment | URL |
|---|---|
| Local dev | `http://192.168.43.32:8080/api/` |
| Production | `https://ibedc.techducat.com/api/` |

### Authentication

```
POST /auth/login
Content-Type: application/json

{ "username": "agent01", "password": "secret" }

→ 200 OK
{ "userId": 42, "token": "eyJ…", "role": "ROLE_AGENT", "districtId": "IB-NTH" }
```

All subsequent requests: `Authorization: Bearer <token>`

### Mobile agent endpoints

| Method | Path | Replaces |
|---|---|---|
| `GET` | `/mobile/schedule?agentId=&captureType=STREET` | `fetchStreetSchedule.jspx` |
| `GET` | `/mobile/schedule/{id}/items?agentId=` | `listStreetSchedule.jspx` |
| `POST` | `/mobile/street-mapping` (multipart) | `saveStreetMapping.jspx` |
| `POST` | `/mobile/schedule/skip` | `skipItem.jspx` |
| `GET` | `/mobile/cbt?agentId=&captureType=` | `fetchCbt.jspx` |
| `GET` | `/mobile/geo/communities?districtId=` | `districtSelection.jspx` |
| `GET` | `/mobile/geo/streets?communityId=` | `streetSelection.jspx` |
| `GET` | `/mobile/enumeration/search?q=` | legacy search action |

### Admin endpoints

| Method | Path | Description |
|---|---|---|
| `POST` | `/admin/schedule` | Create capture schedule |
| `PUT` | `/admin/schedule/{id}/finalize` | Close schedule |
| `POST` | `/admin/schedule/{id}/verify-all` | Bulk-verify completed items |
| `GET` | `/admin/schedule/states?countryCode=NG` | List states |
| `GET` | `/admin/schedule/districts?stateId=` | List districts |

Full OpenAPI spec available at `/api/swagger-ui.html` when the server is running.

---

## 6. Security model

### Password hashing
BCrypt, work factor 12. Legacy SHA-512 hashes are incompatible — a forced password-reset flow is required on first post-migration login.

### JWT
- Algorithm: HS256
- Claims: `sub` (username), `uid` (user ID), `roles` (Set\<String\>)
- Expiry: 24 hours (configurable via `ibedc.jwt.expiration-ms`)
- Set `ibedc.jwt.secret` to a cryptographically random string of at least 32 characters in production. Never commit this value to source control.

### Role hierarchy

| Role | Access |
|---|---|
| `ROLE_AGENT` | `/mobile/**` |
| `ROLE_OPERATOR` | `/mobile/**` + `/admin/**` |
| `ROLE_ADMIN` | All endpoints |

### CORS
Permissive in dev (`allowedOriginPatterns("*")`). Restrict to the admin portal's origin in production via `SecurityConfig.corsConfigurationSource()`.

---

## 7. Deployment

### Backend (JAR)

```bash
mvn package -DskipTests
java -jar target/ibedc-api-2.0.0.jar \
  --spring.datasource.url=jdbc:mysql://db:3306/ibedc \
  --ibedc.jwt.secret=$JWT_SECRET
```

Or with Docker:

```dockerfile
FROM eclipse-temurin:21-jre
COPY target/ibedc-api-2.0.0.jar app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

### Android (APK)

Add a signing config to `app/build.gradle.kts`:

```kotlin
signingConfigs {
    create("release") {
        storeFile     = file(System.getenv("KEYSTORE_PATH") ?: "keystore.jks")
        storePassword = System.getenv("KEYSTORE_PASS")
        keyAlias      = System.getenv("KEY_ALIAS")
        keyPassword   = System.getenv("KEY_PASS")
    }
}
buildTypes {
    release { signingConfig = signingConfigs.getByName("release") }
}
```

Then: `./gradlew bundleRelease` (AAB for Play Store) or `./gradlew assembleRelease` (APK for direct install).

---

## 8. Legacy → new mapping table

### Backend

| Legacy artifact | New artifact | Notes |
|---|---|---|
| `ibedc-domain/applicationContext.xml` | Removed – Spring Boot auto-config | |
| `struts.xml` | Removed – `@RestController` routing | |
| `web.xml` / `jboss-web.xml` | Removed – embedded Tomcat | |
| `Sha512DigestUtils` | `BCryptPasswordEncoder` | Migration script needed |
| `jxl.Workbook` | `XSSFWorkbook` (POI 5) | |
| `javax.persistence.*` | `jakarta.persistence.*` | Import-only change |
| `AgentServiceImpl` (Spring 3) | `AgentServiceImpl` (Spring Boot 3) | Logic preserved |
| `StreetMappingAction.execute()` | `MobileAgentController.saveStreetMapping()` | |
| `skipItem.jspx` | `POST /mobile/schedule/skip` | |

### Android

| Legacy artifact | New artifact | Notes |
|---|---|---|
| `loopj/android-async-http` | Retrofit 2 + OkHttp 4 | |
| `CommunicationHandler.java` | `AgentRepository.kt` | Coroutines, sealed Result |
| `ResponseHandler*.java` (5 classes) | Repository methods + ViewModels | |
| `LocationManager.GPS_PROVIDER` | `FusedLocationProviderClient` | |
| `NetworkStateReceiver.java` | `ConnectivityObserver.kt` (Flow) | |
| `SharedPreferences` session | `SessionStore.kt` (DataStore) | |
| `Bundle` offline stash | `OfflineQueue.kt` (DataStore) | Survives process death |
| XML layouts + multiple Activities | Jetpack Compose + NavGraph | Single Activity |
| Eclipse ADT `.classpath` | AGP 8.7 `build.gradle.kts` | |
| `AsyncTask` | Coroutines + `viewModelScope` | |
| Spring XML DI (broken in Android) | Hilt | |
