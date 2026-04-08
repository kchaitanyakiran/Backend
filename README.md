# Backend

AgriLink Spring Boot backend. Configure `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, and `CORS_ALLOWED_ORIGINS` in production.

## Deploy on Render, Railway, or a Java VPS

- Repository: `https://github.com/kchaitanyakiran/Backend`
- Java version: `21`
- Build command: `chmod +x mvnw && ./mvnw package -DskipTests`
- Start command: `java -jar target/backend-0.0.1-SNAPSHOT.jar`

## Required Environment Variables

- `DB_URL`: production MySQL JDBC URL
- `DB_USERNAME`: production MySQL username
- `DB_PASSWORD`: production MySQL password
- `JWT_SECRET`: long random secret for JWT signing
- `JWT_EXPIRATION_MS`: `86400000`
- `CORS_ALLOWED_ORIGINS`: deployed frontend URL, for example `https://your-frontend-domain`

The app also supports Docker deployment with `Dockerfile`.
