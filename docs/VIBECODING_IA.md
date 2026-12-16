# Metodología de Vibecoding (Uso Documentado de IA)

> **Criterio de Rúbrica:** Puntos Extra — *Vibecoding (IA): Uso documentado de IA con prompts avanzados (+3 pts).*

## 1. Enfoque Metodológico
En lugar de usar autocompletado aislado, el desarrollo de **CiudadActiva** siguió un flujo estructurado de **Ingeniería Asistida por IA (Spec-Driven Vibecoding)** en 5 fases:

1. **Análisis de Requisitos y Arquitectura (Context-First):** Se proporcionó la rúbrica completa al asistente de IA para diseñar una solución cohesiva (*CiudadActiva: Reporte Ciudadano Urbano y Ambiental*) alineada a **Screaming Architecture**.
2. **Diseño de Contratos (API-First):** Se definieron primero las entidades de dominio (`Incident`, `WeatherCondition`, `CivicVideoGuide`, `QueueEvent`), los contratos REST OpenAPI 3.0 (Swagger) y el esquema Room antes de escribir la UI.
3. **Generación Modular por Capas:** Se generaron módulos independientes por dominio (`incidents/`, `weather/`, `civicguides/`, `analytics/`, `settings/`), manteniendo estricta separación en `entities`, `services`, `repositories`, `viewmodels` y `ui`.
4. **Resiliencia Offline-First y Servicios 3rd Party:** Se instruyó explícitamente a la IA para implementar patrón Offline-First con Room (`pendingSync`) y consumo real de 3 APIs externas sin dependencias frágiles (YouTube oEmbed de Google, Open-Meteo y OpenStreetMap Nominatim).
5. **Verificación Automatizada (Human + CI in the Loop):** Cada generación fue validada mediante compilación Gradle (`assembleDebug`), pruebas unitarias Android (`testDebugUnitTest`), pruebas del backend (`node --test`) y flujo CI/CD en GitHub Actions.

---

## 2. Biblioteca de Prompts Avanzados Utilizados

### Prompt 1 — Diseño de Screaming Architecture en Kotlin + Compose
> *"Diseña la estructura de paquetes de una app Android 100% Kotlin con Jetpack Compose y Material 3 aplicando Screaming Architecture para reportes ciudadanos urbanos y ambientales. Cada dominio funcional (`incidents`, `weather`, `civicguides`, `analytics`, `settings`) debe separar estrictamente las capas `entities`, `services`, `repositories`, `viewmodels` (UDF con `StateFlow`) y `ui`."*

### Prompt 2 — Repositorio Offline-First con Room + Sincronización Cloud
> *"Implementa `OfflineFirstIncidentRepository` donde Room (`IncidentDao`) sea la única fuente de verdad observable (`Flow<List<Incident>>`). Si la API REST Cloud no responde al crear un reporte, guárdalo en Room con `pendingSync = true` y sube automáticamente los pendientes en la siguiente sincronización (`syncWithCloud()`)."*

### Prompt 3 — Integración de 3 APIs de Terceros (Google/YouTube + Clima + Geocodificación)
> *"Agrega servicios Retrofit independientes para: (1) YouTube oEmbed API oficial de Google para cargar metadatos y miniaturas HD de guías cívicas, (2) Open-Meteo API para clima en vivo cacheado en Room, y (3) OpenStreetMap Nominatim para geocodificación inversa de coordenadas a dirección postal."*

### Prompt 4 — Backend Cloud con Swagger, MongoDB NoSQL y RabbitMQ
> *"Crea un backend Node.js + Express con documentación OpenAPI 3.0 interactiva en `/api-docs` (Swagger UI), persistencia NoSQL en MongoDB Atlas mediante Mongoose y arquitectura orientada a eventos usando RabbitMQ (`amqplib`) con productor y consumidor que registre auditoría de eventos en `/api/queue/events`. Incluye `Dockerfile`, `docker-compose.yml`, `render.yaml` y pruebas automatizadas."*

### Prompt 5 — Multilenguaje (i18n) y CI/CD en GitHub Actions
> *"Configura soporte multilenguaje completo (Español, Inglés y Francés) con `locales_config.xml` y cambio de idioma en vivo mediante `AppCompatDelegate.setApplicationLocales`, además de un workflow en `.github/workflows/ci.yml` que ejecute build, lint y tests tanto de Android como del backend en cada Push y Pull Request."*

---

## 3. Evidencia de Validación Humana y Pruebas
- Revisión de compilación y resolución de conflictos de imports (`androidx.room.Query` vs `retrofit2.http.Query`).
- Validación de compatibilidad de `AppCompatActivity` con `Theme.AppCompat.DayNight.NoActionBar` para el selector de idioma en tiempo real.
- Ejecución de pruebas unitarias Android (`IncidentsDomainTest`) y pruebas end-to-end del API REST (`backend/tests/api.test.js`).
