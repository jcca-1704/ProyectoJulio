# CiudadActiva — Proyecto Integrador Android

Plataforma móvil de **Reporte Ciudadano Urbano y Ambiental** desarrollada en **100% Kotlin + Jetpack Compose** con **Screaming Architecture**, persistencia local offline-first con **Room**, soporte **Multilenguaje (ES/EN/FR)**, integración de **3 APIs de terceros** y un **Backend Cloud REST** con **Swagger (OpenAPI 3.0)**, **MongoDB NoSQL**, **RabbitMQ** y **CI/CD en GitHub Actions**.

## Estructura de Screaming Architecture (`app/src/main/java/com/example/proyectojulio/`)
- `incidents/` — Reporte, búsqueda, filtros, detalle, confirmación y cambio de estado (`entities`, `services`, `repositories`, `viewmodels`, `ui`).
- `weather/` — Clima en vivo con **Open-Meteo API** (cacheado en Room) y geocodificación inversa con **OpenStreetMap Nominatim**.
- `civicguides/` — Guías educativas en video consumiendo **YouTube oEmbed API (Google)**.
- `analytics/` — Panel de métricas ciudadanas y stream en vivo de eventos procesados por **RabbitMQ**.
- `settings/` — Cambio de idioma en vivo (`es`, `en`, `fr`), configuración de URL Cloud, prueba de salud y acceso a Swagger.
- `core/` — Base de datos **Room** (`CiudadActivaDatabase`), clientes Retrofit/OkHttp (`NetworkModule`) y tema Material 3.

## Backend Cloud (`backend/`)
- Express REST API + **Swagger UI** en `/api-docs` y `/api-docs.json`
- **MongoDB Atlas (NoSQL)** vía Mongoose
- **RabbitMQ** (`amqplib`) productor y consumidor de eventos (`incident.created`, `incident.status_updated`, `incident.upvoted`, `incident.deleted`)
- Listo para despliegue en la nube (`render.yaml`, `Dockerfile`, `docker-compose.yml`)

## Cómo ejecutar localmente
### 1. Backend (opcional con Docker para MongoDB + RabbitMQ reales)
```bash
cd backend
docker compose up --build
```
O solo Node.js:
```bash
cd backend
npm install
npm start
```
Swagger disponible en `http://localhost:3000/api-docs`.

### 2. App Android
Abrir el proyecto en Android Studio y ejecutar en emulador (`http://10.0.2.2:3000/` ya configurado por defecto en `BuildConfig.API_BASE_URL`).

## Documentación adicional
- Checklist de pasos manuales pendientes: [`PENDIENTES.md`](PENDIENTES.md)
- Documentación de Vibecoding (IA): [`docs/VIBECODING_IA.md`](docs/VIBECODING_IA.md)
- Guion de exposición y demo: [`docs/GUION_EXPOSICION_Y_DEMO.md`](docs/GUION_EXPOSICION_Y_DEMO.md)
