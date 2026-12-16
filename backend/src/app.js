import cors from "cors";
import express from "express";
import swaggerUi from "swagger-ui-express";
import { buildOpenApiSpec } from "./docs/swagger.js";
import { VALID_CATEGORIES, VALID_SEVERITIES, VALID_STATUSES } from "./models/IncidentModel.js";

export function createApp({ store, broker, publicBaseUrl }) {
  const app = express();
  app.use(cors());
  app.use(express.json());

  const openApiSpec = buildOpenApiSpec(publicBaseUrl);

  app.get("/", (_req, res) => {
    res.json({
      service: "CiudadActiva Cloud REST API",
      swaggerUi: "/api-docs",
      openApiJson: "/api-docs.json",
      health: "/health"
    });
  });

  app.get("/api-docs.json", (_req, res) => {
    res.json(openApiSpec);
  });

  app.use("/api-docs", swaggerUi.serve, swaggerUi.setup(openApiSpec));

  app.get("/health", (_req, res) => {
    res.json({
      status: "ok",
      database: store.mode,
      broker: broker.brokerMode,
      timestamp: new Date().toISOString()
    });
  });

  app.get("/api/incidents", async (req, res, next) => {
    try {
      const { category, status } = req.query;
      const items = await store.listIncidents({ category, status });
      res.json(items);
    } catch (err) {
      next(err);
    }
  });

  app.get("/api/incidents/:id", async (req, res, next) => {
    try {
      const incident = await store.getIncidentById(req.params.id);
      if (!incident) return res.status(404).json({ error: "Incident not found" });
      res.json(incident);
    } catch (err) {
      next(err);
    }
  });

  app.post("/api/incidents", async (req, res, next) => {
    try {
      const { title, description, category, severity, address, latitude, longitude, reporterName } = req.body;
      if (!title || !description || !address || latitude === undefined || longitude === undefined) {
        return res.status(400).json({
          error: "Fields title, description, address, latitude, and longitude are required"
        });
      }

      const safeCategory = VALID_CATEGORIES.includes(category) ? category : "POTHOLE";
      const safeSeverity = VALID_SEVERITIES.includes(severity) ? severity : "MEDIUM";

      const created = await store.createIncident({
        title,
        description,
        category: safeCategory,
        severity: safeSeverity,
        address,
        latitude: Number(latitude),
        longitude: Number(longitude),
        reporterName: reporterName || "Ciudadano"
      });

      await broker.publish(
        "incident.created",
        created.id,
        `Nuevo reporte [${created.category}]: ${created.title} (${created.address})`
      );

      res.status(201).json(created);
    } catch (err) {
      next(err);
    }
  });

  app.patch("/api/incidents/:id/status", async (req, res, next) => {
    try {
      const { status } = req.body;
      if (!VALID_STATUSES.includes(status)) {
        return res.status(400).json({ error: `Invalid status. Allowed: ${VALID_STATUSES.join(", ")}` });
      }
      const updated = await store.updateStatus(req.params.id, status);
      if (!updated) return res.status(404).json({ error: "Incident not found" });

      await broker.publish(
        "incident.status_updated",
        updated.id,
        `Estado actualizado a ${updated.status}: ${updated.title}`
      );

      res.json(updated);
    } catch (err) {
      next(err);
    }
  });

  app.post("/api/incidents/:id/upvote", async (req, res, next) => {
    try {
      const updated = await store.upvote(req.params.id);
      if (!updated) return res.status(404).json({ error: "Incident not found" });

      await broker.publish(
        "incident.upvoted",
        updated.id,
        `Confirmación ciudadana #${updated.upvotes} en: ${updated.title}`
      );

      res.json(updated);
    } catch (err) {
      next(err);
    }
  });

  app.delete("/api/incidents/:id", async (req, res, next) => {
    try {
      const deleted = await store.deleteIncident(req.params.id);
      if (!deleted) return res.status(404).json({ error: "Incident not found" });

      await broker.publish(
        "incident.deleted",
        req.params.id,
        `Reporte eliminado (${req.params.id})`
      );

      res.status(204).send();
    } catch (err) {
      next(err);
    }
  });

  app.get("/api/analytics/summary", async (_req, res, next) => {
    try {
      const all = await store.listIncidents();
      const byCategory = {};
      const byStatus = { REPORTED: 0, IN_PROGRESS: 0, RESOLVED: 0 };
      let totalUpvotes = 0;

      for (const item of all) {
        byCategory[item.category] = (byCategory[item.category] || 0) + 1;
        byStatus[item.status] = (byStatus[item.status] || 0) + 1;
        totalUpvotes += item.upvotes || 0;
      }

      res.json({
        totalIncidents: all.length,
        totalUpvotes,
        byStatus,
        byCategory
      });
    } catch (err) {
      next(err);
    }
  });

  app.get("/api/queue/events", async (req, res, next) => {
    try {
      const limit = Math.min(Number(req.query.limit) || 25, 100);
      const events = await store.listQueueEvents(limit);
      res.json(events);
    } catch (err) {
      next(err);
    }
  });

  app.use((err, _req, res, _next) => {
    console.error("[API Error]", err);
    res.status(500).json({ error: "Internal server error" });
  });

  return app;
}
