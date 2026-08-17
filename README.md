# aavas: AI-Powered 3D Home Architect & Cost Optimizer

**aavas** is a highly scalable, secure microservice-based platform that allows users to input plot dimensions and budgets, get recommended architectural floor plans, view them in dynamic 3D, and walk around inside them in a first-person point-of-view (POV) walkthrough. It features a real-time cost optimization engine that audits structures for space and material efficiencies.

---

## 1. System Architecture

The platform splits core responsibilities across two main technology ecosystems:

*   **Spring Boot Microservices (Java)**:
    *   `eureka-server`: Registry server managing service addresses dynamically.
    *   `api-gateway`: Security and routing node on port `8080` with built-in Redis rate limiting.
    *   `auth-service`: Handles JWT token authentication, registration, and credentials using a secure MySQL database collection.
    *   `planning-service`: Manages CRUD operations for user blueprints using PostgreSQL + PostGIS.
*   **Python Geometry Engine (FastAPI)**:
    *   `python-mesh-service`: Procedural geometry generator. Exposes endpoints to extrude room coordinates into 3D walls and floor plates, compiling them as binary WebGL-renderable `.glb` assets.

---

## 2. Project Documentation

The complete architectural research, system design schemas, and project timelines are detailed in the `docs/` folder:

1.  [**System Architecture & Tech Design**](docs/research_and_design.md): Deep-dive into the microservice Gateway routing, database schema, gRPC protocols, and S3 asset deliveries.
2.  [**Architectural Floor Plans Research**](docs/architectural_templates_research.md): Dimension-specific design catalog for Narrow, Square, and Wide plots, detailing room distributions, circulation space savings, and plumbing wet-wall clustering.
3.  [**Project Roadmap & Phases**](docs/development_phases.md): Week-by-week timeline and key deliverables across all 6 development phases.

---

## 3. Database Infrastructure

The database dependencies are containerized and run locally via Docker:
*   **MySQL Database** (Authentication storage): Mapped to host port `3307` (container port `3306`).
*   **PostgreSQL / PostGIS Database** (Planning storage): Listening on port `5432`.
*   **Redis Cache** (API Gateway rate limiter): Listening on port `6379`.
