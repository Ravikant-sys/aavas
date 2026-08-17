# Archura3D: Detailed Development Phases & Timeline

This document divides the engineering lifecycle of **Archura3D** into 6 distinct, sequential phases over a 12-week timeline. It maps tasks to the **Spring Boot** backend, **Python 3D** engine, and **React + Three.js** frontend.

---

```mermaid
gantt
    title Archura3D Project Roadmap (12 Weeks)
    dateFormat  X
    axisFormat %d
    
    section Phase 1: Infrastructure
    System Setup & Database Design    :active, p1, 0, 2
    
    section Phase 2: Backend
    Python 3D Engine & Inter-service Communication : p2, 2, 5
    
    section Phase 3: Web Client
    Frontend UI & WebGL 3D Viewer    : p3, 5, 7
    
    section Phase 4: Walkthrough
    Pointer Lock, WASD & Collision Physics : p4, 7, 9
    
    section Phase 5: Intelligence
    Recommendation Engine & Cost Optimizer : p5, 9, 11
    
    section Phase 6: Release
    Docker/K8s Deployment & Security Audits : p6, 11, 12
```

---

## Phase 1: Microservices Infrastructure & Database Setup (Weeks 1–2)

### Objectives
Establish the cloud-scalable microservices skeleton, set up local development containers, design schemas, and implement OAuth2/JWT security gateways.

### Key Tasks
1. **Spring Cloud Gateway Setup**: Configured to manage incoming traffic, handle CORS, and forward requests.
2. **Eureka Discovery Server**: Register all Spring Boot microservices.
3. **Auth & Identity Service**: Spring Security + OAuth2. Issues signed JWTs containing user roles and rate-limiting tiers.
4. **Planning Service**: Core CRUD API using Spring Data JPA.
5. **Database Configuration**: Spin up PostgreSQL with PostGIS extensions to support geo-coordinate operations for plot dimensions.
6. **Python FastAPI Setup**: Create the Python backend structure with standard dependencies (`numpy`, `trimesh`, `grpcio`).

### Deliverables
*   **API Gateway**: Runs on Port `8080`.
*   **Auth Service**: Token generation endpoints (`/oauth/token`, `/api/auth/register`).
*   **Planning Database Schema**: Table definitions for `Users`, `Projects`, `PlotDimensions`, and `LayoutJSON`.
*   **PostgreSQL Docker Compose**: Multi-container testing environment.

### Verification Criteria
*   Verify that API requests without a valid JWT are blocked with a `401 Unauthorized` response.
*   Confirm that containerized Spring Boot services register successfully with the Eureka Discovery Server.

---

## Phase 2: Python 3D Extrusion Engine & Inter-Service API (Weeks 3–5)

### Objectives
Build the procedural geometry engine in Python and set up secure, high-speed communication between Spring Boot and Python.

### Key Tasks
1. **gRPC Protocol Buffers**: Define `.proto` files for exchanging layout nodes (dimensions, walls, openings).
2. **Python Wall Extruder**: Write the algorithm to:
   - Accept room boundaries.
   - Calculate wall offsets.
   - Extrude 2D floor plans into 3D meshes.
3. **Opening Cutout Module**: Create boolean subtractions in the wall meshes to accommodate doors and windows.
4. **3D Asset Compiler**: Package the meshes, apply default textures (concrete, drywall, wood), and export as compressed `.glb` files.
5. **S3 Storage Link**: Configure the Python service to upload generated `.glb` assets to an AWS S3 bucket and return presigned URLs.

### Deliverables
*   `layout_service.proto`: Defines the message schema.
*   **Python Geometry Service**: Exposes gRPC endpoints for mesh generation.
*   **Spring Boot Client Integration**: Spring gRPC stub callers.

### Verification Criteria
*   Trigger a mock gRPC layout request and verify that a valid `.glb` file is compiled and successfully uploaded to S3.
*   Benchmark gRPC payload exchanges to ensure transaction times remain under 250ms.

---

## Phase 3: Frontend UI & Three.js 3D Viewer (Weeks 6–7)

### Objectives
Initialize the React frontend and create the WebGL viewport capable of rendering the generated 3D house files in real-time.

### Key Tasks
1. **Vite + React Setup**: Scaffold the UI with TypeScript. Configure global CSS variables for a dark-mode theme.
2. **Input Dashboard**: Build a simplified input panel (Plot Width, Plot Length, Budget Sliders).
3. **WebGL Viewport**: Integrate Three.js using React Three Fiber (`R3F`) and `@react-three/drei`.
4. **Three.js GLTFLoader**: Write the loader service to fetch and render the `.glb` files from S3 presigned URLs.
5. **Camera & Scene Setup**:
   - **Orbit Mode**: Implement camera rotating, panning, and zooming.
   - **Scene Lighting**: Set up directional sun tracking, soft ambient lights, and shadow maps.

### Deliverables
*   **Interactive Input UI**: Clean sliders and numeric inputs.
*   **Three.js Canvas Container**: Live WebGL viewer showing a grid base.
*   **GLTF Loader Component**: Loads and caches generated floor plan assets.

### Verification Criteria
*   Confirm the 3D viewport handles loading and rendering `.glb` files without drop-frame stuttering.
*   Verify that adjusting the input sliders updates the local state reactively.

---

## Phase 4: Point-of-View (POV) Walkthrough & Physics (Weeks 8–9)

### Objectives
Implement first-person camera movement and physics boundaries so users can walk through the rooms at eye level without clipping through walls.

### Key Tasks
1. **Pointer Lock controls**: Bind mouse-look controls to center on the canvas when the user clicks "Walkthrough Mode".
2. **Keyboard Movement Listener**: Map `W`, `A`, `S`, `D` and Arrow keys to camera translation vectors.
3. **Collision Detection System**:
   - Track camera coordinate bounds.
   - Convert wall meshes into static AABB bounding boxes (`THREE.Box3`).
   - Run intersection checks on every frame update loop. Block movement vectors if an intersection is detected.
4. **Procedural Furniture Spawner**: Render low-poly furniture placeholders (beds, couches, toilets, kitchen islands) inside designated room bounds.
5. **Floor/Ceiling Bounds**: Confine the camera height to a realistic eye-level vector ($Y = 5.5\text{ ft}$).

### Deliverables
*   **Walkthrough Controller**: Extends PointerLockControls.
*   **AABB Collision Engine**: Client-side bounding box array checker.
*   **Standard Low-Poly Asset Library**: Lightweight furniture placeholders.

### Verification Criteria
*   Verify that the first-person camera cannot walk through walls, doors, or boundaries.
*   Test that the frame rate remains stable at 60fps during walkthrough movement.

---

## Phase 5: Layout Recommendation & Cost Engine (Weeks 10–11)

### Objectives
Implement the template recommendation matching and real-time cost calculation dashboards.

### Key Tasks
1. **Plot Dimension Classifier**: Write the matching algorithm to query layout templates based on the plot's aspect ratio (Narrow, Square, Wide, Large).
2. **Cost Calculation Engine**:
   - Read material selection inputs (e.g. framing timber, concrete bricks).
   - Compute areas (slab foundation area, exterior wall surfaces, interior walls, roof area).
   - Multiply by unit cost rates.
3. **Material Swapper Sidebar**: Add dropdown controls to dynamically swap materials and update costs.
4. **Wet Wall Diagnostic Checker**: Scan room structures to verify if plumbing zones (bathrooms/kitchens) share walls and calculate savings.
5. **Perimeter Efficiency Auditor**: Calculate perimeter-to-area ratios and output warnings if layouts are structurally inefficient.

### Deliverables
*   **Template Matcher Module**: Maps dimensions to standard design presets.
*   **Cost Summary UI**: Live charts showing material, labor, and structure cost breakdowns.
*   **Diagnostic Report Dashboard**: Recommends optimizations to improve design efficiency.

### Verification Criteria
*   Confirm that inputting a narrow plot (e.g. 20x50 ft) highlights the Narrow Plot templates.
*   Verify that swapping foundation or roofing materials updates the estimated costs instantly.

---

## Phase 6: Cloud Deployment & Security Audits (Week 12)

### Objectives
Dockerize the system, deploy the microservices to production, configure rate limiters, and perform final integration tests.

### Key Tasks
1. **Docker Containerization**: Write `Dockerfile` configurations for Spring Boot, Python FastAPI, and Vite static build files.
2. **Kubernetes / ECS Orchestration**: Create service manifests, volume mounts, and load balancers.
3. **Gateway Security Hardening**:
   - Enforce HTTPS/TLS endpoints.
   - Configure Gateway rate limiting (maximum 60 mesh generations per user/hour to avoid GPU/CPU overloading).
4. **End-to-End Walkthrough Testing**: Run integration audits from the input screen to the final walkthrough.
5. **Performance Audits**: Profile WebGL assets for memory leaks.

### Deliverables
*   **Docker Images**: Pushed to the container registry.
*   **Kubernetes Manifests / Docker Compose**: Production-ready configurations.
*   **Production Deployment URL**: Live public web address.

### Verification Criteria
*   Confirm that API endpoints require HTTPS and reject unsecured HTTP connections.
*   Verify the entire user journey works seamlessly from project creation to 3D walk-through on mobile and desktop web browsers.
