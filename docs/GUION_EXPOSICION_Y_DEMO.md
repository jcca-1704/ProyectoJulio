# Guion de Exposición (5 min) y Demo en Vivo (15 min)

> Recuerden que **los 3 integrantes deben vestir ropa formal** (5 pts).

## Parte 1: Diapositivas (Máximo 5 minutos — ~1.5 min por integrante)
1. **Integrante 1 — Problema Real y Solución (1.5 min):**
   - Problema: Reportar baches, fugas de agua, luminarias apagadas y residuos suele ser lento, sin seguimiento y falla sin señal.
   - Solución: **CiudadActiva**, app móvil 100% Kotlin + Jetpack Compose con modo offline y backend en la nube.
2. **Integrante 2 — Arquitectura Android & 3rd Party APIs (1.5 min):**
   - Mostrar el diagrama de **Screaming Architecture** (`incidents`, `weather`, `civicguides`, `analytics`, `settings` -> `entities / services / repositories / viewmodels / ui`).
   - Explicar Room (offline-first), Traducciones (ES/EN/FR) y las 3 APIs externas (YouTube/Google, Open-Meteo, Nominatim + Google Maps).
3. **Integrante 3 — Cloud Backend, NoSQL, RabbitMQ, Git & CI/CD (2 min):**
   - API REST desplegada en la nube + Swagger (`/api-docs`).
   - MongoDB Atlas (NoSQL Cloud) + RabbitMQ (eventos en tiempo real).
   - Flujo de Git con 3 integrantes, ramas `feature/*`, Pull Requests, GitHub Actions y metodología Vibecoding IA.

---

## Parte 2: Demo en Vivo (Máximo 15 minutos)
1. **Explorar Feed y Clima 3rd-Party (2 min):**
   - Abrir la app en emulador o celular conectado a la URL Cloud en *Ajustes*.
   - Mostrar banner de clima en vivo (**Open-Meteo API**), buscador y filtros por estado y categoría.
2. **Crear Reporte + Geocodificación Nominatim + RabbitMQ (3 min):**
   - Tocar **Nuevo Reporte**, presionar **"Detectar dirección (Nominatim API)"** para convertir coordenadas en dirección real y publicar.
   - Ir a **Métricas** para mostrar el evento `incident.created` consumido por **RabbitMQ**.
3. **Detalle + Google Maps + Confirmar + Cambiar Estado (2 min):**
   - Abrir el reporte recién creado, tocar **Abrir en Google Maps**, confirmar (+1 upvote) y avanzar estado (`Reportado -> En Atención -> Resuelto`).
4. **Modo Offline con Room (2 min):**
   - Activar modo avión (o desconectar servidor), crear un reporte y mostrar el badge **Pendiente Sync** guardado en **Room**.
   - Reconectar y tocar **Sincronizar Caché Room** en *Ajustes* para subirlo automáticamente a MongoDB Atlas.
5. **YouTube 3rd-Party API & Multilenguaje en Vivo (2 min):**
   - Abrir pestaña **Guías** (metadatos y miniaturas desde **YouTube oEmbed API** de Google) y abrir un video.
   - Ir a **Ajustes** y cambiar el idioma en vivo de **Español -> English -> Français**.
6. **Swagger en la Nube + MongoDB Atlas + GitHub (4 min):**
   - Mostrar `/api-docs` en el navegador y ejecutar un `GET /api/incidents` en vivo con *Try it out*.
   - Mostrar los documentos guardados en **MongoDB Atlas**, el tablero de **CloudAMQP/RabbitMQ**, las **PRs de los 3 integrantes** y el check verde de **GitHub Actions**.
