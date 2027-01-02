# Tip service (port 8084)

Eco-friendly tips. Own H2 database, registered in Eureka, configured by the Config Server.

| Method | Path | Role through the gateway |
|---|---|---|
| GET | /api/tips, /api/tips/{id} | any logged-in role |
| POST, PUT, DELETE | /api/tips, /api/tips/{id} | COORDINATOR |

- Swagger: http://localhost:8084/swagger-ui.html
- Synchronous: `school` calls this service with OpenFeign (`GET /api/classes/tips`).
- Asynchronous: creating a tip sends `tip.created` to `ecoschool.events`; `school` listens.
- Run: `docker compose up -d --build mysql rabbitmq keycloak config-server eureka gateway tip school`
