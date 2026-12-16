import assert from "node:assert/strict";
import { after, before, describe, it } from "node:test";
import { createApp } from "../src/app.js";
import { IncidentStore } from "../src/config/database.js";
import { IncidentMessageBroker } from "../src/queue/messageBroker.js";

describe("CiudadActiva Cloud REST API", () => {
  let server;
  let baseUrl;
  let broker;

  before(async () => {
    const store = new IncidentStore();
    await store.connect(null);
    broker = new IncidentMessageBroker(store);
    await broker.connect(null);

    const app = createApp({ store, broker, publicBaseUrl: "http://localhost" });
    await new Promise((resolve) => {
      server = app.listen(0, () => {
        const { port } = server.address();
        baseUrl = `http://127.0.0.1:${port}`;
        resolve();
      });
    });
  });

  after(async () => {
    await broker.close();
    await new Promise((resolve) => server.close(resolve));
  });

  it("exposes health and OpenAPI Swagger specification", async () => {
    const healthRes = await fetch(`${baseUrl}/health`);
    assert.equal(healthRes.status, 200);
    const health = await healthRes.json();
    assert.equal(health.status, "ok");

    const swaggerRes = await fetch(`${baseUrl}/api-docs.json`);
    assert.equal(swaggerRes.status, 200);
    const spec = await swaggerRes.json();
    assert.equal(spec.openapi, "3.0.3");
    assert.ok(spec.paths["/api/incidents"]);
  });

  it("supports full CRUD lifecycle and records queue events", async () => {
    const createRes = await fetch(`${baseUrl}/api/incidents`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        title: "Semáforo intermitente",
        description: "Falla en luz roja en avenida principal",
        category: "TRAFFIC_SIGNAL",
        severity: "HIGH",
        address: "Av. Vallarta 500",
        latitude: 20.674,
        longitude: -103.368,
        reporterName: "Prueba CI"
      })
    });
    assert.equal(createRes.status, 201);
    const created = await createRes.json();
    assert.equal(created.status, "REPORTED");
    assert.equal(created.category, "TRAFFIC_SIGNAL");

    const statusRes = await fetch(`${baseUrl}/api/incidents/${created.id}/status`, {
      method: "PATCH",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ status: "RESOLVED" })
    });
    assert.equal(statusRes.status, 200);
    const updated = await statusRes.json();
    assert.equal(updated.status, "RESOLVED");

    const upvoteRes = await fetch(`${baseUrl}/api/incidents/${created.id}/upvote`, {
      method: "POST"
    });
    assert.equal(upvoteRes.status, 200);
    const upvoted = await upvoteRes.json();
    assert.equal(upvoted.upvotes, 2);

    const eventsRes = await fetch(`${baseUrl}/api/queue/events`);
    assert.equal(eventsRes.status, 200);
    const events = await eventsRes.json();
    assert.ok(events.length >= 3);
    assert.ok(events.some((e) => e.eventType === "incident.created"));

    const delRes = await fetch(`${baseUrl}/api/incidents/${created.id}`, {
      method: "DELETE"
    });
    assert.equal(delRes.status, 204);
  });
});
