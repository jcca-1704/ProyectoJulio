export function buildOpenApiSpec(baseUrl) {
  return {
    openapi: "3.0.3",
    info: {
      title: "CiudadActiva Cloud REST API",
      version: "1.0.0",
      description:
        "API REST propia en la nube para el Proyecto Integrador Android (CiudadActiva). Respaldada por MongoDB NoSQL y arquitectura orientada a eventos con RabbitMQ."
    },
    servers: [
      {
        url: baseUrl || "http://localhost:3000",
        description: "Servidor principal"
      }
    ],
    tags: [
      { name: "Health", description: "Estado de API, MongoDB NoSQL y RabbitMQ" },
      { name: "Incidents", description: "Gestión CRUD de reportes ciudadanos" },
      { name: "Analytics", description: "Métricas agregadas por ciudad y categoría" },
      { name: "Queue", description: "Eventos procesados por el consumidor RabbitMQ" }
    ],
    components: {
      schemas: {
        Incident: {
          type: "object",
          properties: {
            id: { type: "string", example: "675f1b2c8e12a3456789abcd" },
            title: { type: "string", example: "Fuga de agua en Av. Universidad" },
            description: { type: "string", example: "Tubería rota con desperdicio de agua." },
            category: {
              type: "string",
              enum: ["POTHOLE", "WATER_LEAK", "STREET_LIGHT", "WASTE", "FALLEN_TREE", "TRAFFIC_SIGNAL"]
            },
            status: { type: "string", enum: ["REPORTED", "IN_PROGRESS", "RESOLVED"] },
            severity: { type: "string", enum: ["LOW", "MEDIUM", "HIGH", "CRITICAL"] },
            address: { type: "string", example: "Av. Universidad 420, Col. Centro" },
            latitude: { type: "number", example: 20.6597 },
            longitude: { type: "number", example: -103.3496 },
            reporterName: { type: "string", example: "María López" },
            upvotes: { type: "integer", example: 24 },
            createdAt: { type: "string", format: "date-time" }
          }
        },
        CreateIncidentRequest: {
          type: "object",
          required: ["title", "description", "address", "latitude", "longitude"],
          properties: {
            title: { type: "string" },
            description: { type: "string" },
            category: {
              type: "string",
              enum: ["POTHOLE", "WATER_LEAK", "STREET_LIGHT", "WASTE", "FALLEN_TREE", "TRAFFIC_SIGNAL"],
              default: "POTHOLE"
            },
            severity: {
              type: "string",
              enum: ["LOW", "MEDIUM", "HIGH", "CRITICAL"],
              default: "MEDIUM"
            },
            address: { type: "string" },
            latitude: { type: "number" },
            longitude: { type: "number" },
            reporterName: { type: "string", default: "Ciudadano" }
          }
        },
        UpdateStatusRequest: {
          type: "object",
          required: ["status"],
          properties: {
            status: { type: "string", enum: ["REPORTED", "IN_PROGRESS", "RESOLVED"] }
          }
        },
        QueueEvent: {
          type: "object",
          properties: {
            id: { type: "string" },
            eventType: { type: "string", example: "incident.created" },
            incidentId: { type: "string" },
            summary: { type: "string" },
            broker: { type: "string", example: "rabbitmq" },
            processedAt: { type: "string", format: "date-time" }
          }
        }
      }
    },
    paths: {
      "/health": {
        get: {
          tags: ["Health"],
          summary: "Verifica la salud del servicio, BD NoSQL y Broker de colas",
          responses: {
            200: { description: "Servicio saludable" }
          }
        }
      },
      "/api/incidents": {
        get: {
          tags: ["Incidents"],
          summary: "Lista todos los reportes ciudadanos con filtros opcionales",
          parameters: [
            { name: "category", in: "query", schema: { type: "string" } },
            { name: "status", in: "query", schema: { type: "string" } }
          ],
          responses: {
            200: {
              description: "Arreglo de incidencias",
              content: {
                "application/json": {
                  schema: { type: "array", items: { $ref: "#/components/schemas/Incident" } }
                }
              }
            }
          }
        },
        post: {
          tags: ["Incidents"],
          summary: "Crea un nuevo reporte ciudadano y publica evento incident.created en RabbitMQ",
          requestBody: {
            required: true,
            content: {
              "application/json": {
                schema: { $ref: "#/components/schemas/CreateIncidentRequest" }
              }
            }
          },
          responses: {
            201: {
              description: "Reporte creado",
              content: {
                "application/json": { schema: { $ref: "#/components/schemas/Incident" } }
              }
            },
            400: { description: "Datos inválidos" }
          }
        }
      },
      "/api/incidents/{id}": {
        get: {
          tags: ["Incidents"],
          summary: "Obtiene un reporte por su identificador",
          parameters: [{ name: "id", in: "path", required: true, schema: { type: "string" } }],
          responses: {
            200: {
              description: "Reporte encontrado",
              content: {
                "application/json": { schema: { $ref: "#/components/schemas/Incident" } }
              }
            },
            404: { description: "Reporte no encontrado" }
          }
        },
        delete: {
          tags: ["Incidents"],
          summary: "Elimina un reporte y publica evento incident.deleted en RabbitMQ",
          parameters: [{ name: "id", in: "path", required: true, schema: { type: "string" } }],
          responses: {
            204: { description: "Reporte eliminado" },
            404: { description: "Reporte no encontrado" }
          }
        }
      },
      "/api/incidents/{id}/status": {
        patch: {
          tags: ["Incidents"],
          summary: "Actualiza el estado de un reporte y publica evento incident.status_updated",
          parameters: [{ name: "id", in: "path", required: true, schema: { type: "string" } }],
          requestBody: {
            required: true,
            content: {
              "application/json": {
                schema: { $ref: "#/components/schemas/UpdateStatusRequest" }
              }
            }
          },
          responses: {
            200: {
              description: "Estado actualizado",
              content: {
                "application/json": { schema: { $ref: "#/components/schemas/Incident" } }
              }
            },
            400: { description: "Estado inválido" },
            404: { description: "Reporte no encontrado" }
          }
        }
      },
      "/api/incidents/{id}/upvote": {
        post: {
          tags: ["Incidents"],
          summary: "Confirma/vota un reporte ciudadano y publica evento incident.upvoted",
          parameters: [{ name: "id", in: "path", required: true, schema: { type: "string" } }],
          responses: {
            200: {
              description: "Voto registrado",
              content: {
                "application/json": { schema: { $ref: "#/components/schemas/Incident" } }
              }
            },
            404: { description: "Reporte no encontrado" }
          }
        }
      },
      "/api/analytics/summary": {
        get: {
          tags: ["Analytics"],
          summary: "Resumen estadístico de incidencias por estado y categoría",
          responses: {
            200: { description: "Métricas ciudadanas" }
          }
        }
      },
      "/api/queue/events": {
        get: {
          tags: ["Queue"],
          summary: "Lista los últimos eventos consumidos desde la cola RabbitMQ",
          parameters: [
            { name: "limit", in: "query", schema: { type: "integer", default: 25 } }
          ],
          responses: {
            200: {
              description: "Eventos procesados",
              content: {
                "application/json": {
                  schema: { type: "array", items: { $ref: "#/components/schemas/QueueEvent" } }
                }
              }
            }
          }
        }
      }
    }
  };
}
