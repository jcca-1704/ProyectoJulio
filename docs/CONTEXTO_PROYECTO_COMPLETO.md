# Contexto Completo del Proyecto: CiudadActiva (Proyecto Integrador Android)

Este documento reúne el contexto técnico, arquitectónico y funcional completo de **CiudadActiva** para que los 3 integrantes del equipo (o cualquier asistente de IA futuro) entiendan al 100% cómo funciona el proyecto y cómo cubre los **115 puntos posibles** de la rúbrica (100 base + 15 extra).

---

## 1. Resumen Ejecutivo y Problema Real (15 pts)
- **Nombre de la app:** CiudadActiva (`com.example.proyectojulio`)
- **Problema real que resuelve:** Los ciudadanos suelen enfrentar procesos lentos o inexistentes para reportar incidencias urbanas y ambientales (baches, fugas de agua, fallas de alumbrado, basura acumulada, árboles caídos, semáforos dañados), sin seguimiento del estado ni soporte cuando pierden conexión a internet en la calle.
- **Solución:** Una aplicación móvil 100% **Kotlin + Jetpack Compose (Material 3)** con enfoque **Offline-First (Room)** conectada a una **API REST propia en la nube** documentada en **Swagger**, respaldada por **MongoDB NoSQL**, eventos asíncronos en **RabbitMQ**, consumo de **3 APIs de terceros** y **soporte multilenguaje (ES/EN/FR)**.

---

## 2. Mapa de Cumplimiento de la Rúbrica (115 / 115 pts)

| Criterio | Puntos | Estado | Implementación en el repositorio |
|---|---:|---|---|
| Arquitectura & Lenguaje (Kotlin + Compose + Screaming Architecture) | 15 | Listo | Paquetes por dominio (`incidents`, `weather`, `civicguides`, `analytics`, `settings`) con capas `entities`, `services`, `repositories`, `viewmodels`, `ui` |
| Resolución del Problema Real | 15 | Listo | Flujo completo de reporte, búsqueda, filtros, geocodificación, confirmaciones, estados y métricas |
| API Cloud & Swagger | 15 | Código listo / Falta deploy | `backend/src/app.js` + OpenAPI 3.0 en `backend/src/docs/swagger.js` (`/api-docs`) |
| Base de Datos Cloud | 10 | Código listo / Falta URI Atlas | Mongoose conectado por `MONGODB_URI` (`backend/src/config/database.js`) |
| Servicios 3rd Party | 15 | Listo | **YouTube oEmbed (Google)**, **Open-Meteo**, **OSM Nominatim** + **Google Maps** |
| Git & Colaboración (3 integrantes, ramas, PRs) | 15 | Pendiente manual | `.github/PULL_REQUEST_TEMPLATE.md` listo; faltan commits y PRs de los 3 integrantes |
| Exposición & Diapositivas (5 min) | 5 | Pendiente manual | Guion en `docs/GUION_EXPOSICION_Y_DEMO.md` y guía en `docs/GUIA_PASO_A_PASO_PENDIENTES.md` |
| Demo en Vivo (15 min) | 5 | Pendiente manual | App compilada y probada; ensayar flujo completo contra API Cloud |
| Código de Vestimenta (ropa formal) | 5 | Pendiente manual | Los 3 integrantes con vestimenta formal el día de la evaluación |
| **EXTRA:** Base de Datos NoSQL | +3 | Código listo / Falta URI Atlas | MongoDB Atlas (colecciones `incidents` y `queueevents`) |
| **EXTRA:** Colas de Mensajes | +3 | Código listo / Falta URL AMQP | RabbitMQ (`amqplib`) productor + consumidor en `backend/src/queue/messageBroker.js` |
| **EXTRA:** Vibecoding (IA) | +3 | Listo | Documentación completa en `docs/VIBECODING_IA.md` |
| **EXTRA:** Room (Persistencia Offline) | +3 | Listo | `CiudadActivaDatabase` (`incidents` + `weather_cache`) con bandera `pendingSync` |
| **EXTRA:** CI/CD & Traducciones | +3 | Listo | `.github/workflows/ci.yml` + `values/`, `values-es/`, `values-fr/` + selector en vivo |

---

## 3. Arquitectura de la App Android (Screaming Architecture)

El paquete base es `app/src/main/java/com/example/proyectojulio/`.

### 3.1 Núcleo Compartido (`core/`)
- `CiudadActivaApp.kt`: Inicializa `AppContainer` (inyección manual de dependencias para Room, Retrofit y Repositorios).
- `MainActivity.kt`: Extiende `AppCompatActivity` (necesario para cambio de idioma en vivo con `AppCompatDelegate.setApplicationLocales`), habilita edge-to-edge y aloja el `NavHost` con `NavigationBar` de 4 pestañas (`reports`, `guides`, `analytics`, `settings`) más rutas `create` y `detail/{incidentId}`.
- `core/database/CiudadActivaDatabase.kt`: Base de datos **Room** (`ciudad_activa_room.db`) con dos tablas:
  - `incidents` (`IncidentLocalEntity`): reportes cacheados + bandera `pendingSync` para reportes creados sin red.
  - `weather_cache` (`WeatherCacheEntity`): última consulta climática de Open-Meteo.
- `core/network/NetworkModule.kt`: Construye OkHttp + 4 instancias Retrofit:
  1. API Cloud propia (`BuildConfig.API_BASE_URL` por defecto `http://10.0.2.2:3000/`, sobrescribible en tiempo real desde *Ajustes* vía `SharedPreferences`).
  2. `https://api.open-meteo.com/` (Open-Meteo).
  3. `https://nominatim.openstreetmap.org/` (OSM Nominatim).
  4. `https://www.youtube.com/` (YouTube oEmbed de Google).
- `core/theme/`: Paleta cívica Material 3 (`Color.kt`, `Theme.kt`, `Type.kt`) con modo claro y oscuro.

### 3.2 Dominios Funcionales (Features)
1. **`incidents/` (Gestión de Reportes Ciudadanos)**
   - `entities/`: `Incident.kt` (`IncidentCategory`, `IncidentStatus`, `IncidentSeverity`), `IncidentDto.kt`, `IncidentLocalEntity.kt`, `QueueEvent.kt`.
   - `services/`: `IncidentApiService.kt` (Retrofit), `IncidentDao.kt` (Room).
   - `repositories/`: `IncidentRepository.kt`, `OfflineFirstIncidentRepository.kt`.
     - **Cómo funciona el modo Offline-First:** La UI observa únicamente `incidentDao.observeAll()` (`Flow`). Al crear un reporte sin conexión, se guarda en Room con `pendingSync = true`. Al llamar `syncWithCloud()`, primero sube todos los `pendingSync = true` a `POST /api/incidents`, los reemplaza por la versión del servidor y descarga la lista fresca de MongoDB. Si nunca ha tenido red y Room está vacío, carga 3 reportes semilla para que la app siempre sea usable.
   - `viewmodels/`: `IncidentsViewModel.kt` (UDF con `StateFlow`, búsqueda, filtros por estado/categoría, geocodificación inversa, CRUD).
   - `ui/`: `IncidentsScreen.kt`, `CreateIncidentScreen.kt`, `IncidentDetailScreen.kt`, `IncidentComponents.kt`.

2. **`weather/` (Clima y Geocodificación — APIs 3rd Party #1 y #2)**
   - `entities/`: `WeatherCondition.kt` (incluye `WeatherCacheEntity`, `OpenMeteoResponseDto`, `NominatimReverseDto`).
   - `services/`: `WeatherThirdPartyServices.kt` (`OpenMeteoService`, `NominatimGeocodingService`), `WeatherDao.kt`.
   - `repositories/`: `WeatherAndLocationRepository.kt`.
   - `ui/`: `WeatherAlertBanner.kt` (muestra temperatura, viento, humedad y badge *En vivo* vs *Caché Room*).

3. **`civicguides/` (Guías Cívicas en Video — API 3rd Party #3: YouTube / Google)**
   - `entities/`: `CivicVideoGuide.kt` (`YouTubeOEmbedDto`).
   - `services/`: `YouTubeOEmbedService.kt` (`GET https://www.youtube.com/oembed?url=...&format=json`).
   - `repositories/`: `CivicGuidesRepository.kt` (enriquece videos cívicos con título oficial, autor y miniatura HD cargada con Coil).
   - `viewmodels/`: `CivicGuidesViewModel.kt`.
   - `ui/`: `CivicGuidesScreen.kt` (abre los videos en YouTube).

4. **`analytics/` (Panel de Métricas y Stream de RabbitMQ)**
   - `entities/`: `CityAnalytics.kt`.
   - `viewmodels/`: `AnalyticsViewModel.kt` (calcula métricas en tiempo real desde Room y consulta `GET /api/queue/events` para mostrar los eventos procesados por el consumidor de RabbitMQ).
   - `ui/`: `AnalyticsScreen.kt`.

5. **`settings/` (Multilenguaje, URL Cloud y Swagger)**
   - `viewmodels/`: `SettingsViewModel.kt` (cambia idioma en vivo ES/EN/FR/Sistema, actualiza URL base, consulta `/health`, ejecuta sincronización manual de Room).
   - `ui/`: `SettingsScreen.kt` (botón para abrir Swagger `/api-docs` en navegador).

### 3.3 Multilenguaje (i18n) y Dependencias Clave
- Recursos traducidos: `app/src/main/res/values/strings.xml` (EN), `values-es/strings.xml` (ES), `values-fr/strings.xml` (FR) + `res/xml/locales_config.xml`.
- `app/build.gradle.kts`: `compileSdk = 37`, `minSdk = 26`, AGP `9.5.3`, Kotlin `2.2.10`, KSP `2.3.15`, Room `2.8.4`, Retrofit `2.11.0`, Coil `2.7.0`, Navigation Compose `2.9.6`, AppCompat `1.7.1`.
- Pruebas unitarias: `app/src/test/java/com/example/proyectojulio/IncidentsDomainTest.kt`.

---

## 4. Arquitectura del Backend Cloud (`backend/`)

Stack: **Node.js (ESM) + Express + Mongoose (MongoDB NoSQL) + amqplib (RabbitMQ) + swagger-ui-express (OpenAPI 3.0)**.

### Archivos clave
- `backend/src/server.js`: Arranca conexión a MongoDB (`MONGODB_URI`), RabbitMQ (`RABBITMQ_URL`) y servidor Express (`PORT`).
- `backend/src/app.js`: Define todos los endpoints REST y sirve Swagger en `/api-docs` y `/api-docs.json`.
- `backend/src/docs/swagger.js`: Especificación completa OpenAPI 3.0.3 con esquemas, parámetros y respuestas.
- `backend/src/models/IncidentModel.js`: Esquemas Mongoose `Incident` y `QueueEvent`.
- `backend/src/config/database.js`: Clase `IncidentStore` (usa MongoDB NoSQL cuando `MONGODB_URI` está configurada; usa memoria temporal solo como respaldo para tests sin red).
- `backend/src/queue/messageBroker.js`: Clase `IncidentMessageBroker` que declara el exchange durable `ciudadactiva.events` (`topic`) y la cola `ciudadactiva.incident.notifications`, publica eventos `incident.#` y ejecuta un consumidor que los persiste en MongoDB (`QueueEventModel`).
- `backend/tests/api.test.js`: Pruebas automatizadas con `node --test` que validan `/health`, `/api-docs.json`, CRUD completo y registro de eventos de cola.
- `backend/Dockerfile`, `backend/docker-compose.yml`, `backend/render.yaml`, `backend/.env.example`.

### Endpoints REST Documentados en Swagger
| Método | Ruta | Descripción | Evento RabbitMQ emitido |
|---|---|---|---|
| `GET` | `/health` | Estado de servicio, BD (`mongodb-nosql`) y broker (`rabbitmq`) | — |
| `GET` | `/api-docs` | Interfaz interactiva **Swagger UI** | — |
| `GET` | `/api-docs.json` | Especificación JSON OpenAPI 3.0 | — |
| `GET` | `/api/incidents` | Lista incidencias (`?category=...&status=...`) | — |
| `GET` | `/api/incidents/:id` | Obtiene una incidencia por ID | — |
| `POST` | `/api/incidents` | Crea una nueva incidencia | `incident.created` |
| `PATCH` | `/api/incidents/:id/status` | Cambia estado (`REPORTED`/`IN_PROGRESS`/`RESOLVED`) | `incident.status_updated` |
| `POST` | `/api/incidents/:id/upvote` | Incrementa confirmaciones ciudadanas | `incident.upvoted` |
| `DELETE` | `/api/incidents/:id` | Elimina una incidencia | `incident.deleted` |
| `GET` | `/api/analytics/summary` | Resumen estadístico por estado y categoría | — |
| `GET` | `/api/queue/events` | Últimos eventos consumidos desde RabbitMQ | — |

---

## 5. CI/CD en GitHub Actions
El archivo `.github/workflows/ci.yml` ejecuta automáticamente en cada `push` y `pull_request` hacia `main` o `develop`:
1. **`android-ci`:** JDK 21 -> `./gradlew testDebugUnitTest` -> `./gradlew lintDebug` -> `./gradlew assembleDebug` -> sube el APK debug como artefacto descargable.
2. **`backend-ci`:** Node.js 22 -> `npm install` -> `npm test` dentro de `backend/`.
