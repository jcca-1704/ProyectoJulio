import { EventEmitter } from "node:events";
import amqplib from "amqplib";

const EXCHANGE_NAME = "ciudadactiva.events";
const QUEUE_NAME = "ciudadactiva.incident.notifications";

/**
 * Integración real de Colas de Mensajes con RabbitMQ (amqplib).
 * - Publica eventos de dominio (incident.created, incident.status_updated, incident.upvoted, incident.deleted)
 * - Un consumidor procesa los mensajes de la cola y guarda la auditoría en MongoDB.
 * - Incluye fallback local EventEmitter cuando RABBITMQ_URL no está disponible en pruebas unitarias.
 */
export class IncidentMessageBroker {
  constructor(store) {
    this.store = store;
    this.connection = null;
    this.channel = null;
    this.brokerMode = "local-event-queue";
    this.localEmitter = new EventEmitter();
  }

  async connect(rabbitUrl) {
    this.localEmitter.on("event", async (evt) => {
      await this.store.recordQueueEvent({
        eventType: evt.eventType,
        incidentId: evt.incidentId,
        summary: evt.summary,
        broker: "local-event-queue"
      });
    });

    if (!rabbitUrl) {
      return this.brokerMode;
    }

    try {
      this.connection = await amqplib.connect(rabbitUrl, { timeout: 5000 });
      this.channel = await this.connection.createChannel();
      await this.channel.assertExchange(EXCHANGE_NAME, "topic", { durable: true });
      await this.channel.assertQueue(QUEUE_NAME, { durable: true });
      await this.channel.bindQueue(QUEUE_NAME, EXCHANGE_NAME, "incident.#");

      await this.channel.consume(QUEUE_NAME, async (msg) => {
        if (!msg) return;
        try {
          const payload = JSON.parse(msg.content.toString());
          await this.store.recordQueueEvent({
            eventType: payload.eventType,
            incidentId: payload.incidentId,
            summary: payload.summary,
            broker: "rabbitmq"
          });
          this.channel.ack(msg);
        } catch (err) {
          console.error("[RabbitMQ] Consumer error:", err.message);
          this.channel.nack(msg, false, false);
        }
      });

      this.brokerMode = "rabbitmq";
      console.log(`[RabbitMQ] Connected and consuming queue '${QUEUE_NAME}'`);
    } catch (err) {
      console.warn("[RabbitMQ] Unavailable, using local event queue fallback:", err.message);
      this.brokerMode = "local-event-queue";
    }
    return this.brokerMode;
  }

  async publish(eventType, incidentId, summary) {
    const payload = {
      eventType,
      incidentId,
      summary,
      timestamp: new Date().toISOString()
    };

    if (this.brokerMode === "rabbitmq" && this.channel) {
      this.channel.publish(
        EXCHANGE_NAME,
        eventType,
        Buffer.from(JSON.stringify(payload)),
        { persistent: true, contentType: "application/json" }
      );
      return;
    }

    this.localEmitter.emit("event", payload);
  }

  async close() {
    if (this.channel) await this.channel.close().catch(() => {});
    if (this.connection) await this.connection.close().catch(() => {});
  }
}
