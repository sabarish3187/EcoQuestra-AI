## EcoQuestra backend

The Spring Boot backend is in `backend/`. It requires Java 21 and PostgreSQL/PostGIS.

Environment variables:

- `DB_URL` - PostgreSQL JDBC URL
- `DB_USER` - PostgreSQL username
- `DB_PASSWORD` - PostgreSQL password
- `JWT_SECRET` - JWT signing secret of at least 32 characters
- `JWT_EXPIRATION_MS` - JWT lifetime in milliseconds
- `STORAGE_PATH` - local uploaded-media directory
- `PUBLIC_STORAGE_URL` - public media URL prefix
- `AI_SERVICE_URL` - AI blur/severity service URL
- `CORS_ALLOWED_ORIGIN` - frontend origin
- `SERVER_PORT` - backend HTTP port

Run PostgreSQL/PostGIS:

```powershell
docker compose up -d postgis
```

Run the backend:

```powershell
cd backend
mvn spring-boot:run
```

Build and test:

```powershell
cd backend
mvn clean verify
```