import mongoose from "mongoose";

export const VALID_CATEGORIES = [
  "POTHOLE",
  "WATER_LEAK",
  "STREET_LIGHT",
  "WASTE",
  "FALLEN_TREE",
  "TRAFFIC_SIGNAL"
];

export const VALID_STATUSES = ["REPORTED", "IN_PROGRESS", "RESOLVED"];

export const VALID_SEVERITIES = ["LOW", "MEDIUM", "HIGH", "CRITICAL"];

const incidentSchema = new mongoose.Schema(
  {
    title: { type: String, required: true, trim: true, maxlength: 140 },
    description: { type: String, required: true, trim: true, maxlength: 1000 },
    category: { type: String, enum: VALID_CATEGORIES, default: "POTHOLE" },
    status: { type: String, enum: VALID_STATUSES, default: "REPORTED" },
    severity: { type: String, enum: VALID_SEVERITIES, default: "MEDIUM" },
    address: { type: String, required: true, trim: true, maxlength: 250 },
    latitude: { type: Number, required: true },
    longitude: { type: Number, required: true },
    reporterName: { type: String, default: "Ciudadano", trim: true, maxlength: 80 },
    upvotes: { type: Number, default: 1, min: 0 }
  },
  {
    timestamps: true
  }
);

incidentSchema.methods.toApiJson = function toApiJson() {
  return {
    id: this._id.toString(),
    title: this.title,
    description: this.description,
    category: this.category,
    status: this.status,
    severity: this.severity,
    address: this.address,
    latitude: this.latitude,
    longitude: this.longitude,
    reporterName: this.reporterName,
    upvotes: this.upvotes,
    createdAt: this.createdAt ? this.createdAt.toISOString() : new Date().toISOString()
  };
};

export const IncidentModel = mongoose.model("Incident", incidentSchema);

const queueEventSchema = new mongoose.Schema(
  {
    eventType: { type: String, required: true },
    incidentId: { type: String, required: true },
    summary: { type: String, required: true },
    broker: { type: String, required: true },
    processedAt: { type: Date, default: Date.now }
  },
  { versionKey: false }
);

queueEventSchema.methods.toApiJson = function toApiJson() {
  return {
    id: this._id.toString(),
    eventType: this.eventType,
    incidentId: this.incidentId,
    summary: this.summary,
    broker: this.broker,
    processedAt: this.processedAt.toISOString()
  };
};

export const QueueEventModel = mongoose.model("QueueEvent", queueEventSchema);
