import crypto from "node:crypto";
import mongoose from "mongoose";
import { IncidentModel, QueueEventModel } from "../models/IncidentModel.js";

const INITIAL_SEED = [
  {
    title: "Fuga de agua potable en Av. Universidad",
    description: "Tubería rota frente al parque central con pérdida constante de agua.",
    category: "WATER_LEAK",
    status: "IN_PROGRESS",
    severity: "HIGH",
    address: "Av. Universidad 420, Col. Centro",
    latitude: 20.6597,
    longitude: -103.3496,
    reporterName: "María López",
    upvotes: 24
  },
  {
    title: "Bache profundo en cruce escolar",
    description: "Hundimiento de asfalto que representa riesgo para ciclistas y transporte.",
    category: "POTHOLE",
    status: "REPORTED",
    severity: "CRITICAL",
    address: "Calle Hidalgo esq. Juárez",
    latitude: 20.6736,
    longitude: -103.344,
    reporterName: "Carlos Ramírez",
    upvotes: 37
  },
  {
    title: "Luminaria apagada en corredor peatonal",
    description: "Tres postes consecutivos sin iluminación nocturna cerca de parada de autobús.",
    category: "STREET_LIGHT",
    status: "RESOLVED",
    severity: "MEDIUM",
    address: "Blvd. Reforma 1180",
    latitude: 20.6782,
    longitude: -103.3621,
    reporterName: "Ana Torres",
    upvotes: 15
  }
];

/**
 * Capa de persistencia NoSQL (MongoDB Atlas / MongoDB).
 * Si MONGODB_URI no está configurada (ej. pruebas locales sin BD), utiliza un almacén
 * temporal en memoria claramente identificado en /health.
 */
export class IncidentStore {
  constructor() {
    this.mode = "in-memory-fallback";
    this.memoryIncidents = [];
    this.memoryEvents = [];
  }

  async connect(mongoUri) {
    if (mongoUri && !mongoUri.includes("USER:PASSWORD")) {
      try {
        await mongoose.connect(mongoUri, { serverSelectionTimeoutMS: 5000 });
        this.mode = "mongodb-nosql";
        const existingCount = await IncidentModel.countDocuments();
        if (existingCount === 0) {
          await IncidentModel.insertMany(INITIAL_SEED);
        }
        return this.mode;
      } catch (err) {
        console.warn("[DB] Could not connect to MongoDB, falling back to memory store:", err.message);
      }
    }

    this.mode = "in-memory-fallback";
    if (this.memoryIncidents.length === 0) {
      this.memoryIncidents = INITIAL_SEED.map((item) => ({
        id: crypto.randomUUID(),
        ...item,
        createdAt: new Date().toISOString()
      }));
    }
    return this.mode;
  }

  async listIncidents({ category, status } = {}) {
    if (this.mode === "mongodb-nosql") {
      const filter = {};
      if (category) filter.category = category;
      if (status) filter.status = status;
      const docs = await IncidentModel.find(filter).sort({ createdAt: -1 });
      return docs.map((d) => d.toApiJson());
    }
    return this.memoryIncidents
      .filter((item) => (!category || item.category === category) && (!status || item.status === status))
      .sort((a, b) => b.createdAt.localeCompare(a.createdAt));
  }

  async getIncidentById(id) {
    if (this.mode === "mongodb-nosql") {
      if (!mongoose.Types.ObjectId.isValid(id)) return null;
      const doc = await IncidentModel.findById(id);
      return doc ? doc.toApiJson() : null;
    }
    return this.memoryIncidents.find((i) => i.id === id) || null;
  }

  async createIncident(payload) {
    if (this.mode === "mongodb-nosql") {
      const doc = await IncidentModel.create(payload);
      return doc.toApiJson();
    }
    const created = {
      id: crypto.randomUUID(),
      title: payload.title,
      description: payload.description,
      category: payload.category || "POTHOLE",
      status: "REPORTED",
      severity: payload.severity || "MEDIUM",
      address: payload.address,
      latitude: Number(payload.latitude),
      longitude: Number(payload.longitude),
      reporterName: payload.reporterName || "Ciudadano",
      upvotes: 1,
      createdAt: new Date().toISOString()
    };
    this.memoryIncidents.unshift(created);
    return created;
  }

  async updateStatus(id, status) {
    if (this.mode === "mongodb-nosql") {
      if (!mongoose.Types.ObjectId.isValid(id)) return null;
      const doc = await IncidentModel.findByIdAndUpdate(id, { status }, { new: true });
      return doc ? doc.toApiJson() : null;
    }
    const found = this.memoryIncidents.find((i) => i.id === id);
    if (!found) return null;
    found.status = status;
    return found;
  }

  async upvote(id) {
    if (this.mode === "mongodb-nosql") {
      if (!mongoose.Types.ObjectId.isValid(id)) return null;
      const doc = await IncidentModel.findByIdAndUpdate(id, { $inc: { upvotes: 1 } }, { new: true });
      return doc ? doc.toApiJson() : null;
    }
    const found = this.memoryIncidents.find((i) => i.id === id);
    if (!found) return null;
    found.upvotes += 1;
    return found;
  }

  async deleteIncident(id) {
    if (this.mode === "mongodb-nosql") {
      if (!mongoose.Types.ObjectId.isValid(id)) return false;
      const res = await IncidentModel.findByIdAndDelete(id);
      return Boolean(res);
    }
    const before = this.memoryIncidents.length;
    this.memoryIncidents = this.memoryIncidents.filter((i) => i.id !== id);
    return this.memoryIncidents.length < before;
  }

  async recordQueueEvent(event) {
    if (this.mode === "mongodb-nosql") {
      const doc = await QueueEventModel.create(event);
      return doc.toApiJson();
    }
    const saved = {
      id: crypto.randomUUID(),
      ...event,
      processedAt: new Date().toISOString()
    };
    this.memoryEvents.unshift(saved);
    if (this.memoryEvents.length > 100) this.memoryEvents.pop();
    return saved;
  }

  async listQueueEvents(limit = 25) {
    if (this.mode === "mongodb-nosql") {
      const docs = await QueueEventModel.find().sort({ processedAt: -1 }).limit(limit);
      return docs.map((d) => d.toApiJson());
    }
    return this.memoryEvents.slice(0, limit);
  }
}
