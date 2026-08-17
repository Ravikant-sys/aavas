# Archura3D: System Design, Research & Architecture

This document outlines the architecture, UX simplicity rules, land-to-layout recommendation engine, and a secure, scalable microservice architecture powered by **Spring Boot** and **Python**.

---

## 1. Simplified User-Centric Design Principles (UX/UI)

To prevent the platform from feeling like a complex CAD tool, we implement the **"Concept to Walkthrough"** three-step funnel:

1. **Step 1: Plot & Budget Input**:
   - The user inputs only three numbers: **Plot Width**, **Plot Length**, and **Target Budget**.
   - No engineering jargon. 
2. **Step 2: Instant Template Recommendation (The "Perfect Design")**:
   - The engine automatically matches the plot's aspect ratio and dimensions with optimized, code-compliant templates.
   - The user views these options in cards (e.g., "Max Sun Linear House," "Spacious Courtyard Villa," or "Compact Double-Story").
3. **Step 3: Interactive 3D Walkthrough**:
   - The chosen plan is rendered instantly. The user clicks "Enter 3D Walk" and can move around immediately.
   - Changes are made using a simple "Room Swapper" or slider system, shielding them from coordinate manipulation.

---

## 2. Land Dimension-to-Layout Recommendation Engine

The system uses standard dimension classification rules to select and recommend the "perfect" house plan:

```
                      +-----------------------------+
                      |   Plot Width & Length Input |
                      +--------------+--------------+
                                     |
         +---------------------------+---------------------------+
         | (< 25 ft Width)           | (1:1 to 1:1.2 Ratio)      | (Width > 35 ft)
         v                           v                           v
+------------------+        +------------------+        +------------------+
|   Linear Row     |        |   Central Lobby  |        |    L-Shape /     |
|   House Template |        |   Or U-Shape Plan|        |   Courtyard Plan |
+------------------+        +------------------+        +------------------+
```

### Recommendation Rule Matrix

| Dimension Profile | Target Plot Ratios | Recommended Architectural Layout | Key Optimizations |
| :--- | :--- | :--- | :--- |
| **Narrow Plot** | Width < 25 ft | **Linear Row House (Single Wet Wall)** | Stack staircase in center; place skylights/shafts for interior light. Group all plumbing on one lateral wall. |
| **Compact Square** | Width:Length $\approx$ 1:1 (e.g., 30x30) | **Central Core Plan** | Minimize hallways. Center the living room, and distribute bedrooms to corners. Saves ~12% circulation area. |
| **Wide Frontage** | Width > Length (e.g., 50x30) | **Linear Split-Wing** | Place kitchen/living in center; separate master bedroom and guest bedroom on left and right wings to maximize window views. |
| **Deep Rectangular** | Width:Length > 1:1.5 | **L-Shape Courtyard** | Create an indoor-outdoor patio. The L-shape gives all rooms double-aspect natural lighting. |

---

## 3. Scalable Microservices Architecture

To ensure enterprise-grade scalability, security, and computational efficiency, the system splits responsibilities between **Spring Boot (Java)** and **Python**.

```mermaid
graph TD
    A[Client Browser] -->|HTTPS / JWT| B[API Gateway: Spring Cloud Gateway]
    B -->|Route Auth| C[Auth Service: Spring Security + OAuth2]
    B -->|Route Plan Data| D[House Planning Service: Spring Boot]
    B -->|Route 3D Render| E[3D POV Generation Service: Python]
    
    D -->|PostgreSQL DB| F[(Layouts & Materials DB)]
    E -->|gRPC / REST| D
    
    subgraph Spring Boot Eco-system
        B
        C
        D
    end
    
    subgraph Python Engine
        E
    end
```

### Microservice Directory & Roles

#### 1. API Gateway & Auth Service (Spring Boot + Spring Security)
* **Technology**: Spring Cloud Gateway, OAuth2, JWT, Spring Security.
* **Role**: 
  - Validates client requests.
  - Secures user blueprints with role-based access control.
  - Implements Rate Limiting (using Redis token bucket) to prevent brute-force API calls or heavy 3D rendering server overload.

#### 2. House Planning Service (Spring Boot + Spring Data JPA)
* **Technology**: Java 17+, Hibernate, PostgreSQL.
* **Role**:
  - Manages CRUD operations for user floor plans.
  - Computes cost allocations using the cost optimization database.
  - Saves layouts as structural relational node schemas.

#### 3. 3D POV Generation Service (Python + FastAPI)
* **Technology**: Python 3.10, FastAPI, NumPy, Trimesh, PyVista.
* **Role**:
  - Receives the 2D layout layout coordinates from the Spring Boot service.
  - Runs architectural validation algorithms (e.g., verifying egress widths, natural light surface ratios).
  - Procedurally extrudes 2D coordinate bounds into physical 3D geometries, generating `.glb` or `.gltf` files, and returns their URIs.
  - Calculates cameras' optimal POV collision nodes for walk-around collision boundaries.

---

## 4. Secure & Scalable Data Communication

### Inter-Service Communication: REST vs. gRPC
* Spring Boot communicates with the Python generation engine via **gRPC** for low-latency serialization. 
* Python calculates the 3D meshes and saves the generated asset binary straight to an **S3 Object Storage** bucket, returning the presigned URL to Spring Boot, which relays it back to the client. This prevents raw binary data from choking the API gateway.

### Data Model for Layout Interchange (JSON Schema)
```json
{
  "$schema": "http://json-schema.org/draft-07/schema#",
  "title": "HouseLayout",
  "type": "object",
  "properties": {
    "userId": { "type": "string" },
    "projectId": { "type": "string" },
    "plot": {
      "type": "object",
      "properties": {
        "width": { "type": "number", "minimum": 10 },
        "length": { "type": "number", "minimum": 10 }
      },
      "required": ["width", "length"]
    },
    "rooms": {
      "type": "array",
      "items": {
        "type": "object",
        "properties": {
          "id": { "type": "string" },
          "type": { "type": "string", "enum": ["bedroom", "bathroom", "kitchen", "living", "hallway"] },
          "x": { "type": "number" },
          "z": { "type": "number" },
          "w": { "type": "number" },
          "h": { "type": "number" }
        },
        "required": ["id", "type", "x", "z", "w", "h"]
      }
    }
  },
  "required": ["userId", "projectId", "plot", "rooms"]
}
```

---

## 5. Development Phases & Implementation Roadmap

```
PHASE 1: Microservices Skeleton (Weeks 1-3)
 ├── Bootstrap Spring Boot Auth & Gateway Services
 ├── Setup Spring Boot House Planning CRUD API
 └── Bootstrap Python FastAPI 3D Geometry Extrusion Microservice

PHASE 2: Layout Generator & Three.js Canvas (Weeks 4-6)
 ├── Write 2D-to-3D glTF Generator in Python
 ├── Implement client-side Three.js Viewer displaying procedural rooms
 └── Write Layout Selection algorithm (Narrow, Square, Wide plot matching)

PHASE 3: First-Person Walking Mode & Physics (Weeks 7-9)
 ├── Implement PointerLockControls for browser walk-around
 ├── Setup collision logic using Python-generated wall meshes
 └── Connect cost optimization metrics to Spring Boot calculators

PHASE 4: Security Audit & Deployment (Weeks 10-12)
 ├── Configure JWT authentication & SSL/TLS handshakes
 ├── Dockerize and deploy to Kubernetes or AWS ECS
 └── End-to-end testing of design, generation, and walkthrough flow
```
