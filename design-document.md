# Office Supply Management System — Design Document

> **Version:** 1.0  
> **Tech Stack:** Java 17, Spring Boot 3, Spring Security, Spring Data JPA, H2 Database, Thymeleaf, Maven  
> **Author:** Architecture Team  
> **Date:** 2025-07-15

---

## Table of Contents

1. [Requirements Summary](#1-requirements-summary)
2. [Entity Catalog](#2-entity-catalog)
3. [Role & Workflow Analysis](#3-role--workflow-analysis)
4. [Functional Specifications](#4-functional-specifications)
5. [Use Cases](#5-use-cases)
6. [ER Diagram](#6-er-diagram)
7. [Sequence Diagrams](#7-sequence-diagrams)
8. [API Contract Summary](#8-api-contract-summary)
9. [Class / Component Diagram](#9-class--component-diagram)
10. [Architecture & Scalability Notes](#10-architecture--scalability-notes)

---

## 1. Requirements Summary

### 1.1 Functional Requirements

| ID    | Requirement                                                                 | Priority |
|-------|-----------------------------------------------------------------------------|----------|
| FR-01 | Two roles exist in the system: **Admin** and **Employee**                   | HIGH     |
| FR-02 | Employees submit supply requests (item name, quantity, optional remarks)    | HIGH     |
| FR-03 | Admin can view current inventory (item name, stock quantity, reorder level) | HIGH     |
| FR-04 | Admin can approve requests (reduces inventory stock)                        | HIGH     |
| FR-05 | Admin can reject requests (with optional rejection reason)                  | HIGH     |
| FR-06 | Approved requests automatically reduce inventory quantity                   | HIGH     |
| FR-07 | System maintains full history of all requests with status tracking          | HIGH     |
| FR-08 | Employees can view their own request history                                | MEDIUM   |
| FR-09 | Admin can view all requests with filtering by status                        | MEDIUM   |
| FR-10 | Form-based login with role-based access control                             | HIGH     |

### 1.2 Non-Functional Requirements

| ID     | Requirement                                           | Details                                    |
|--------|-------------------------------------------------------|--------------------------------------------|
| NFR-01 | Authentication                                        | Form-based login via Spring Security        |
| NFR-02 | Authorization                                         | Role-based: ADMIN, EMPLOYEE                 |
| NFR-03 | Database                                              | In-memory H2 for easy setup and demo        |
| NFR-04 | API Style                                             | RESTful endpoints                           |
| NFR-05 | Architecture Pattern                                  | Layered: Controller → Service → Repository  |
| NFR-06 | UI Rendering                                          | Server-side via Thymeleaf templates          |
| NFR-07 | Build Tool                                            | Maven                                       |
| NFR-08 | Java Version                                          | Java 17 (LTS)                               |
| NFR-09 | Framework Version                                     | Spring Boot 3.x                             |

### 1.3 Constraints

- Single deployable artifact (monolithic Spring Boot JAR)
- No external database server required (H2 embedded)
- No email/notification integrations in v1
- No file upload/attachment support in v1
- Session-based authentication (not JWT/OAuth2)

### 1.4 Assumptions

- Admin accounts are pre-seeded via `data.sql` or `CommandLineRunner`
- Employee accounts are also pre-seeded (no self-registration in v1)
- Inventory items are pre-loaded; Admin can add/edit inventory via future enhancement
- Single-tenant application (one organization)
- All timestamps use server-local timezone

---

## 2. Entity Catalog

### 2.1 User

Represents any person who interacts with the system (Admin or Employee).

| Attribute   | Type                  | Constraints                        | Description                          |
|-------------|-----------------------|------------------------------------|--------------------------------------|
| id          | Long                  | PK, Auto-generated                 | Unique identifier                    |
| username    | String (50)           | NOT NULL, UNIQUE                   | Login username                       |
| password    | String (255)          | NOT NULL                           | BCrypt-hashed password               |
| role        | Enum (Role)           | NOT NULL                           | ADMIN or EMPLOYEE                    |
| fullName    | String (100)          | NOT NULL                           | Display name                         |
| email       | String (100)          | NOT NULL, UNIQUE                   | Email address                        |
| createdAt   | LocalDateTime         | NOT NULL, auto-set on creation     | Account creation timestamp           |

**Enum — Role:**
```
ROLE_ADMIN, ROLE_EMPLOYEE
```

### 2.2 InventoryItem

Represents a supply item tracked in the inventory.

| Attribute    | Type                  | Constraints                        | Description                                    |
|--------------|-----------------------|------------------------------------|------------------------------------------------|
| id           | Long                  | PK, Auto-generated                 | Unique identifier                              |
| itemName     | String (100)          | NOT NULL, UNIQUE                   | Name of the supply item                        |
| description  | String (500)          | NULLABLE                           | Optional description of the item               |
| quantity     | Integer               | NOT NULL, >= 0                     | Current stock quantity                         |
| reorderLevel | Integer               | NOT NULL, >= 0, default = 10       | Threshold below which stock is considered low  |
| createdAt    | LocalDateTime         | NOT NULL, auto-set on creation     | Record creation timestamp                      |
| updatedAt    | LocalDateTime         | NOT NULL, auto-set on update       | Last modification timestamp                    |

### 2.3 SupplyRequest

Represents an employee's request for office supplies.

| Attribute       | Type                  | Constraints                        | Description                                      |
|-----------------|-----------------------|------------------------------------|--------------------------------------------------|
| id              | Long                  | PK, Auto-generated                 | Unique identifier                                |
| employee        | User (ManyToOne)      | NOT NULL, FK → users.id            | The employee who submitted the request           |
| itemName        | String (100)          | NOT NULL                           | Requested item name                              |
| quantity        | Integer               | NOT NULL, > 0                      | Requested quantity                               |
| remarks         | String (500)          | NULLABLE                           | Optional notes from the employee                 |
| status          | Enum (RequestStatus)  | NOT NULL, default = PENDING        | Current status of the request                    |
| rejectionReason | String (500)          | NULLABLE                           | Reason if rejected (set by Admin)                |
| processedBy     | User (ManyToOne)      | NULLABLE, FK → users.id            | Admin who approved/rejected (null while PENDING) |
| createdAt       | LocalDateTime         | NOT NULL, auto-set on creation     | Request submission timestamp                     |
| updatedAt       | LocalDateTime         | NOT NULL, auto-set on update       | Last status-change timestamp                     |

**Enum — RequestStatus:**
```
PENDING, APPROVED, REJECTED
```

---

## 3. Role & Workflow Analysis

### 3.1 Actors

| Actor    | Role          | Description                                          |
|----------|---------------|------------------------------------------------------|
| Employee | ROLE_EMPLOYEE | Submits supply requests and views own request history |
| Admin    | ROLE_ADMIN    | Manages inventory, approves/rejects supply requests   |
| System   | (internal)    | Handles authentication, authorization, auto-updates   |

### 3.2 Workflow: Employee Supply Request Flow

```
Employee logs in
    │
    ▼
Employee navigates to "Submit Request" form
    │
    ▼
Employee fills in: Item Name, Quantity, Remarks (optional)
    │
    ▼
Employee submits the form  ──► System creates SupplyRequest (status = PENDING)
    │
    ▼
Employee can view "My Requests" page ──► Shows all own requests with statuses
```

### 3.3 Workflow: Admin Approval/Rejection Flow

```
Admin logs in
    │
    ▼
Admin navigates to "Pending Requests" dashboard
    │
    ▼
Admin reviews a request
    │
    ├── APPROVE path:
    │       │
    │       ▼
    │   System checks: InventoryItem.quantity >= request.quantity?
    │       │
    │       ├── YES: InventoryItem.quantity -= request.quantity
    │       │        Request.status = APPROVED
    │       │        Request.processedBy = admin
    │       │
    │       └── NO:  Return error "Insufficient stock"
    │                (Admin may then reject instead)
    │
    └── REJECT path:
            │
            ▼
        Admin provides optional rejection reason
            │
            ▼
        Request.status = REJECTED
        Request.rejectionReason = reason
        Request.processedBy = admin
```

### 3.4 Workflow: Inventory View

```
Admin logs in
    │
    ▼
Admin navigates to "Inventory" page
    │
    ▼
System displays all InventoryItems with:
  - Item Name, Description, Current Quantity, Reorder Level
  - Visual indicator if quantity <= reorderLevel (LOW STOCK)
```

### 3.5 High-Level State Machine — SupplyRequest

```
                        ┌─────────┐
    Employee submits →  │ PENDING │
                        └────┬────┘
                             │
                ┌────────────┴────────────┐
                │                         │
          Admin approves            Admin rejects
          (stock sufficient)        (with reason)
                │                         │
                ▼                         ▼
          ┌──────────┐            ┌──────────┐
          │ APPROVED │            │ REJECTED │
          └──────────┘            └──────────┘
           (terminal)              (terminal)
```

---

## 4. Functional Specifications

### 4.1 FS-01: User Authentication

| Property        | Detail                                                            |
|-----------------|-------------------------------------------------------------------|
| **Trigger**     | User navigates to any protected page                              |
| **Input**       | Username, Password                                                |
| **Process**     | Spring Security authenticates against DB-stored BCrypt hash       |
| **Output**      | HTTP session with ROLE_ADMIN or ROLE_EMPLOYEE authority            |
| **Redirect**    | Admin → `/admin/dashboard`, Employee → `/employee/dashboard`      |
| **Error**       | Invalid credentials → redirect to `/login?error`                  |

### 4.2 FS-02: Submit Supply Request

| Property        | Detail                                                                       |
|-----------------|------------------------------------------------------------------------------|
| **Actor**       | Employee                                                                     |
| **Trigger**     | Employee submits the supply request form                                     |
| **Input**       | itemName (String, required), quantity (Integer > 0, required), remarks (String, optional) |
| **Validation**  | itemName must not be blank; quantity must be ≥ 1                             |
| **Process**     | Create SupplyRequest with status=PENDING, employee=currentUser, timestamps   |
| **Output**      | 201 Created with the created SupplyRequest                                   |
| **Error Cases** | 400 Bad Request if validation fails; 401 if not authenticated                |

### 4.3 FS-03: View Inventory

| Property        | Detail                                                              |
|-----------------|---------------------------------------------------------------------|
| **Actor**       | Admin                                                               |
| **Trigger**     | Admin navigates to inventory page                                   |
| **Input**       | None (optional: search/filter query parameters)                     |
| **Process**     | Retrieve all InventoryItems ordered by itemName                     |
| **Output**      | List of InventoryItem objects with all attributes                   |
| **Access**      | ADMIN only — 403 Forbidden for EMPLOYEE role                       |

### 4.4 FS-04: Approve Supply Request

| Property        | Detail                                                                              |
|-----------------|-------------------------------------------------------------------------------------|
| **Actor**       | Admin                                                                               |
| **Trigger**     | Admin clicks "Approve" on a PENDING request                                         |
| **Input**       | Request ID (path variable)                                                          |
| **Validation**  | Request must exist; Request.status must be PENDING                                  |
| **Process**     | 1. Find matching InventoryItem by itemName                                          |
|                 | 2. Check: inventoryItem.quantity >= request.quantity                                 |
|                 | 3. If sufficient: deduct stock, set status=APPROVED, set processedBy=admin          |
|                 | 4. If insufficient: return 409 Conflict with message                                |
| **Output**      | 200 OK with updated SupplyRequest                                                  |
| **Error Cases** | 404 if request not found; 400 if not PENDING; 409 if insufficient stock; 403 if not admin |

### 4.5 FS-05: Reject Supply Request

| Property        | Detail                                                                       |
|-----------------|------------------------------------------------------------------------------|
| **Actor**       | Admin                                                                        |
| **Trigger**     | Admin clicks "Reject" on a PENDING request                                   |
| **Input**       | Request ID (path variable), rejectionReason (String, optional, in body)       |
| **Validation**  | Request must exist; Request.status must be PENDING                           |
| **Process**     | Set status=REJECTED, rejectionReason=reason, processedBy=admin               |
| **Output**      | 200 OK with updated SupplyRequest                                           |
| **Error Cases** | 404 if request not found; 400 if not PENDING; 403 if not admin              |

### 4.6 FS-06: View Requests (Employee)

| Property        | Detail                                                              |
|-----------------|---------------------------------------------------------------------|
| **Actor**       | Employee                                                            |
| **Trigger**     | Employee navigates to "My Requests" page                            |
| **Input**       | Optional: status filter query parameter                             |
| **Process**     | Retrieve all SupplyRequests where employee = currentUser             |
| **Output**      | List of SupplyRequest objects (most recent first)                   |

### 4.7 FS-07: View All Requests (Admin)

| Property        | Detail                                                              |
|-----------------|---------------------------------------------------------------------|
| **Actor**       | Admin                                                               |
| **Trigger**     | Admin navigates to requests management page                         |
| **Input**       | Optional: status filter query parameter                             |
| **Process**     | Retrieve all SupplyRequests (optionally filtered by status)         |
| **Output**      | List of SupplyRequest objects with employee info (most recent first)|

### 4.8 FS-08: Request History

| Property        | Detail                                                              |
|-----------------|---------------------------------------------------------------------|
| **Actor**       | Admin or Employee                                                   |
| **Trigger**     | User navigates to "Request History" page                            |
| **Input**       | Optional: status filter                                             |
| **Process**     | Admin sees all requests; Employee sees only own requests            |
| **Output**      | List of all requests with full status, timestamps, processedBy info |

---

## 5. Use Cases

### UC-01: Employee Submits Supply Request

| Field            | Detail                                                          |
|------------------|-----------------------------------------------------------------|
| **Actor**        | Employee                                                        |
| **Preconditions**| Employee is authenticated and logged in                         |
| **Main Flow**    | 1. Employee navigates to "New Request" page                     |
|                  | 2. Employee fills in Item Name, Quantity, and optional Remarks  |
|                  | 3. Employee clicks "Submit"                                     |
|                  | 4. System validates input                                       |
|                  | 5. System creates SupplyRequest (status=PENDING)                |
|                  | 6. System displays success message and redirects to "My Requests" |
| **Alt Flow A**   | 4a. Validation fails → System displays error messages on form   |
| **Postconditions** | New PENDING SupplyRequest exists in the database              |

### UC-02: Employee Views Own Requests

| Field            | Detail                                                          |
|------------------|-----------------------------------------------------------------|
| **Actor**        | Employee                                                        |
| **Preconditions**| Employee is authenticated                                       |
| **Main Flow**    | 1. Employee navigates to "My Requests" page                     |
|                  | 2. System retrieves all requests for this employee              |
|                  | 3. System displays requests in a table (newest first)           |
|                  | 4. Each row shows: Item Name, Qty, Status, Date, Rejection Reason (if any) |
| **Alt Flow A**   | 2a. No requests found → Display "No requests yet" message      |
| **Postconditions** | None (read-only operation)                                    |

### UC-03: Admin Views Inventory

| Field            | Detail                                                          |
|------------------|-----------------------------------------------------------------|
| **Actor**        | Admin                                                           |
| **Preconditions**| Admin is authenticated                                          |
| **Main Flow**    | 1. Admin navigates to "Inventory" page                          |
|                  | 2. System retrieves all inventory items                         |
|                  | 3. System displays items in a table                             |
|                  | 4. Items at or below reorder level are highlighted              |
| **Postconditions** | None (read-only operation)                                    |

### UC-04: Admin Approves Supply Request

| Field            | Detail                                                              |
|------------------|---------------------------------------------------------------------|
| **Actor**        | Admin                                                               |
| **Preconditions**| Admin is authenticated; Request status is PENDING                   |
| **Main Flow**    | 1. Admin navigates to "Pending Requests" page                       |
|                  | 2. System displays all PENDING requests                             |
|                  | 3. Admin clicks "Approve" on a specific request                     |
|                  | 4. System locates the matching InventoryItem by itemName            |
|                  | 5. System verifies sufficient stock (quantity >= requested)         |
|                  | 6. System deducts requested quantity from inventory                 |
|                  | 7. System sets request status=APPROVED, processedBy=currentAdmin    |
|                  | 8. System displays success message                                  |
| **Alt Flow A**   | 4a. No matching inventory item → System displays "Item not found in inventory" error |
| **Alt Flow B**   | 5a. Insufficient stock → System displays "Insufficient stock (available: X)" error    |
| **Postconditions** | Request status=APPROVED; Inventory quantity reduced                |

### UC-05: Admin Rejects Supply Request

| Field            | Detail                                                              |
|------------------|---------------------------------------------------------------------|
| **Actor**        | Admin                                                               |
| **Preconditions**| Admin is authenticated; Request status is PENDING                   |
| **Main Flow**    | 1. Admin navigates to "Pending Requests" page                       |
|                  | 2. Admin clicks "Reject" on a specific request                      |
|                  | 3. System shows a dialog/form to enter optional rejection reason    |
|                  | 4. Admin enters reason (or leaves blank) and confirms               |
|                  | 5. System sets status=REJECTED, rejectionReason, processedBy=admin  |
|                  | 6. System displays success message                                  |
| **Postconditions** | Request status=REJECTED; Inventory unchanged                       |

---

## 6. ER Diagram

```mermaid
erDiagram
    USER {
        Long id PK "Auto-generated"
        String username "UNIQUE, NOT NULL"
        String password "BCrypt hash, NOT NULL"
        Role role "ADMIN or EMPLOYEE"
        String fullName "NOT NULL"
        String email "UNIQUE, NOT NULL"
        LocalDateTime createdAt "Auto-set"
    }

    INVENTORY_ITEM {
        Long id PK "Auto-generated"
        String itemName "UNIQUE, NOT NULL"
        String description "NULLABLE"
        Integer quantity "NOT NULL, >= 0"
        Integer reorderLevel "NOT NULL, default 10"
        LocalDateTime createdAt "Auto-set"
        LocalDateTime updatedAt "Auto-set"
    }

    SUPPLY_REQUEST {
        Long id PK "Auto-generated"
        String itemName "NOT NULL"
        Integer quantity "NOT NULL, > 0"
        String remarks "NULLABLE"
        RequestStatus status "PENDING, APPROVED, REJECTED"
        String rejectionReason "NULLABLE"
        LocalDateTime createdAt "Auto-set"
        LocalDateTime updatedAt "Auto-set"
    }

    USER ||--o{ SUPPLY_REQUEST : "submits (employee)"
    USER ||--o{ SUPPLY_REQUEST : "processes (admin)"
    INVENTORY_ITEM ||--o{ SUPPLY_REQUEST : "referenced by itemName"
```

### Relationship Details

| Relationship               | Cardinality | FK Column          | Description                            |
|----------------------------|-------------|--------------------|----------------------------------------|
| User → SupplyRequest       | 1 : N       | supply_request.employee_id    | One employee submits many requests    |
| User → SupplyRequest       | 1 : N       | supply_request.processed_by_id | One admin processes many requests    |
| InventoryItem ↔ SupplyRequest | Logical  | Matched by itemName | Item name links request to inventory  |

### Database Table Definitions

**Table: `users`**
```sql
CREATE TABLE users (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    role        VARCHAR(20)  NOT NULL,
    full_name   VARCHAR(100) NOT NULL,
    email       VARCHAR(100) NOT NULL UNIQUE,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

**Table: `inventory_items`**
```sql
CREATE TABLE inventory_items (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    item_name     VARCHAR(100) NOT NULL UNIQUE,
    description   VARCHAR(500),
    quantity      INT          NOT NULL DEFAULT 0,
    reorder_level INT          NOT NULL DEFAULT 10,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

**Table: `supply_requests`**
```sql
CREATE TABLE supply_requests (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id       BIGINT       NOT NULL,
    item_name         VARCHAR(100) NOT NULL,
    quantity          INT          NOT NULL,
    remarks           VARCHAR(500),
    status            VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
    rejection_reason  VARCHAR(500),
    processed_by_id   BIGINT,
    created_at        TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (employee_id)     REFERENCES users(id),
    FOREIGN KEY (processed_by_id) REFERENCES users(id)
);
```

---

## 7. Sequence Diagrams

### 7.1 Employee Submits Supply Request

```mermaid
sequenceDiagram
    actor Employee
    participant Browser
    participant AuthController
    participant SecurityFilter
    participant RequestController
    participant RequestService
    participant RequestRepository
    participant DB

    Employee->>Browser: Navigate to /login
    Browser->>AuthController: GET /login
    AuthController-->>Browser: Login page (Thymeleaf)
    Employee->>Browser: Enter credentials & submit
    Browser->>SecurityFilter: POST /login (username, password)
    SecurityFilter->>DB: Validate credentials (BCrypt)
    DB-->>SecurityFilter: User found, role=EMPLOYEE
    SecurityFilter-->>Browser: 302 Redirect → /employee/dashboard

    Employee->>Browser: Navigate to /employee/requests/new
    Browser->>RequestController: GET /employee/requests/new
    RequestController-->>Browser: Supply request form

    Employee->>Browser: Fill form & submit
    Browser->>RequestController: POST /api/requests {itemName, quantity, remarks}
    RequestController->>RequestService: createRequest(dto, currentUser)
    RequestService->>RequestService: Validate input
    RequestService->>RequestRepository: save(supplyRequest)
    RequestRepository->>DB: INSERT INTO supply_requests
    DB-->>RequestRepository: Saved entity (id=1, status=PENDING)
    RequestRepository-->>RequestService: SupplyRequest
    RequestService-->>RequestController: SupplyRequest
    RequestController-->>Browser: 201 Created / Redirect to My Requests
```

### 7.2 Admin Approves Request (Inventory Updated)

```mermaid
sequenceDiagram
    actor Admin
    participant Browser
    participant RequestController
    participant RequestService
    participant InventoryService
    participant RequestRepository
    participant InventoryRepository
    participant DB

    Admin->>Browser: Navigate to /admin/requests
    Browser->>RequestController: GET /api/requests?status=PENDING
    RequestController->>RequestService: getAllRequests(status=PENDING)
    RequestService->>RequestRepository: findByStatus(PENDING)
    RequestRepository->>DB: SELECT * FROM supply_requests WHERE status='PENDING'
    DB-->>RequestRepository: List of pending requests
    RequestRepository-->>RequestService: List<SupplyRequest>
    RequestService-->>RequestController: List<SupplyRequest>
    RequestController-->>Browser: Pending requests page

    Admin->>Browser: Click "Approve" on request #1
    Browser->>RequestController: PUT /api/requests/1/approve
    RequestController->>RequestService: approveRequest(1, adminUser)
    RequestService->>RequestRepository: findById(1)
    RequestRepository->>DB: SELECT * FROM supply_requests WHERE id=1
    DB-->>RequestRepository: SupplyRequest (status=PENDING, itemName="Pens", qty=50)
    RequestRepository-->>RequestService: SupplyRequest

    RequestService->>RequestService: Validate status == PENDING

    RequestService->>InventoryService: deductStock("Pens", 50)
    InventoryService->>InventoryRepository: findByItemName("Pens")
    InventoryRepository->>DB: SELECT * FROM inventory_items WHERE item_name='Pens'
    DB-->>InventoryRepository: InventoryItem (quantity=200)
    InventoryRepository-->>InventoryService: InventoryItem

    InventoryService->>InventoryService: Validate: 200 >= 50 ✓
    InventoryService->>InventoryService: newQuantity = 200 - 50 = 150
    InventoryService->>InventoryRepository: save(item{quantity=150})
    InventoryRepository->>DB: UPDATE inventory_items SET quantity=150
    DB-->>InventoryRepository: Updated
    InventoryRepository-->>InventoryService: InventoryItem (updated)
    InventoryService-->>RequestService: Success

    RequestService->>RequestService: Set status=APPROVED, processedBy=admin
    RequestService->>RequestRepository: save(request)
    RequestRepository->>DB: UPDATE supply_requests SET status='APPROVED'
    DB-->>RequestRepository: Updated
    RequestRepository-->>RequestService: SupplyRequest (APPROVED)
    RequestService-->>RequestController: SupplyRequest
    RequestController-->>Browser: 200 OK / Success message
```

### 7.3 Admin Rejects Request

```mermaid
sequenceDiagram
    actor Admin
    participant Browser
    participant RequestController
    participant RequestService
    participant RequestRepository
    participant DB

    Admin->>Browser: Click "Reject" on request #2
    Browser->>RequestController: PUT /api/requests/2/reject {rejectionReason: "Budget exceeded"}
    RequestController->>RequestService: rejectRequest(2, "Budget exceeded", adminUser)
    RequestService->>RequestRepository: findById(2)
    RequestRepository->>DB: SELECT * FROM supply_requests WHERE id=2
    DB-->>RequestRepository: SupplyRequest (status=PENDING)
    RequestRepository-->>RequestService: SupplyRequest

    RequestService->>RequestService: Validate status == PENDING
    RequestService->>RequestService: Set status=REJECTED
    RequestService->>RequestService: Set rejectionReason="Budget exceeded"
    RequestService->>RequestService: Set processedBy=admin

    RequestService->>RequestRepository: save(request)
    RequestRepository->>DB: UPDATE supply_requests SET status='REJECTED', rejection_reason='Budget exceeded'
    DB-->>RequestRepository: Updated
    RequestRepository-->>RequestService: SupplyRequest (REJECTED)
    RequestService-->>RequestController: SupplyRequest
    RequestController-->>Browser: 200 OK / Success message
```

---

## 8. API Contract Summary

> Full API contract is in the separate `api-contract.md` file.

### Endpoint Overview

| Method | Path                          | Role(s)         | Description                      |
|--------|-------------------------------|-----------------|----------------------------------|
| POST   | `/api/auth/login`             | PUBLIC          | Authenticate user                |
| POST   | `/api/auth/logout`            | AUTHENTICATED   | End session                      |
| GET    | `/api/inventory`              | ADMIN           | List all inventory items         |
| GET    | `/api/inventory/{id}`         | ADMIN           | Get single inventory item        |
| POST   | `/api/requests`               | EMPLOYEE        | Submit a new supply request      |
| GET    | `/api/requests`               | ADMIN, EMPLOYEE | List requests (scoped by role)   |
| GET    | `/api/requests/{id}`          | ADMIN, EMPLOYEE | Get single request details       |
| PUT    | `/api/requests/{id}/approve`  | ADMIN           | Approve a pending request        |
| PUT    | `/api/requests/{id}/reject`   | ADMIN           | Reject a pending request         |
| GET    | `/api/requests/history`       | ADMIN, EMPLOYEE | Full history with status filter  |

### Thymeleaf Page Routes (Controller returning views)

| Method | Path                       | Role(s)  | View Template               |
|--------|----------------------------|----------|------------------------------|
| GET    | `/login`                   | PUBLIC   | `login.html`                 |
| GET    | `/admin/dashboard`         | ADMIN    | `admin/dashboard.html`       |
| GET    | `/admin/inventory`         | ADMIN    | `admin/inventory.html`       |
| GET    | `/admin/requests`          | ADMIN    | `admin/requests.html`        |
| GET    | `/employee/dashboard`      | EMPLOYEE | `employee/dashboard.html`    |
| GET    | `/employee/requests`       | EMPLOYEE | `employee/requests.html`     |
| GET    | `/employee/requests/new`   | EMPLOYEE | `employee/request-form.html` |

---

## 9. Class / Component Diagram

### 9.1 Package Structure

```
com.officesupply
├── OfficeSupplyApplication.java              # @SpringBootApplication main class
│
├── config/
│   ├── SecurityConfig.java                   # Spring Security configuration
│   └── DataInitializer.java                  # CommandLineRunner to seed data
│
├── model/
│   ├── entity/
│   │   ├── User.java                         # @Entity
│   │   ├── InventoryItem.java                # @Entity
│   │   └── SupplyRequest.java                # @Entity
│   ├── enums/
│   │   ├── Role.java                         # ROLE_ADMIN, ROLE_EMPLOYEE
│   │   └── RequestStatus.java                # PENDING, APPROVED, REJECTED
│   └── dto/
│       ├── SupplyRequestCreateDTO.java       # Input DTO for creating request
│       ├── SupplyRequestResponseDTO.java     # Output DTO for request details
│       ├── RejectRequestDTO.java             # Input DTO with rejectionReason
│       ├── InventoryItemResponseDTO.java     # Output DTO for inventory
│       └── LoginRequestDTO.java              # Input DTO for login
│
├── repository/
│   ├── UserRepository.java                   # JpaRepository<User, Long>
│   ├── InventoryItemRepository.java          # JpaRepository<InventoryItem, Long>
│   └── SupplyRequestRepository.java          # JpaRepository<SupplyRequest, Long>
│
├── service/
│   ├── UserService.java                      # Interface
│   ├── UserServiceImpl.java                  # User lookup, CustomUserDetailsService
│   ├── InventoryService.java                 # Interface
│   ├── InventoryServiceImpl.java             # Stock management
│   ├── SupplyRequestService.java             # Interface
│   └── SupplyRequestServiceImpl.java         # Request lifecycle
│
├── controller/
│   ├── api/
│   │   ├── AuthApiController.java            # /api/auth/**
│   │   ├── InventoryApiController.java       # /api/inventory/**
│   │   └── SupplyRequestApiController.java   # /api/requests/**
│   └── web/
│       ├── LoginController.java              # /login
│       ├── AdminWebController.java           # /admin/**
│       └── EmployeeWebController.java        # /employee/**
│
├── exception/
│   ├── ResourceNotFoundException.java        # 404 responses
│   ├── InsufficientStockException.java       # 409 responses
│   ├── InvalidRequestStateException.java     # 400 responses
│   └── GlobalExceptionHandler.java           # @ControllerAdvice
│
└── mapper/
    ├── SupplyRequestMapper.java              # Entity ↔ DTO mapping
    └── InventoryItemMapper.java              # Entity ↔ DTO mapping
```

### 9.2 Component Diagram (ASCII)

```
┌─────────────────────────────────────────────────────────────────────┐
│                        PRESENTATION LAYER                            │
│                                                                      │
│  ┌──────────────────┐  ┌────────────────────┐  ┌─────────────────┐  │
│  │  Thymeleaf Views  │  │  API Controllers   │  │  Web Controllers│  │
│  │  (HTML templates) │◄─│  (REST JSON)       │  │  (View returns) │  │
│  └──────────────────┘  └────────┬───────────┘  └───────┬─────────┘  │
│                                  │                       │            │
├──────────────────────────────────┼───────────────────────┼────────────┤
│                        SERVICE LAYER                     │            │
│                                  │                       │            │
│  ┌──────────────┐  ┌────────────┴───────┐  ┌───────────┴────────┐   │
│  │ UserService   │  │ SupplyRequest     │  │ InventoryService    │   │
│  │              │  │ Service            │──│                     │   │
│  └──────┬───────┘  └────────┬───────────┘  └──────────┬──────────┘   │
│         │                   │                          │              │
├─────────┼───────────────────┼──────────────────────────┼──────────────┤
│                      REPOSITORY LAYER                                 │
│         │                   │                          │              │
│  ┌──────┴───────┐  ┌───────┴──────────┐  ┌───────────┴──────────┐   │
│  │ UserRepo     │  │ SupplyRequest   │  │ InventoryItemRepo    │   │
│  │              │  │ Repo            │  │                      │   │
│  └──────┬───────┘  └───────┬──────────┘  └───────────┬──────────┘   │
│         │                   │                          │              │
├─────────┼───────────────────┼──────────────────────────┼──────────────┤
│                      PERSISTENCE LAYER                                │
│         │                   │                          │              │
│  ┌──────┴───────────────────┴──────────────────────────┴──────────┐   │
│  │                    H2 In-Memory Database                        │   │
│  │  ┌─────────┐  ┌──────────────────┐  ┌────────────────────┐    │   │
│  │  │  users  │  │ supply_requests  │  │ inventory_items    │    │   │
│  │  └─────────┘  └──────────────────┘  └────────────────────┘    │   │
│  └────────────────────────────────────────────────────────────────┘   │
└──────────────────────────────────────────────────────────────────────┘
```

### 9.3 Class Diagram (Key Classes)

```mermaid
classDiagram
    class User {
        -Long id
        -String username
        -String password
        -Role role
        -String fullName
        -String email
        -LocalDateTime createdAt
        +getId() Long
        +getUsername() String
        +getRole() Role
    }

    class InventoryItem {
        -Long id
        -String itemName
        -String description
        -Integer quantity
        -Integer reorderLevel
        -LocalDateTime createdAt
        -LocalDateTime updatedAt
        +isLowStock() boolean
        +deductStock(int qty) void
    }

    class SupplyRequest {
        -Long id
        -User employee
        -String itemName
        -Integer quantity
        -String remarks
        -RequestStatus status
        -String rejectionReason
        -User processedBy
        -LocalDateTime createdAt
        -LocalDateTime updatedAt
        +approve(User admin) void
        +reject(User admin, String reason) void
    }

    class Role {
        <<enumeration>>
        ROLE_ADMIN
        ROLE_EMPLOYEE
    }

    class RequestStatus {
        <<enumeration>>
        PENDING
        APPROVED
        REJECTED
    }

    class UserRepository {
        <<interface>>
        +findByUsername(String) Optional~User~
        +existsByUsername(String) boolean
    }

    class InventoryItemRepository {
        <<interface>>
        +findByItemName(String) Optional~InventoryItem~
        +findByQuantityLessThanEqual(int) List~InventoryItem~
    }

    class SupplyRequestRepository {
        <<interface>>
        +findByEmployee(User) List~SupplyRequest~
        +findByStatus(RequestStatus) List~SupplyRequest~
        +findByEmployeeAndStatus(User, RequestStatus) List~SupplyRequest~
        +findAllByOrderByCreatedAtDesc() List~SupplyRequest~
    }

    class SupplyRequestService {
        <<interface>>
        +createRequest(SupplyRequestCreateDTO, User) SupplyRequest
        +approveRequest(Long, User) SupplyRequest
        +rejectRequest(Long, String, User) SupplyRequest
        +getRequestsByEmployee(User) List~SupplyRequest~
        +getAllRequests(RequestStatus) List~SupplyRequest~
        +getRequestById(Long) SupplyRequest
    }

    class InventoryService {
        <<interface>>
        +getAllItems() List~InventoryItem~
        +getItemByName(String) InventoryItem
        +deductStock(String, int) InventoryItem
    }

    class SupplyRequestServiceImpl {
        -SupplyRequestRepository requestRepo
        -InventoryService inventoryService
        +createRequest(...) SupplyRequest
        +approveRequest(...) SupplyRequest
        +rejectRequest(...) SupplyRequest
    }

    class InventoryServiceImpl {
        -InventoryItemRepository inventoryRepo
        +getAllItems() List~InventoryItem~
        +deductStock(String, int) InventoryItem
    }

    User "1" --> "*" SupplyRequest : submits
    User "1" --> "*" SupplyRequest : processes
    User --> Role
    SupplyRequest --> RequestStatus

    SupplyRequestServiceImpl ..|> SupplyRequestService
    InventoryServiceImpl ..|> InventoryService

    SupplyRequestServiceImpl --> SupplyRequestRepository
    SupplyRequestServiceImpl --> InventoryService
    InventoryServiceImpl --> InventoryItemRepository

    UserRepository --> User
    InventoryItemRepository --> InventoryItem
    SupplyRequestRepository --> SupplyRequest
```

---

## 10. Architecture & Scalability Notes

### 10.1 Architecture Decisions

| Decision                          | Rationale                                                             |
|-----------------------------------|-----------------------------------------------------------------------|
| Monolithic deployment             | Simple application; no need for microservices overhead                 |
| Layered architecture              | Clean separation: Controller → Service → Repository                   |
| Service interfaces                | Enables mocking for unit tests; follows Dependency Inversion Principle |
| DTOs for API layer                | Decouple internal entity structure from API responses                  |
| Enum for Role and Status          | Type-safe, prevents invalid values at compile time                    |
| H2 in-memory database             | Zero-config setup for development/demo; easy switch to MySQL/PostgreSQL later |
| BCrypt password hashing           | Industry standard; Spring Security default                            |
| Session-based authentication      | Simplest model for server-rendered Thymeleaf app                      |
| Transactional service methods     | @Transactional on approve/reject ensures atomicity of stock update + status change |
| itemName as logical link          | SupplyRequest references inventory by itemName rather than FK for flexibility |

### 10.2 SOLID Principles Compliance

| Principle                 | Application                                                                 |
|---------------------------|-----------------------------------------------------------------------------|
| **Single Responsibility** | Each service handles one domain: UserService, InventoryService, SupplyRequestService |
| **Open/Closed**           | Service interfaces allow new implementations without modifying existing code |
| **Liskov Substitution**   | ServiceImpl classes are interchangeable with their interfaces               |
| **Interface Segregation** | Separate service interfaces per domain; no "God service"                    |
| **Dependency Inversion**  | Controllers depend on service interfaces, not implementations               |

### 10.3 Security Design

```
Spring Security Filter Chain:
    │
    ├── /login, /css/**, /js/**      → permitAll()
    ├── /api/auth/**                  → permitAll()
    ├── /admin/**, /api/inventory/**  → hasRole('ADMIN')
    ├── /employee/**                  → hasRole('EMPLOYEE')
    ├── /api/requests/**/approve      → hasRole('ADMIN')
    ├── /api/requests/**/reject       → hasRole('ADMIN')
    └── /api/requests/**              → authenticated()
```

### 10.4 Transaction Boundaries

The **approve** operation is critical because it involves TWO database updates that must be atomic:

```
@Transactional
approveRequest(requestId, admin):
    1. Load SupplyRequest           ← READ
    2. Load InventoryItem           ← READ
    3. Validate stock sufficiency   ← BUSINESS LOGIC
    4. Deduct inventory stock       ← WRITE #1
    5. Update request status        ← WRITE #2
    // Both writes succeed or both rollback
```

### 10.5 Data Seeding Strategy

The application uses a `DataInitializer` (CommandLineRunner) to seed:

```
Users:
  - admin / admin123   (ROLE_ADMIN,    "System Administrator")
  - john  / john123    (ROLE_EMPLOYEE, "John Doe")
  - jane  / jane123    (ROLE_EMPLOYEE, "Jane Smith")

Inventory Items:
  - Pens          (qty: 500, reorder: 50)
  - Notebooks     (qty: 200, reorder: 30)
  - Staplers      (qty: 100, reorder: 15)
  - Printer Paper (qty: 1000, reorder: 100)
  - Sticky Notes  (qty: 300, reorder: 40)
  - Markers       (qty: 150, reorder: 20)
  - Folders       (qty: 250, reorder: 30)
  - Paper Clips   (qty: 800, reorder: 100)
```

### 10.6 Future Enhancement Paths

| Enhancement                | Effort  | Description                                             |
|----------------------------|---------|---------------------------------------------------------|
| Switch to PostgreSQL/MySQL | LOW     | Change `application.properties` + add JDBC driver       |
| Add pagination             | LOW     | Use Spring Data `Pageable` in repository methods        |
| Email notifications        | MEDIUM  | Notify employee on approve/reject via Spring Mail       |
| Inventory CRUD for Admin   | MEDIUM  | Add endpoints and UI for Admin to add/edit/delete items |
| File attachments           | MEDIUM  | Add multipart file upload to supply requests            |
| JWT authentication         | MEDIUM  | Replace session-based auth with stateless JWT tokens    |
| Audit log                  | MEDIUM  | Track all state changes with who/when/what              |
| Employee self-registration | LOW     | Add registration form and endpoint                      |
| Dashboard analytics        | HIGH    | Charts for request trends, top items, approval rates    |

### 10.7 Key Configuration (application.properties)

```properties
# Application
spring.application.name=office-supply-management
server.port=8080

# H2 Database
spring.datasource.url=jdbc:h2:mem:officesupplydb
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

# JPA
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true

# Thymeleaf
spring.thymeleaf.cache=false
spring.thymeleaf.prefix=classpath:/templates/
spring.thymeleaf.suffix=.html
```

---

*End of Design Document*
