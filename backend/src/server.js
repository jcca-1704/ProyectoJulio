import "dotenv/config";
import { createApp } from "./app.js";
import { IncidentStore } from "./config/database.js";
import { IncidentMessageBroker } from "./queue/messageBroker.js";

const PORT = Number(process.env.PORT) || 3000;
const PUBLIC_BASE_URL = process.env.PUBLIC_BASE_URL || `http://localhost:${PORT}`;

const store = new IncidentStore();
const broker = new IncidentMessageBroker(store);

async function bootstrap() {
  const dbMode = await store.connect(process.env.MONGODB_URI);
  const brokerMode = await broker.connect(process.env.RABBITMQ_URL);

  const app = createApp({ store, broker, publicBaseUrl: PUBLIC_BASE_URL });
  app.listen(PORT, () => {
    console.log(`[CiudadActiva API] Running on port ${PORT}`);
    console.log(`[Swagger UI] ${PUBLIC_BASE_URL}/api-docs`);
    console.log(`[Database] ${dbMode} | [Broker] ${brokerMode}`);
  });
}

bootstrap().catch((err) => {
  console.error("[Fatal Startup Error]", err);
  process.exit(1);
});
