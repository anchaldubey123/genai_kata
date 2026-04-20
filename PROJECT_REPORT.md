# 📋 Office Supply Management System — Project Report

> **Project:** Office Supply Management System  
> **Tech Stack:** Java 17 · Spring Boot 3.2.5 · Spring Security · Spring Data JPA · H2 · Thymeleaf · Bootstrap 5 · Maven  
> **Methodology:** AI-Driven SDLC using 4 Specialized Agents  
> **Date:** April 2026

---

## 1. Executive Summary

This project delivers a complete **Office Supply Management System** built using a 4-phase AI-driven SDLC pipeline. Four specialized AI agents (Requirements Architect, Backend Code Generator, Test Suite Generator, and Local Deployment Builder) were orchestrated sequentially to take the project from requirements → architecture → implementation → testing → deployment-ready state.

The system supports **Admin** and **Employee** roles, enabling employees to request office supplies and admins to manage inventory and approve/reject requests — with full request history tracking.

---

## 2. SDLC Phases & AI Agents Used

```
┌─────────────────────┐     ┌──────────────────────────┐     ┌────────────────────────┐     ┌─────────────────────────┐
│  Phase 1             │     │  Phase 2                  │     │  Phase 3                │     │  Phase 4                 │
│  REQUIREMENTS        │────▶│  BACKEND CODE             │────▶│  TEST SUITE             │────▶│  LOCAL DEPLOYMENT        │
│  ARCHITECT           │     │  GENERATOR                │     │  GENERATOR              │     │  BUILDER                 │
│                      │     │                           │     │                         │     │                          │
│  • Design Document   │     │  • 37 Java source files   │     │  • 7 test files         │     │  • Build scripts         │
│  • ER Diagrams       │     │  • 5 DTOs + 2 Factories   │     │  • 84 test methods      │     │  • Run configurations    │
│  • Sequence Diagrams │     │  • 9 Thymeleaf templates  │     │  • Unit + Integration   │     │  • JaCoCo coverage       │
│  • API Contract      │     │  • Spring Security config │     │  • Security tests       │     │  • README documentation  │
└─────────────────────┘     └──────────────────────────┘     └────────────────────────┘     └─────────────────────────┘
```

| Phase | Agent | Input | Output | Status |
|-------|-------|-------|--------|--------|
| 1 | **requirements-architect** | Raw requirements (10 rules) | `design-document.md`, `sequence-diagram.md`, `api-contract.md` | ✅ Done |
| 2 | **backend-code-generator** | Design specs + API contracts | 37 Java files, 9 HTML templates, config files | ✅ Done |
| 3 | **test-suite-generator** | Source code + design specs | 7 test files with 84 test methods | ✅ Done |
| 4 | **local-deployment-builder** | Complete project | Build scripts, run configs, README | ✅ Done |

---

## 3. Architecture Overview

### 3.1 Layered Architecture Pattern

```
┌──────────────────────────────────────────────────────────────┐
│                      PRESENTATION LAYER                       │
│  ┌─────────────┐  ┌──────────────────┐  ┌─────────────────┐ │
│  │ Thymeleaf   │  │ REST Controllers │  │ Spring Security │ │
│  │ Templates   │  │ (API endpoints)  │  │ (Auth/AuthZ)    │ │
│  │ + Bootstrap │  │                  │  │                 │ │
│  └──────┬──────┘  └────────┬─────────┘  └────────┬────────┘ │
└─────────┼──────────────────┼─────────────────────┼──────────┘
          │                  │                     │
┌─────────┼──────────────────┼─────────────────────┼──────────┐
│         ▼                  ▼                     ▼           │
│                       SERVICE LAYER                          │
│  ┌─────────────────┐  ┌──────────────────┐  ┌────────────┐  │
│  │ SupplyRequest   │  │ Inventory        │  │ User       │  │
│  │ Service         │  │ Service          │  │ Service    │  │
│  └────────┬────────┘  └────────┬─────────┘  └─────┬──────┘  │
│           │                    │                   │         │
│  ┌────────┴────────────────────┴───────────────────┘         │
│  │  Factory Layer (SupplyRequestFactory, DTOFactory)         │
│  └────────┬──────────────────────────────────────────        │
└───────────┼──────────────────────────────────────────────────┘
            │
┌───────────┼──────────────────────────────────────────────────┐
│           ▼          PERSISTENCE LAYER                        │
│  ┌─────────────────┐  ┌──────────────────┐  ┌────────────┐  │
│  │ SupplyRequest   │  │ InventoryItem    │  │ User       │  │
│  │ Repository      │  │ Repository       │  │ Repository │  │
│  └────────┬────────┘  └────────┬─────────┘  └─────┬──────┘  │
└───────────┼──────────────────────┼─────────────────┼─────────┘
            │                      │                 │
            ▼                      ▼                 ▼
┌──────────────────────────────────────────────────────────────┐
│                     H2 IN-MEMORY DATABASE                     │
│       users  ◄──►  supply_requests  ◄──►  inventory_items    │
└──────────────────────────────────────────────────────────────┘
```

### 3.2 Design Patterns Used

| Pattern | Where Applied | Purpose |
|---------|--------------|---------|
| **Layered Architecture** | Controller → Service → Repository | Separation of concerns |
| **Factory Pattern** | `SupplyRequestFactory`, `DTOFactory` | Object creation encapsulation |
| **DTO Pattern** | 5 DTO classes | Decouple API from domain model |
| **Repository Pattern** | Spring Data JPA Repositories | Data access abstraction |
| **Template Method** | `CustomUserDetailsService` | Spring Security integration |
| **MVC Pattern** | Controllers + Thymeleaf views | UI rendering |

---

## 4. Entity-Relationship Diagram

```mermaid
erDiagram
    USER {
        Long id PK "Auto-generated"
        String username "UNIQUE, NOT NULL"
        String password "BCrypt hash"
        Role role "ADMIN or EMPLOYEE"
        String fullName "NOT NULL"
        String email "UNIQUE"
        LocalDateTime createdAt "Auto-set"
    }

    INVENTORY_ITEM {
        Long id PK "Auto-generated"
        String itemName "UNIQUE, NOT NULL"
        String description "Optional"
        Integer quantity "Current stock >= 0"
        Integer reorderLevel "Low-stock threshold"
        LocalDateTime createdAt "Auto-set"
        LocalDateTime updatedAt "Auto-set"
    }

    SUPPLY_REQUEST {
        Long id PK "Auto-generated"
        String itemName "NOT NULL"
        Integer quantity "Must be > 0"
        String remarks "Optional"
        RequestStatus status "PENDING/APPROVED/REJECTED"
        String rejectionReason "Optional (on reject)"
        LocalDateTime createdAt "Auto-set"
        LocalDateTime updatedAt "Auto-set"
    }

    USER ||--o{ SUPPLY_REQUEST : "submits (employee)"
    USER ||--o{ SUPPLY_REQUEST : "processes (admin)"
    INVENTORY_ITEM ||--o{ SUPPLY_REQUEST : "referenced by itemName"
```

---

## 5. Key Sequence Diagrams

### 5.1 Employee Submits Supply Request

```mermaid
sequenceDiagram
    actor Employee
    participant Browser
    participant SpringSecurity
    participant WebController
    participant RequestAPI as SupplyRequestApiController
    participant RequestService as SupplyRequestService
    participant Factory as SupplyRequestFactory
    participant Repo as SupplyRequestRepository
    participant DB as H2 Database

    Employee->>Browser: Login with credentials
    Browser->>SpringSecurity: POST /login
    SpringSecurity->>DB: Validate credentials (BCrypt)
    SpringSecurity-->>Browser: 302 → /employee/dashboard

    Employee->>Browser: Fill request form (item, qty, remarks)
    Browser->>RequestAPI: POST /api/requests {itemName, quantity, remarks}
    RequestAPI->>RequestService: createRequest(dto, currentUser)
    RequestService->>Factory: createFromDTO(dto, employee)
    Factory-->>RequestService: SupplyRequest (status=PENDING)
    RequestService->>Repo: save(request)
    Repo->>DB: INSERT INTO supply_requests
    DB-->>Repo: Saved (id=1, status=PENDING)
    RequestService-->>RequestAPI: SupplyRequestResponseDTO
    RequestAPI-->>Browser: 201 Created
```

### 5.2 Admin Approves Request (Inventory Updated)

```mermaid
sequenceDiagram
    actor Admin
    participant Browser
    participant RequestAPI as SupplyRequestApiController
    participant RequestService as SupplyRequestService
    participant InventoryService
    participant RequestRepo as SupplyRequestRepository
    participant InventoryRepo as InventoryItemRepository
    participant DB as H2 Database

    Admin->>Browser: View pending requests
    Browser->>RequestAPI: GET /api/requests?status=PENDING
    RequestAPI-->>Browser: List of pending requests

    Admin->>Browser: Click "Approve" on request #1
    Browser->>RequestAPI: PUT /api/requests/1/approve

    RequestAPI->>RequestService: approveRequest(1, admin)
    RequestService->>RequestRepo: findById(1)
    RequestRepo->>DB: SELECT * FROM supply_requests WHERE id=1
    DB-->>RequestService: SupplyRequest {itemName="Pens", quantity=25, status=PENDING}

    RequestService->>InventoryService: reduceStock("Pens", 25)
    InventoryService->>InventoryRepo: findByItemName("Pens")
    InventoryRepo->>DB: SELECT * FROM inventory_items WHERE item_name='Pens'
    DB-->>InventoryService: InventoryItem {quantity=100}

    Note over InventoryService: 100 >= 25 ✓ Sufficient stock
    InventoryService->>InventoryService: quantity = 100 - 25 = 75
    InventoryService->>InventoryRepo: save(item)
    InventoryRepo->>DB: UPDATE inventory_items SET quantity=75

    RequestService->>RequestService: status=APPROVED, processedBy=admin
    RequestService->>RequestRepo: save(request)
    RequestRepo->>DB: UPDATE supply_requests SET status='APPROVED'

    RequestService-->>RequestAPI: SupplyRequestResponseDTO
    RequestAPI-->>Browser: 200 OK (Approved)
```

### 5.3 Admin Rejects Request

```mermaid
sequenceDiagram
    actor Admin
    participant Browser
    participant RequestAPI as SupplyRequestApiController
    participant RequestService as SupplyRequestService
    participant RequestRepo as SupplyRequestRepository
    participant DB as H2 Database

    Admin->>Browser: Click "Reject" on request #2
    Browser->>RequestAPI: PUT /api/requests/2/reject {reason: "Budget exceeded"}

    RequestAPI->>RequestService: rejectRequest(2, "Budget exceeded", admin)
    RequestService->>RequestRepo: findById(2)
    DB-->>RequestService: SupplyRequest {status=PENDING}

    RequestService->>RequestService: status=REJECTED, rejectionReason="Budget exceeded"
    RequestService->>RequestRepo: save(request)
    RequestRepo->>DB: UPDATE supply_requests SET status='REJECTED'

    RequestService-->>RequestAPI: SupplyRequestResponseDTO
    RequestAPI-->>Browser: 200 OK (Rejected)
    Note over DB: No inventory change on rejection
```

---

## 6. Complete File Inventory

### 6.1 Source Files (37 Java + 9 HTML + configs)

| Layer | File | Purpose |
|-------|------|---------|
| **Entry Point** | `OfficeSupplyApplication.java` | Spring Boot main class |
| **Models** | `User.java` | User entity (JPA) |
| | `InventoryItem.java` | Inventory item entity |
| | `SupplyRequest.java` | Supply request entity |
| | `Role.java` | Enum: ROLE_ADMIN, ROLE_EMPLOYEE |
| | `RequestStatus.java` | Enum: PENDING, APPROVED, REJECTED |
| **DTOs** | `SupplyRequestCreateDTO.java` | Request creation input |
| | `SupplyRequestResponseDTO.java` | Request response output |
| | `RejectRequestDTO.java` | Rejection with reason |
| | `InventoryItemDTO.java` | Inventory view model |
| | `UserDTO.java` | User info (no password) |
| **Repositories** | `UserRepository.java` | User data access |
| | `SupplyRequestRepository.java` | Request queries (by employee, status) |
| | `InventoryItemRepository.java` | Inventory queries |
| **Services** | `SupplyRequestService.java` | Request CRUD + approve/reject logic |
| | `InventoryService.java` | Stock management + reduction |
| | `UserService.java` | User lookup |
| | `CustomUserDetailsService.java` | Spring Security integration |
| **Factories** | `SupplyRequestFactory.java` | Creates SupplyRequest from DTO |
| | `DTOFactory.java` | Converts entities → DTOs |
| **Controllers** | `AuthController.java` | Login/logout pages |
| | `SupplyRequestApiController.java` | REST API for requests |
| | `InventoryApiController.java` | REST API for inventory |
| | `WebController.java` | Thymeleaf page routing |
| **Exceptions** | `GlobalExceptionHandler.java` | @ControllerAdvice error handling |
| | `ResourceNotFoundException.java` | 404 errors |
| | `InsufficientStockException.java` | Stock validation |
| | `InvalidRequestStateException.java` | State transition errors |
| **Config** | `SecurityConfig.java` | Spring Security + role-based access |
| | `DataSeeder.java` | Seeds users + inventory on startup |
| | `application.properties` | H2, JPA, Thymeleaf config |
| **Templates** | `login.html` | Login page |
| | `admin/dashboard.html` | Admin home |
| | `admin/requests.html` | Manage requests |
| | `admin/inventory.html` | View inventory |
| | `employee/dashboard.html` | Employee home |
| | `employee/request-form.html` | Submit request form |
| | `employee/my-requests.html` | View request history |
| | `fragments/header.html` | Shared navigation bar |
| | `fragments/footer.html` | Shared footer |

### 6.2 Test Files (7 files, 84+ test methods)

| Test File | Type | Tests | Coverage Area |
|-----------|------|-------|---------------|
| `SupplyRequestServiceTest.java` | Unit | 20 | Create, approve, reject, history, validation |
| `InventoryServiceTest.java` | Unit | 10 | Get all, get by ID, reduce stock, low stock |
| `SupplyRequestApiControllerTest.java` | WebMvc | 16 | REST endpoints + auth + CSRF |
| `InventoryApiControllerTest.java` | WebMvc | 8 | Inventory REST + role access |
| `SecurityConfigTest.java` | Integration | 19 | All role-based access rules |
| `SupplyRequestIntegrationTest.java` | E2E Integration | 11 | Full workflow end-to-end |
| `OfficeSupplyApplicationTests.java` | Smoke | 1 | Context loads |

---

## 7. API Endpoints Summary

### 7.1 REST API Endpoints

| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| `POST` | `/api/requests` | EMPLOYEE | Submit new supply request |
| `GET` | `/api/requests` | ADMIN | List all requests (filter by status) |
| `GET` | `/api/requests/my` | EMPLOYEE | List own requests |
| `PUT` | `/api/requests/{id}/approve` | ADMIN | Approve a pending request |
| `PUT` | `/api/requests/{id}/reject` | ADMIN | Reject with optional reason |
| `GET` | `/api/inventory` | ADMIN | List all inventory items |
| `GET` | `/api/inventory/{id}` | ADMIN | Get single inventory item |

### 7.2 Web Page Routes (Thymeleaf)

| Route | Access | Page |
|-------|--------|------|
| `/login` | Public | Login form |
| `/admin/dashboard` | ADMIN | Admin home with stats |
| `/admin/requests` | ADMIN | Manage pending/all requests |
| `/admin/inventory` | ADMIN | View inventory table |
| `/employee/dashboard` | EMPLOYEE | Employee home with stats |
| `/employee/requests/new` | EMPLOYEE | Submit request form |
| `/employee/requests` | EMPLOYEE | My request history |

---

## 8. Security Architecture

```
┌───────────────────────────────────────────────────┐
│                 Spring Security Filter Chain        │
│                                                     │
│  Request → UsernamePasswordAuthFilter               │
│         → CSRF Protection (enabled)                 │
│         → Session Management                        │
│         → Role-Based URL Authorization:             │
│                                                     │
│    /admin/**    → requires ROLE_ADMIN               │
│    /employee/** → requires ROLE_EMPLOYEE            │
│    /api/**      → requires authentication           │
│    /login, /css, /js → public access                │
│                                                     │
│  Authentication: BCrypt password hashing             │
│  Session: JSESSIONID cookie                          │
│  Role redirect: CustomAuthenticationSuccessHandler   │
│    ADMIN    → /admin/dashboard                       │
│    EMPLOYEE → /employee/dashboard                    │
└───────────────────────────────────────────────────┘
```

### Pre-seeded Users

| Username | Password | Role | Full Name |
|----------|----------|------|-----------|
| `admin` | `admin123` | ADMIN | System Administrator |
| `john` | `john123` | EMPLOYEE | John Doe |
| `jane` | `jane123` | EMPLOYEE | Jane Smith |

---

## 9. Pre-seeded Inventory

| Item | Initial Stock | Reorder Level |
|------|--------------|---------------|
| Printer Paper (A4) | 500 | 50 |
| Ballpoint Pens (Blue) | 200 | 20 |
| Sticky Notes (3x3) | 150 | 15 |
| Stapler | 30 | 5 |
| Paper Clips (Box) | 100 | 10 |
| Whiteboard Markers | 80 | 10 |
| Manila Folders | 200 | 20 |
| Binder Clips (Large) | 50 | 5 |
| Highlighters (Set) | 60 | 10 |
| Desk Organizer | 25 | 3 |

---

## 10. Technology Stack Details

| Component | Technology | Version | Purpose |
|-----------|-----------|---------|---------|
| Language | Java | 17 (LTS) | Core language |
| Framework | Spring Boot | 3.2.5 | Application framework |
| Security | Spring Security | 6.x | Authentication & authorization |
| ORM | Spring Data JPA / Hibernate | 6.x | Database access |
| Database | H2 | Latest | In-memory database (zero setup) |
| UI Engine | Thymeleaf | 3.x | Server-side HTML rendering |
| CSS Framework | Bootstrap | 5.3 | Responsive UI styling |
| Build Tool | Maven | 3.x | Dependency management & build |
| Testing | JUnit 5 + Mockito + MockMvc | Latest | Unit, integration, E2E testing |
| Coverage | JaCoCo | 0.8.11 | Code coverage reporting |

---

## 11. How to Run

```bash
# 1. Build and test
cd office-supply-mgmt
mvn clean test

# 2. Start the application
mvn spring-boot:run

# 3. Open in browser
http://localhost:8080

# 4. View test coverage report (after running tests)
open target/site/jacoco/index.html
```

---

## 12. Project Deliverables Summary

| # | Deliverable | File/Location | Agent |
|---|-------------|--------------|-------|
| 1 | Design Document | `design-document.md` | requirements-architect |
| 2 | Sequence Diagrams (7 Mermaid) | `sequence-diagram.md` | requirements-architect |
| 3 | API Contract | `api-contract.md` | requirements-architect |
| 4 | Complete Backend (37 Java files) | `office-supply-mgmt/src/main/` | backend-code-generator |
| 5 | UI Templates (9 HTML files) | `office-supply-mgmt/src/main/resources/templates/` | backend-code-generator |
| 6 | Test Suite (7 files, 84 tests) | `office-supply-mgmt/src/test/` | test-suite-generator |
| 7 | Build & Run Scripts | `RUN_APP.bat`, `RUN_TESTS.bat` | local-deployment-builder |
| 8 | README Documentation | `office-supply-mgmt/README.md` | local-deployment-builder |
| 9 | This Project Report | `PROJECT_REPORT.md` | All phases combined |

---

*Generated through AI-Driven SDLC pipeline using 4 specialized agents — from requirements to deployment-ready in one session.*
