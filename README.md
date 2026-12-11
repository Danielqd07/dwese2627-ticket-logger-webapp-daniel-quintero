# Ticket Logger - Daniel Quintero

Proyecto integrado con usuarios, roles, perfil, comunidades y provincias.

## Arranque

Desde la raíz, con Java 21 y Docker:

```bash
docker compose up -d
./mvnw spring-boot:run
```

En Windows: `mvnw.cmd spring-boot:run`. Abrir http://localhost:8080.

Rutas: `/regions`, `/provinces`, `/users`, `/roles`, `/profile/edit`.
El perfil usa el usuario de prueba admin@app.local, como en el proyecto original (sin autenticación).
Las imágenes se guardan en `ticket-logger-images/uploads`, configurable mediante `APP_UPLOAD_PATH` en `.env`.
Ejecutar desde la raíz del proyecto.
