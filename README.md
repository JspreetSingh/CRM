# Recruit CRM — Candidate Management System

**Live Demo:** https://crm-blue-delta-31.vercel.app/  

A scalable, Spring Boot 3 / Java 21 candidate management application demonstrating clean layered architecture, an **API Gateway** (`Spring Cloud Gateway`), role-based access control (`ADMIN`, `ENTERPRISE`, `CANDIDATE`), dynamic multi-criteria search & filtering, input validation, soft deletes, optimistic locking, Flyway migrations, React UI, and automated tests.

## Architecture

```
Client  -->  API Gateway (:8080)  -->  Candidate Service (:8081)  -->  H2 / PostgreSQL
              • JWT validation           • Layered Spring Boot API       • Normalized schema
              • Identity header inject   • RBAC + ownership checks       • Composite indexes
              • Strip spoofed headers    • JPA Specifications search     • Soft deletes
              • Rate limiting (429)      • Global exception handler      • Optimistic locking
              • Correlation ID & CORS    • Seeded demo data
```

## Project Structure

- `api-gateway/` — Spring Cloud Gateway (`config`, `filter`, `exception`, `util`)
- `candidate-service/` — Spring Boot REST API (`config`, `controller`, `dto`, `entity`, `enums`, `exception`, `repository`, `security`, `service`, `service/impl`, `util`)
- `docker-compose.yml` — PostgreSQL 16 setup for production-like persistence

## Data Model

- `users` — auth credentials and role (`ADMIN` | `CANDIDATE`)
- `candidates` — core profile, salary, experience, status, source, soft-delete flag, optimistic lock version
- `skills` — normalized lowercase skill catalog
- `candidate_skills` — join table with proficiency and years used
- `work_experience` — candidate employment history

## RBAC Matrix

| Endpoint | `ADMIN` | `CANDIDATE` |
| --- | :---: | :---: |
| `POST /api/v1/auth/register` / `login` | Public | Public |
| `POST /api/v1/candidates` | Create any candidate | Self-submit own profile (once; `status=NEW`, `source=PORTAL`) |
| `GET /api/v1/candidates` | Search/filter all candidates | View own profile only |
| `GET /api/v1/candidates/{id}` | View any | View own only (`403` otherwise) |
| `PUT /api/v1/candidates/{id}` | Update any (incl. status/source) | Update own only (cannot change status/source) |
| `DELETE /api/v1/candidates/{id}` | Soft-delete (`204`) | **Denied (`403`)** |
| `GET /api/v1/skills` | Yes | Yes |

## Demo Accounts (Seeded Automatically)

- **Admin:** `admin@recruitcrm.io` / `Admin@123`
- **Candidate:** `ananya.sharma@example.com` / `Candidate@123`

## Quick Start

### 1. Run tests
```bash
mvn test
```

### 2. Configure Database (Supabase or Local PostgreSQL)

`candidate-service/src/main/resources/application.yml` uses PostgreSQL directly:
- Set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` for **Supabase** (see `.env.example` for the exact JDBC URL format with `?sslmode=require`).
- If those environment variables are not set, it falls back to the local PostgreSQL URL (`jdbc:postgresql://localhost:5432/recruit_crm`), which anyone can edit directly in `application.yml`.
- Automated tests (`mvn test`) use an isolated in-memory H2 database via `application-test.yml`.

### 3. Start services
```bash
# Optional: start local PostgreSQL if not using Supabase
docker compose up -d

# Terminal 1
mvn -pl candidate-service spring-boot:run

# Terminal 2
mvn -pl api-gateway spring-boot:run
```

## Sample Requests (via Gateway `:8080`)

```bash
# Login as Admin
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@recruitcrm.io","password":"Admin@123"}'

# Search & multi-criteria filter
curl "http://localhost:8080/api/v1/candidates?q=backend&locationCountry=India&minExp=4&skills=java,spring%20boot&skillMatch=ALL&page=0&size=10" \
  -H "Authorization: Bearer <TOKEN>"
```
