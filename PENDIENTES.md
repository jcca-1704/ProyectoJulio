# Checklist de Pendientes Manuales (No Automatizables Localmente)

Todo el código Android, Backend REST, Swagger, MongoDB NoSQL, RabbitMQ, Room, Multilenguaje, GitHub Actions CI/CD y documentación ya fue implementado y verificado localmente.

Los siguientes puntos de la rúbrica dependen de **cuentas externas, trabajo colaborativo de los 3 integrantes o la exposición presencial**, por lo que quedan en **PENDIENTE** para que el equipo los complete:

---

## 1. Base de Datos Cloud NoSQL — MongoDB Atlas (10 pts + 3 pts extra)
- [ ] Crear cuenta gratuita en [MongoDB Atlas](https://www.mongodb.com/cloud/atlas) y desplegar un clúster **M0 Free**.
- [ ] Crear un usuario de base de datos y habilitar acceso de red (`0.0.0.0/0` en Network Access para pruebas escolares).
- [ ] Copiar el connection string (`MONGODB_URI`) en formato `mongodb+srv://<usuario>:<password>@cluster0...mongodb.net/ciudadactiva?retryWrites=true&w=majority`.

## 2. Cola de Mensajes en la Nube — CloudAMQP / RabbitMQ (+3 pts extra)
- [ ] Crear cuenta gratuita en [CloudAMQP](https://www.cloudamqp.com/) (plan *Little Lemur*, gratis).
- [ ] Copiar la URL AMQPS (`RABBITMQ_URL`) de la instancia creada.
- *(Opcional local)*: Si quieren probar MongoDB + RabbitMQ reales en su PC antes de subir a la nube, ejecutar dentro de `backend/`:
  ```bash
  docker compose up --build
  ```

## 3. Despliegue de la API REST + Swagger en la Nube (15 pts)
- [ ] Crear un Web Service gratuito en [Render.com](https://render.com/) (o Railway / Fly.io) conectado a su repositorio de GitHub usando el directorio raíz `backend` (ya incluye `backend/render.yaml` y `backend/Dockerfile`).
- [ ] Configurar las variables de entorno en el proveedor Cloud:
  - `MONGODB_URI` = URL de MongoDB Atlas
  - `RABBITMQ_URL` = URL de CloudAMQP
  - `PUBLIC_BASE_URL` = URL HTTPS asignada por Render (ej. `https://ciudadactiva-api.onrender.com`)
- [ ] Verificar en navegador que respondan:
  - `https://<tu-api>/health` -> debe mostrar `"database": "mongodb-nosql"` y `"broker": "rabbitmq"`.
  - `https://<tu-api>/api-docs` -> debe abrir la documentación completa de **Swagger UI**.
- [ ] Actualizar `API_BASE_URL` en `app/build.gradle.kts` (línea 23) con tu URL HTTPS de producción (o ingresarla en vivo desde la pantalla **Ajustes** de la app).

## 4. Control de Versiones (Git) y Trabajo Colaborativo de los 3 Integrantes (15 pts)
- [ ] Inicializar el repositorio en GitHub y proteger la rama `main` (sin pushes directos a `main`, requerir Pull Requests).
- [ ] Distribuir y subir commits reales desde las **3 cuentas de GitHub** usando *feature branches* y Pull Requests revisados:
  - **Integrante 1:** `feature/incidents-ui-architecture` (pantallas Compose de incidencias, detalle, creación, tema).
  - **Integrante 2:** `feature/backend-cloud-swagger-queue` (`backend/` con Express, Swagger, MongoDB y RabbitMQ).
  - **Integrante 3:** `feature/room-thirdparty-i18n-cicd` (Room offline, APIs 3rd-party YouTube/Open-Meteo/Nominatim, traducciones ES/EN/FR y `.github/workflows/ci.yml`).
- [ ] Verificar que la pestaña **Actions** en GitHub ejecute en verde los jobs `android-ci` y `backend-ci` al abrir cada Pull Request.

## 5. Presentación, Demo en Vivo y Código de Vestimenta (15 pts)
- [ ] **Diapositivas (5 pts):** Preparar presentación concisa para máximo **5 minutos** siguiendo el guion en `docs/GUION_EXPOSICION_Y_DEMO.md`.
- [ ] **Demo en Vivo (5 pts):** Ensayar el flujo completo en emulador o dispositivo físico (máximo **15 minutos**) verificando conectividad a la API Cloud.
- [ ] **Código de Vestimenta (5 pts):** Asistir los **3 integrantes vestidos con ropa formal** el día de la evaluación.
