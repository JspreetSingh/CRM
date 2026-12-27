# AI Usage & Contribution Summary

**Project:** Recruit CRM — Candidate Management System  
**Author:** Jaspreet Singh  
**Repository:** https://github.com/JspreetSingh/CRM  

In accordance with the assignment guidelines, this document transparently outlines **my engineering decisions and contributions** alongside **how AI tooling was used** to accelerate implementation.

---

## My Contributions (Jaspreet Singh)

- **Architecture & System Design:** Designed the core architecture on paper with an API Gateway in front of the backend service, separating edge concerns (auth, rate limiting, tracing) from domain logic.
- **Data Modeling Decisions:** Evaluated and intentionally kept the schema lean (removing unnecessary entities like `candidate_notes`), enforced normalized skills, and chose **Flyway migrations** (`db/migration/V1–V3`) over manual SQL edits.
- **Product & RBAC Rules:** Defined the 3-role model and permissions:
  - `ADMIN`: full CRUD, soft delete, and exclusive role-management permissions.
  - `ENTERPRISE`: strictly read-only visibility across candidates.
  - `CANDIDATE`: self-registration, self-submission (`POST /api/v1/candidates`), edit own profile, and **Withdraw Application** instead of destructive delete.
- **Database & Cloud Deployment:** Provisioned and connected **Supabase PostgreSQL**, pushed Docker images publicly to **Docker Hub** to avoid paid ACR costs, deployed both Java microservices on **Azure Container Apps**, deployed the frontend on **Vercel** (`vercel.json` proxy), and switched Azure containers to `min replicas = 1` to eliminate cold-start latency for reviewers.
- **UX & Product Testing:** Tested APIs via Postman and the live UI end-to-end, identified real issues (email overlap, modal stretching, rate-limit counter refresh, dropdown sizing, PostgreSQL enum check constraint mismatch, trailing space in Azure env var, hiding `Status` from Admin/Enterprise UI), and directed every fix.
- **Git Workflow:** Enforced incremental, PR-based feature branches (`main`, `feat/data-model-flyway`, `feat/candidate-apis-and-services`, `feat/frontend-and-docker`, `chore/vercel-config`) instead of a single bulk commit.

---

## AI Assistant Contributions

Used as a pair-programming accelerator for:

- **Scaffolding & Boilerplate:** Generating the Maven multi-module structure (`pom.xml`), Spring Boot layered classes (`entity`, `dto`, `repository`, `service`, `service/impl`, `controller`, `exception`, `util`), and React + Vite component scaffolding.
- **Query & Config Drafting:** Drafting `CandidateSpecification` for dynamic multi-criteria JPA filtering, `JwtAuthGatewayFilter` / `RateLimitGatewayFilter`, Flyway SQL migration scripts (`V1`–`V3`), multi-stage `Dockerfile`s, `nginx.conf`, and `vercel.json`.
- **Debugging & UI Polish:** Helping resolve the Hibernate/PostgreSQL `users_role_check` constraint issue, Spring placeholder syntax (`:` vs `=`), CSS layout/scroll fixes, and the live client-side rate-limit countdown.
- **Testing & Documentation:** Drafting initial unit/integration tests (`JwtAuthGatewayFilterTest`, `CandidateIntegrationTest`, `NormalizationUtilTest`), `README.md`, and formatting the submission PDF and diagrams.

---

## Ownership Statement

All architectural decisions, security/RBAC rules, database choices, cloud infrastructure setup, end-to-end testing, and final code review were driven and verified by **Jaspreet Singh**.
