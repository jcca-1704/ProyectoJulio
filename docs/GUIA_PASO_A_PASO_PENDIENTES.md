# Guía Paso a Paso para Completar los Pendientes de la Rúbrica

Sigue esta guía **en el orden exacto de las secciones (1 -> 2 -> 3 -> 4)** para desplegar la infraestructura en la nube, configurar Git con los 3 integrantes y preparar la exposición presencial sin errores.

---

## Paso 1: Credenciales Cloud NoSQL (MongoDB Atlas) y Cola de Mensajes (CloudAMQP / RabbitMQ)
> **Puntos que desbloquea:** Base de Datos Cloud (10 pts) + Extra NoSQL (+3 pts) + Extra Colas de Mensajes (+3 pts) = **16 puntos**.

### 1A. Crear Base de Datos NoSQL gratis en MongoDB Atlas
1. Entra a [https://www.mongodb.com/cloud/atlas](https://www.mongodb.com/cloud/atlas) y crea una cuenta gratuita (puedes iniciar sesión con Google).
2. Crea un nuevo proyecto llamado `CiudadActiva` y haz clic en **Create Deployment / Build a Database**.
3. Selecciona el plan **M0 (Free)**, elige cualquier región cercana (ej. `us-east-1` en AWS) y haz clic en **Create Deployment**.
4. En la ventana de seguridad (**Database User**):
   - Crea un usuario, por ejemplo `ciudadactiva_admin`, y una contraseña **sin símbolos especiales raros** (usa solo letras y números para evitar problemas de URL encoding, ej. `CiudadActiva2026`).
   - Haz clic en **Create Database User**.
5. En el menú izquierdo entra a **Network Access** -> **Add IP Address** -> selecciona **Allow Access from Anywhere (`0.0.0.0/0`)** -> **Confirm**.
   *(Esto es obligatorio para que Render/Railway pueda conectarse desde cualquier IP pública).*
6. Regresa a **Database** -> haz clic en **Connect** -> elige **Drivers (Node.js)** y copia la cadena de conexión.
7. Edita la cadena colocando tu contraseña y el nombre de base de datos `ciudadactiva` justo antes del `?`:
   ```text
   mongodb+srv://ciudadactiva_admin:CiudadActiva2026@cluster0.XXXXX.mongodb.net/ciudadactiva?retryWrites=true&w=majority
   ```
   Guarda ese valor: será tu variable **`MONGODB_URI`**.

---

### 1B. Crear Cola de Mensajes RabbitMQ gratis en CloudAMQP
1. Entra a [https://www.cloudamqp.com/](https://www.cloudamqp.com/) y regístrate gratis.
2. Haz clic en **+ Create New Instance**.
3. Configura:
   - **Name:** `ciudadactiva-queue`
   - **Plan:** **Little Lemur (Free)**
   - **Region:** la misma o más cercana a Render (ej. `US-East-1 (N. Virginia)`).
4. Haz clic en **Select Region** -> **Review** -> **Create instance**.
5. Abre la instancia creada y copia el campo **AMQP URL** (empieza con `amqps://...`).
   Guarda ese valor: será tu variable **`RABBITMQ_URL`**.
   - *Tip para la demo:* Desde CloudAMQP puedes hacer clic en el botón **RabbitMQ Manager** para enseñar en vivo la cola `ciudadactiva.incident.notifications` y las gráficas de mensajes recibidos.

---

## Paso 2: Git & Colaboración con los 3 Integrantes en GitHub (15 pts)
> **Importante:** Haz este paso **antes** de desplegar en Render para que Render se conecte directo a tu repositorio de GitHub y además se active GitHub Actions CI/CD (+3 pts).

### 2A. Crear el repositorio y proteger `main`
1. Uno de los integrantes crea un repositorio en GitHub llamado `CiudadActiva-Android` (**sin** inicializar README ni `.gitignore` para evitar conflictos).
2. En **Settings -> Collaborators**, agrega las cuentas de GitHub de los otros **2 integrantes** y pídeles que acepten la invitación.
3. En la PC donde está el proyecto, abre una terminal en `C:\Users\jared\AndroidStudioProjects\ProyectoJulio` y sube solo la base inicial mínima a `main`:
   ```powershell
   git init -b main
   git add .gitignore README.md settings.gradle.kts build.gradle.kts gradle.properties gradlew gradlew.bat gradle/
   git commit -m "chore: inicializa estructura base del proyecto Gradle"
   git remote add origin https://github.com/<TU_USUARIO>/CiudadActiva-Android.git
   git push -u origin main
   ```
4. **Activar protección de rama `main` (sin pushes directos):**
   - Ve en GitHub a **Settings -> Branches -> Add classic branch protection rule** (o **Rules -> Rulesets**).
   - En **Branch name pattern** escribe: `main`.
   - Marca:
     - **Require a pull request before merging** (Require approvals: `1`).
     - **Require status checks to pass before merging** (después del primer PR selecciona `android-ci` y `backend-ci`).
     - **Do not allow bypassing the above settings** (opcional pero excelente evidencia en la evaluación).
   - Haz clic en **Create / Save changes**.

### 2B. Dividir los commits reales en 3 Feature Branches (1 por integrante)
Para demostrar trabajo colaborativo real de los 3 integrantes con ramas y Pull Requests:

- **Integrante 1 — Arquitectura Android & Pantallas de Incidencias (`feature/incidents-ui`)**
  ```powershell
  git checkout -b feature/incidents-ui
  git add app/build.gradle.kts app/src/main/AndroidManifest.xml app/src/main/res/values/themes.xml app/src/main/java/com/example/proyectojulio/CiudadActivaApp.kt app/src/main/java/com/example/proyectojulio/MainActivity.kt app/src/main/java/com/example/proyectojulio/core/theme/ app/src/main/java/com/example/proyectojulio/incidents/
  git commit -m "feat(incidents): implementa Screaming Architecture y pantallas Compose de reportes"
  git push -u origin feature/incidents-ui
  ```
  -> Abrir **Pull Request** en GitHub hacia `main` -> Integrante 2 lo aprueba -> **Merge**.

- **Integrante 2 — Backend Cloud REST, Swagger, MongoDB NoSQL y RabbitMQ (`feature/backend-cloud-api`)**
  *(En su computadora hace `git clone`, entra a la carpeta, copia la carpeta `backend/` y sube su rama)*:
  ```powershell
  git checkout main
  git pull origin main
  git checkout -b feature/backend-cloud-api
  git add backend/
  git commit -m "feat(backend): agrega API REST Express, Swagger OpenAPI 3, MongoDB y RabbitMQ"
  git push -u origin feature/backend-cloud-api
  ```
  -> Abrir **Pull Request** hacia `main` -> Integrante 3 lo aprueba -> **Merge**.

- **Integrante 3 — Room Offline, APIs 3rd Party, Multilenguaje, CI/CD y Docs (`feature/room-thirdparty-i18n-cicd`)**
  *(En su computadora hace `git pull` y sube el resto de módulos)*:
  ```powershell
  git checkout main
  git pull origin main
  git checkout -b feature/room-thirdparty-i18n-cicd
  git add .github/ docs/ PENDIENTES.md app/src/main/java/com/example/proyectojulio/core/database/ app/src/main/java/com/example/proyectojulio/core/network/ app/src/main/java/com/example/proyectojulio/weather/ app/src/main/java/com/example/proyectojulio/civicguides/ app/src/main/java/com/example/proyectojulio/analytics/ app/src/main/java/com/example/proyectojulio/settings/ app/src/main/res/values/strings.xml app/src/main/res/values-es/ app/src/main/res/values-fr/ app/src/main/res/xml/locales_config.xml app/src/test/
  git commit -m "feat(core): agrega Room offline, APIs 3rd-party, i18n ES/EN/FR y GitHub Actions CI"
  git push -u origin feature/room-thirdparty-i18n-cicd
  ```
  -> Abrir **Pull Request** hacia `main` -> Integrante 1 lo aprueba -> **Merge**.

> **Tip extra para máxima calificación en Git:** Después del merge inicial, hagan al menos **2 o 3 PRs pequeños adicionales** (por ejemplo: Integrante 1 ajusta `API_BASE_URL` en `app/build.gradle.kts`, Integrante 2 ajusta un texto en `strings.xml`, Integrante 3 agrega mejoras al `README.md`) para mostrar commits continuos de los 3 integrantes.

---

## Paso 3: Despliegue Cloud de la API REST + Swagger (15 pts)

### Opción recomendada: Render.com (Gratis, 3 minutos)
1. Entra a [https://render.com/](https://render.com/) e inicia sesión con tu cuenta de **GitHub**.
2. Haz clic en **New +** -> **Web Service**.
3. Selecciona tu repositorio `CiudadActiva-Android`.
4. Configura exactamente estos campos:
   - **Name:** `ciudadactiva-cloud-api`
   - **Region:** `Virginia (US East)` (o la más cercana)
   - **Branch:** `main`
   - **Root Directory:** `backend`  *(¡MUY IMPORTANTE!)*
   - **Runtime:** `Node`
   - **Build Command:** `npm install`
   - **Start Command:** `npm start`
   - **Instance Type:** **Free**
5. Baja a la sección **Environment Variables** y agrega las 3 variables:
   - `MONGODB_URI` = *(tu cadena `mongodb+srv://...` del Paso 1A)*
   - `RABBITMQ_URL` = *(tu cadena `amqps://...` del Paso 1B)*
   - `PUBLIC_BASE_URL` = `https://ciudadactiva-cloud-api.onrender.com` *(ajusta si Render te da otro subdominio)*
6. Haz clic en **Deploy Web Service** y espera ~1-2 minutos a que diga **Live**.

### Verificar que todo quedó conectado en la nube
Abre estas 2 URLs en tu navegador (reemplazando con tu URL real de Render):
1. **`https://ciudadactiva-cloud-api.onrender.com/health`**
   Debe responder exactamente:
   ```json
   {
     "status": "ok",
     "database": "mongodb-nosql",
     "broker": "rabbitmq",
     "timestamp": "..."
   }
   ```
   *(Si dice `in-memory-fallback` o `local-event-queue`, revisa que `MONGODB_URI` / `RABBITMQ_URL` estén bien escritas y que `0.0.0.0/0` esté habilitado en MongoDB Atlas).*
2. **`https://ciudadactiva-cloud-api.onrender.com/api-docs`**
   Debe cargar **Swagger UI** completo. Prueba ejecutar `GET /api/incidents` con el botón **Try it out -> Execute** y confirma que devuelve `200 OK` con los reportes iniciales guardados en MongoDB Atlas.

### Conectar la App Android a tu API en la Nube
Tienes **dos formas** (haz la #1 para dejarla permanente en el código, y usa la #2 si necesitas cambiarla en vivo):
1. **Permanente (recomendado):** Abre `app/build.gradle.kts` (línea 23) y reemplaza `http://10.0.2.2:3000/` por tu URL de Render (con `/` al final):
   ```kotlin
   buildConfigField("String", "API_BASE_URL", "\"https://ciudadactiva-cloud-api.onrender.com/\"")
   ```
   Haz commit en una rama (`feature/prod-api-url`) y PR a `main`.
2. **En vivo desde la app:** Abre la pestaña **Ajustes** -> pega tu URL `https://ciudadactiva-cloud-api.onrender.com/` -> toca **Guardar y Probar Conexión** -> debe aparecer en verde: `Conectado • BD: mongodb-nosql • Broker: rabbitmq`.

> **Nota sobre el plan gratuito de Render:** Render suspende el servidor tras 15 minutos sin tráfico y tarda ~30 segundos en despertar en la primera petición. **5 minutos antes de pasar a exponer**, abre `/health` en tu navegador para dejar el servidor despierto y rápido.

---

## Paso 4: Preparar Exposición (5 min), Demo en Vivo (15 min) y Vestimenta Formal (15 pts)

### 4A. Diapositivas Concisas (Máximo 5 minutos — 5 a 6 slides máximo)
No saturen de texto. Usen diagramas, capturas y máximo 4 bullets por diapositiva:
- **Slide 1 (Portada — 20 seg):** Nombre del proyecto (**CiudadActiva**), logo/ícono, nombres de los 3 integrantes.
- **Slide 2 (Problema Real y Propuesta — 1 min — Integrante 1):** Problemática de reportes urbanos sin trazabilidad ni soporte sin señal + cómo CiudadActiva la resuelve.
- **Slide 3 (Arquitectura Android — 1.2 min — Integrante 2):** Captura del árbol de paquetes de **Screaming Architecture** (`incidents`, `weather`, `civicguides`, `analytics`, `settings` -> `entities/services/repositories/viewmodels/ui`), **Room Offline-First** y **Multilenguaje (ES/EN/FR)**.
- **Slide 4 (Backend Cloud, NoSQL, RabbitMQ y 3rd-Party APIs — 1.3 min — Integrante 3):** Diagrama de flujo:
  `App Android -> API Cloud (Render + Swagger) -> MongoDB Atlas (NoSQL) + RabbitMQ (CloudAMQP)` + APIs externas (`YouTube/Google`, `Open-Meteo`, `Nominatim`, `Google Maps`).
- **Slide 5 (Calidad: Git, CI/CD y Vibecoding IA — 1 min — Integrante 3):** Captura de los PRs de los 3 integrantes, checks verdes de GitHub Actions y resumen de `docs/VIBECODING_IA.md`.

### 4B. Checklist antes de iniciar la Demo en Vivo (Máximo 15 minutos)
- [ ] Despertar el backend en Render abriendo `https://<tu-api>/health` 5 minutos antes.
- [ ] Tener 4 pestañas listas en el navegador de la laptop:
  1. **Swagger UI** (`https://<tu-api>/api-docs`)
  2. **MongoDB Atlas -> Browse Collections** (para enseñar el documento recién creado desde el celular)
  3. **CloudAMQP -> RabbitMQ Manager** (para enseñar las colas y mensajes)
  4. **GitHub -> Pull Requests & Actions** (para comprobar colaboración de los 3 integrantes y CI/CD verde)
- [ ] Verificar en la pestaña **Ajustes** de la app que muestra `Conectado • BD: mongodb-nosql • Broker: rabbitmq`.
- [ ] Seguir el guion cronometrado de 15 minutos en `docs/GUION_EXPOSICION_Y_DEMO.md`.
- [ ] **Plan B por si falla el Wi-Fi del salón:** Tener datos móviles (hotspot) listos; además, gracias a **Room**, la app seguirá funcionando offline y podrán demostrar la sincronización diferida.

### 4C. Código de Vestimenta (5 pts)
- [ ] Confirmar un día antes que **los 3 integrantes** llevarán **ropa formal** (camisa/blusa formal, pantalón de vestir/falda formal, zapatos formales, blazer/saco recomendado). Si falta 1 integrante con ropa formal se pierden 2.5 puntos; si faltan 2 se pierden los 5 puntos completos.
