# Office Supply Management System — Sequence Diagrams

> **Render these diagrams at:** [https://mermaid.live/](https://mermaid.live/)  
> Copy each Mermaid code block into the editor to view the rendered diagram.

---

## 1. Complete System Flow — All Major Interactions

This master diagram shows the four primary flows in one combined view.

```mermaid
sequenceDiagram
    autonumber

    actor Employee
    actor Admin
    participant Browser
    participant SpringSecurity
    participant AuthController
    participant WebController
    participant RequestAPI as SupplyRequestApiController
    participant InventoryAPI as InventoryApiController
    participant RequestService as SupplyRequestService
    participant InventoryService
    participant RequestRepo as SupplyRequestRepository
    participant InventoryRepo as InventoryItemRepository
    participant DB as H2 Database

    %% ═══════════════════════════════════════════
    %% FLOW A: Employee Login & Submit Request
    %% ═══════════════════════════════════════════

    rect rgb(232, 245, 233)
        note right of Employee: FLOW A — Employee Login & Submit Request

        Employee->>Browser: Navigate to /login
        Browser->>AuthController: GET /login
        AuthController-->>Browser: Render login.html

        Employee->>Browser: Enter username=john, password=john123
        Browser->>SpringSecurity: POST /login (form data)
        SpringSecurity->>DB: SELECT * FROM users WHERE username='john'
        DB-->>SpringSecurity: User {role=ROLE_EMPLOYEE}
        SpringSecurity->>SpringSecurity: BCrypt.matches(password, hash) ✓
        SpringSecurity-->>Browser: 302 Redirect → /employee/dashboard
        note over SpringSecurity: Session created with ROLE_EMPLOYEE

        Browser->>WebController: GET /employee/dashboard
        WebController-->>Browser: Render employee/dashboard.html

        Employee->>Browser: Click "New Request"
        Browser->>WebController: GET /employee/requests/new
        WebController-->>Browser: Render employee/request-form.html

        Employee->>Browser: Fill form: itemName="Pens", quantity=25, remarks="For new hires"
        Browser->>RequestAPI: POST /api/requests<br/>{itemName:"Pens", quantity:25, remarks:"For new hires"}

        RequestAPI->>RequestService: createRequest(dto, currentUser)
        RequestService->>RequestService: Validate: itemName not blank, quantity > 0
        RequestService->>RequestRepo: save(new SupplyRequest{status=PENDING})
        RequestRepo->>DB: INSERT INTO supply_requests(...)
        DB-->>RequestRepo: SupplyRequest {id=1, status=PENDING}
        RequestRepo-->>RequestService: Saved entity
        RequestService-->>RequestAPI: SupplyRequest
        RequestAPI-->>Browser: 201 Created {id:1, status:"PENDING"}

        note over Employee,DB: ✅ Request #1 created with status PENDING
    end

    %% ═══════════════════════════════════════════
    %% FLOW B: Admin Login & View Pending Requests
    %% ═══════════════════════════════════════════

    rect rgb(227, 242, 253)
        note right of Admin: FLOW B — Admin Login & View Pending Requests

        Admin->>Browser: Navigate to /login
        Browser->>AuthController: GET /login
        AuthController-->>Browser: Render login.html

        Admin->>Browser: Enter username=admin, password=admin123
        Browser->>SpringSecurity: POST /login (form data)
        SpringSecurity->>DB: SELECT * FROM users WHERE username='admin'
        DB-->>SpringSecurity: User {role=ROLE_ADMIN}
        SpringSecurity->>SpringSecurity: BCrypt.matches(password, hash) ✓
        SpringSecurity-->>Browser: 302 Redirect → /admin/dashboard
        note over SpringSecurity: Session created with ROLE_ADMIN

        Browser->>WebController: GET /admin/dashboard
        WebController-->>Browser: Render admin/dashboard.html

        Admin->>Browser: Click "View Pending Requests"
        Browser->>RequestAPI: GET /api/requests?status=PENDING

        RequestAPI->>RequestService: getAllRequests(status=PENDING)
        RequestService->>RequestRepo: findByStatus(PENDING)
        RequestRepo->>DB: SELECT * FROM supply_requests WHERE status='PENDING' ORDER BY created_at DESC
        DB-->>RequestRepo: [Request#1{Pens, qty=25, PENDING}]
        RequestRepo-->>RequestService: List<SupplyRequest>
        RequestService-->>RequestAPI: List<SupplyRequest>
        RequestAPI-->>Browser: 200 OK [{id:1, itemName:"Pens", quantity:25, status:"PENDING", employee:"John Doe"}]

        note over Admin,DB: ✅ Admin sees 1 pending request
    end

    %% ═══════════════════════════════════════════
    %% FLOW C: Admin Approves Request
    %% ═══════════════════════════════════════════

    rect rgb(255, 243, 224)
        note right of Admin: FLOW C — Admin Approves Request (Inventory Updated)

        Admin->>Browser: Click "Approve" on Request #1
        Browser->>RequestAPI: PUT /api/requests/1/approve

        RequestAPI->>RequestService: approveRequest(1, adminUser)

        RequestService->>RequestRepo: findById(1)
        RequestRepo->>DB: SELECT * FROM supply_requests WHERE id=1
        DB-->>RequestRepo: SupplyRequest {id=1, itemName="Pens", qty=25, status=PENDING}
        RequestRepo-->>RequestService: SupplyRequest

        RequestService->>RequestService: Validate: status == PENDING ✓

        RequestService->>InventoryService: deductStock("Pens", 25)
        InventoryService->>InventoryRepo: findByItemName("Pens")
        InventoryRepo->>DB: SELECT * FROM inventory_items WHERE item_name='Pens'
        DB-->>InventoryRepo: InventoryItem {id=1, itemName="Pens", quantity=500}
        InventoryRepo-->>InventoryService: InventoryItem

        InventoryService->>InventoryService: Validate: 500 >= 25 ✓
        InventoryService->>InventoryService: Calculate: 500 - 25 = 475

        InventoryService->>InventoryRepo: save(item{quantity=475, updatedAt=now})
        InventoryRepo->>DB: UPDATE inventory_items SET quantity=475 WHERE id=1
        DB-->>InventoryRepo: Updated ✓
        InventoryRepo-->>InventoryService: InventoryItem {quantity=475}
        InventoryService-->>RequestService: Stock deducted successfully

        RequestService->>RequestService: Set status=APPROVED, processedBy=admin, updatedAt=now
        RequestService->>RequestRepo: save(request)
        RequestRepo->>DB: UPDATE supply_requests SET status='APPROVED', processed_by_id=1 WHERE id=1
        DB-->>RequestRepo: Updated ✓
        RequestRepo-->>RequestService: SupplyRequest {status=APPROVED}
        RequestService-->>RequestAPI: SupplyRequest
        RequestAPI-->>Browser: 200 OK {id:1, status:"APPROVED", processedBy:"System Administrator"}

        note over Admin,DB: ✅ Request APPROVED | Pens inventory: 500 → 475
    end

    %% ═══════════════════════════════════════════
    %% FLOW D: Admin Rejects a Different Request
    %% ═══════════════════════════════════════════

    rect rgb(252, 228, 236)
        note right of Admin: FLOW D — Admin Rejects Request (Reason Recorded)

        note over Employee,DB: Assume: Employee previously submitted Request #2 for "Projector" qty=2

        Admin->>Browser: Click "Reject" on Request #2
        Browser->>Browser: Show rejection reason dialog
        Admin->>Browser: Enter reason: "Projectors not in standard supply catalog"
        Browser->>RequestAPI: PUT /api/requests/2/reject<br/>{rejectionReason: "Projectors not in standard supply catalog"}

        RequestAPI->>RequestService: rejectRequest(2, "Projectors not in standard supply catalog", adminUser)

        RequestService->>RequestRepo: findById(2)
        RequestRepo->>DB: SELECT * FROM supply_requests WHERE id=2
        DB-->>RequestRepo: SupplyRequest {id=2, itemName="Projector", qty=2, status=PENDING}
        RequestRepo-->>RequestService: SupplyRequest

        RequestService->>RequestService: Validate: status == PENDING ✓
        RequestService->>RequestService: Set status=REJECTED
        RequestService->>RequestService: Set rejectionReason="Projectors not in standard supply catalog"
        RequestService->>RequestService: Set processedBy=admin, updatedAt=now

        RequestService->>RequestRepo: save(request)
        RequestRepo->>DB: UPDATE supply_requests SET status='REJECTED',<br/>rejection_reason='Projectors not in standard supply catalog',<br/>processed_by_id=1 WHERE id=2
        DB-->>RequestRepo: Updated ✓
        RequestRepo-->>RequestService: SupplyRequest {status=REJECTED}
        RequestService-->>RequestAPI: SupplyRequest
        RequestAPI-->>Browser: 200 OK {id:2, status:"REJECTED", rejectionReason:"Projectors not in standard supply catalog"}

        note over Admin,DB: ✅ Request REJECTED | Inventory unchanged | Reason recorded
    end
```

---

## 2. Flow A — Employee Login & Submit Supply Request (Isolated)

```mermaid
sequenceDiagram
    autonumber
    actor Employee
    participant Browser
    participant SpringSecurity
    participant AuthController
    participant WebController
    participant RequestAPI as SupplyRequestApiController
    participant RequestService as SupplyRequestService
    participant RequestRepo as SupplyRequestRepository
    participant DB as H2 Database

    Employee->>Browser: Navigate to /login
    Browser->>AuthController: GET /login
    AuthController-->>Browser: Render login.html (Thymeleaf)

    Employee->>Browser: Enter credentials (john / john123)
    Browser->>SpringSecurity: POST /login {username, password}
    SpringSecurity->>DB: Load user by username
    DB-->>SpringSecurity: User {id:2, role:ROLE_EMPLOYEE, passwordHash}
    SpringSecurity->>SpringSecurity: BCrypt verify → ✓ Match
    SpringSecurity-->>Browser: Set-Cookie: JSESSIONID<br/>302 Redirect → /employee/dashboard

    Browser->>WebController: GET /employee/dashboard
    WebController-->>Browser: Render employee/dashboard.html

    Employee->>Browser: Click "New Request"
    Browser->>WebController: GET /employee/requests/new
    WebController-->>Browser: Render employee/request-form.html

    Employee->>Browser: Fill form<br/>Item: "Notebooks", Qty: 10, Remarks: "Team meeting prep"
    Browser->>RequestAPI: POST /api/requests<br/>Content-Type: application/json<br/>{itemName:"Notebooks", quantity:10, remarks:"Team meeting prep"}

    RequestAPI->>RequestAPI: Extract currentUser from SecurityContext
    RequestAPI->>RequestService: createRequest(dto, employee)

    alt Validation Fails
        RequestService-->>RequestAPI: throw ValidationException
        RequestAPI-->>Browser: 400 Bad Request {errors: [...]}
    else Validation Passes
        RequestService->>RequestRepo: save(SupplyRequest{employee, itemName, qty, remarks, status=PENDING})
        RequestRepo->>DB: INSERT INTO supply_requests VALUES (...)
        DB-->>RequestRepo: Generated id=1
        RequestRepo-->>RequestService: SupplyRequest {id:1, status:PENDING}
        RequestService-->>RequestAPI: SupplyRequest
        RequestAPI-->>Browser: 201 Created<br/>{id:1, itemName:"Notebooks", quantity:10, status:"PENDING", createdAt:"..."}
    end

    Note over Employee,DB: Employee can now view this request on "My Requests" page
```

---

## 3. Flow B — Admin Login & View Pending Requests (Isolated)

```mermaid
sequenceDiagram
    autonumber
    actor Admin
    participant Browser
    participant SpringSecurity
    participant AuthController
    participant WebController
    participant RequestAPI as SupplyRequestApiController
    participant RequestService as SupplyRequestService
    participant RequestRepo as SupplyRequestRepository
    participant DB as H2 Database

    Admin->>Browser: Navigate to /login
    Browser->>AuthController: GET /login
    AuthController-->>Browser: Render login.html

    Admin->>Browser: Enter credentials (admin / admin123)
    Browser->>SpringSecurity: POST /login {username, password}
    SpringSecurity->>DB: Load user by username
    DB-->>SpringSecurity: User {id:1, role:ROLE_ADMIN, passwordHash}
    SpringSecurity->>SpringSecurity: BCrypt verify → ✓ Match
    SpringSecurity-->>Browser: Set-Cookie: JSESSIONID<br/>302 Redirect → /admin/dashboard

    Browser->>WebController: GET /admin/dashboard
    WebController-->>Browser: Render admin/dashboard.html<br/>(shows summary: pending count, inventory alerts)

    Admin->>Browser: Click "Pending Requests"
    Browser->>RequestAPI: GET /api/requests?status=PENDING

    RequestAPI->>RequestAPI: Verify role = ROLE_ADMIN
    RequestAPI->>RequestService: getAllRequests(PENDING)
    RequestService->>RequestRepo: findByStatus(RequestStatus.PENDING)
    RequestRepo->>DB: SELECT sr.*, u.full_name<br/>FROM supply_requests sr<br/>JOIN users u ON sr.employee_id = u.id<br/>WHERE sr.status = 'PENDING'<br/>ORDER BY sr.created_at DESC
    DB-->>RequestRepo: ResultSet [Request#1, Request#2, ...]

    RequestRepo-->>RequestService: List<SupplyRequest>
    RequestService-->>RequestAPI: List<SupplyRequest>
    RequestAPI-->>Browser: 200 OK<br/>[{id:1, employee:"John Doe", itemName:"Notebooks", qty:10, status:"PENDING", createdAt:"..."}, ...]

    Note over Admin,DB: Admin now sees all pending requests and can Approve or Reject each one
```

---

## 4. Flow C — Admin Approves Request (with Inventory Update)

```mermaid
sequenceDiagram
    autonumber
    actor Admin
    participant Browser
    participant RequestAPI as SupplyRequestApiController
    participant RequestService as SupplyRequestService
    participant InventoryService
    participant RequestRepo as SupplyRequestRepository
    participant InventoryRepo as InventoryItemRepository
    participant DB as H2 Database

    Admin->>Browser: Click "Approve" on Request #1 (Notebooks, qty=10)
    Browser->>RequestAPI: PUT /api/requests/1/approve

    RequestAPI->>RequestAPI: Verify role = ROLE_ADMIN
    RequestAPI->>RequestAPI: Extract adminUser from SecurityContext
    RequestAPI->>RequestService: approveRequest(requestId=1, admin=adminUser)

    Note over RequestService,DB: BEGIN TRANSACTION (@Transactional)

    RequestService->>RequestRepo: findById(1)
    RequestRepo->>DB: SELECT * FROM supply_requests WHERE id = 1
    DB-->>RequestRepo: SupplyRequest {id:1, itemName:"Notebooks", qty:10, status:PENDING}
    RequestRepo-->>RequestService: SupplyRequest

    RequestService->>RequestService: Assert status == PENDING ✓

    RequestService->>InventoryService: deductStock("Notebooks", 10)
    InventoryService->>InventoryRepo: findByItemName("Notebooks")
    InventoryRepo->>DB: SELECT * FROM inventory_items WHERE item_name = 'Notebooks'
    DB-->>InventoryRepo: InventoryItem {id:2, quantity:200, reorderLevel:30}
    InventoryRepo-->>InventoryService: InventoryItem

    alt Insufficient Stock
        InventoryService-->>RequestService: throw InsufficientStockException("Available: 200, Requested: 10")
        RequestService-->>RequestAPI: propagate exception
        RequestAPI-->>Browser: 409 Conflict {error: "Insufficient stock", available: 200, requested: 10}
        Note over RequestService,DB: ROLLBACK TRANSACTION
    else Sufficient Stock (200 >= 10)
        InventoryService->>InventoryService: newQuantity = 200 - 10 = 190
        InventoryService->>InventoryRepo: save(item{quantity=190, updatedAt=now})
        InventoryRepo->>DB: UPDATE inventory_items SET quantity=190, updated_at=NOW() WHERE id=2
        DB-->>InventoryRepo: Updated ✓
        InventoryRepo-->>InventoryService: InventoryItem {quantity:190}
        InventoryService-->>RequestService: Stock deduction successful

        RequestService->>RequestService: request.setStatus(APPROVED)
        RequestService->>RequestService: request.setProcessedBy(admin)
        RequestService->>RequestService: request.setUpdatedAt(now)

        RequestService->>RequestRepo: save(request)
        RequestRepo->>DB: UPDATE supply_requests SET status='APPROVED', processed_by_id=1, updated_at=NOW() WHERE id=1
        DB-->>RequestRepo: Updated ✓
        RequestRepo-->>RequestService: SupplyRequest {status:APPROVED}

        Note over RequestService,DB: COMMIT TRANSACTION

        RequestService-->>RequestAPI: SupplyRequest
        RequestAPI-->>Browser: 200 OK<br/>{id:1, status:"APPROVED", processedBy:"System Administrator", updatedAt:"..."}
    end

    Note over Admin,DB: ✅ Notebooks inventory: 200 → 190 | Request #1 APPROVED
```

---

## 5. Flow D — Admin Rejects Request (with Reason)

```mermaid
sequenceDiagram
    autonumber
    actor Admin
    participant Browser
    participant RequestAPI as SupplyRequestApiController
    participant RequestService as SupplyRequestService
    participant RequestRepo as SupplyRequestRepository
    participant DB as H2 Database

    Admin->>Browser: Click "Reject" on Request #2 (Projector, qty=2)
    Browser->>Browser: Open rejection reason modal/dialog

    Admin->>Browser: Type reason: "Not in standard supply catalog. Please submit a special purchase request."
    Admin->>Browser: Click "Confirm Reject"
    Browser->>RequestAPI: PUT /api/requests/2/reject<br/>Content-Type: application/json<br/>{rejectionReason: "Not in standard supply catalog. Please submit a special purchase request."}

    RequestAPI->>RequestAPI: Verify role = ROLE_ADMIN
    RequestAPI->>RequestAPI: Extract adminUser from SecurityContext
    RequestAPI->>RequestService: rejectRequest(requestId=2, reason="Not in standard supply catalog...", admin=adminUser)

    RequestService->>RequestRepo: findById(2)
    RequestRepo->>DB: SELECT * FROM supply_requests WHERE id = 2
    DB-->>RequestRepo: SupplyRequest {id:2, itemName:"Projector", qty:2, status:PENDING}
    RequestRepo-->>RequestService: SupplyRequest

    alt Request not PENDING
        RequestService-->>RequestAPI: throw InvalidRequestStateException("Request is not in PENDING state")
        RequestAPI-->>Browser: 400 Bad Request {error: "Request already processed"}
    else Request is PENDING
        RequestService->>RequestService: request.setStatus(REJECTED)
        RequestService->>RequestService: request.setRejectionReason("Not in standard supply catalog...")
        RequestService->>RequestService: request.setProcessedBy(admin)
        RequestService->>RequestService: request.setUpdatedAt(now)

        RequestService->>RequestRepo: save(request)
        RequestRepo->>DB: UPDATE supply_requests<br/>SET status='REJECTED',<br/>rejection_reason='Not in standard supply catalog...',<br/>processed_by_id=1,<br/>updated_at=NOW()<br/>WHERE id=2
        DB-->>RequestRepo: Updated ✓
        RequestRepo-->>RequestService: SupplyRequest {status:REJECTED}

        RequestService-->>RequestAPI: SupplyRequest
        RequestAPI-->>Browser: 200 OK<br/>{id:2, status:"REJECTED", rejectionReason:"Not in standard supply catalog...", processedBy:"System Administrator"}
    end

    Note over Admin,DB: ✅ Request #2 REJECTED | Inventory unchanged | Reason stored for employee visibility
```

---

## 6. Flow E — Employee Views Request History

```mermaid
sequenceDiagram
    autonumber
    actor Employee
    participant Browser
    participant RequestAPI as SupplyRequestApiController
    participant RequestService as SupplyRequestService
    participant RequestRepo as SupplyRequestRepository
    participant DB as H2 Database

    Employee->>Browser: Click "My Requests" in navigation
    Browser->>RequestAPI: GET /api/requests/history

    RequestAPI->>RequestAPI: Extract currentUser from SecurityContext
    RequestAPI->>RequestAPI: Check role

    alt Role = ROLE_EMPLOYEE
        RequestAPI->>RequestService: getRequestsByEmployee(currentUser)
        RequestService->>RequestRepo: findByEmployeeOrderByCreatedAtDesc(employee)
        RequestRepo->>DB: SELECT * FROM supply_requests WHERE employee_id = 2 ORDER BY created_at DESC
    else Role = ROLE_ADMIN
        RequestAPI->>RequestService: getAllRequests(null)
        RequestService->>RequestRepo: findAllByOrderByCreatedAtDesc()
        RequestRepo->>DB: SELECT * FROM supply_requests ORDER BY created_at DESC
    end

    DB-->>RequestRepo: ResultSet
    RequestRepo-->>RequestService: List<SupplyRequest>
    RequestService-->>RequestAPI: List<SupplyRequest>
    RequestAPI-->>Browser: 200 OK<br/>[<br/>{id:1, itemName:"Notebooks", qty:10, status:"APPROVED", createdAt:"...", updatedAt:"..."},<br/>{id:2, itemName:"Projector", qty:2, status:"REJECTED", rejectionReason:"Not in catalog...", createdAt:"..."}<br/>]

    Note over Employee,DB: Employee sees full history of their requests with all status details
```

---

## 7. Error Flow — Insufficient Stock on Approval

```mermaid
sequenceDiagram
    autonumber
    actor Admin
    participant Browser
    participant RequestAPI as SupplyRequestApiController
    participant RequestService as SupplyRequestService
    participant InventoryService
    participant InventoryRepo as InventoryItemRepository
    participant DB as H2 Database

    Admin->>Browser: Click "Approve" on Request #3 (Staplers, qty=150)
    Browser->>RequestAPI: PUT /api/requests/3/approve

    RequestAPI->>RequestService: approveRequest(3, adminUser)
    RequestService->>RequestService: Load request → {itemName:"Staplers", qty:150, status:PENDING} ✓

    RequestService->>InventoryService: deductStock("Staplers", 150)
    InventoryService->>InventoryRepo: findByItemName("Staplers")
    InventoryRepo->>DB: SELECT * FROM inventory_items WHERE item_name = 'Staplers'
    DB-->>InventoryRepo: InventoryItem {quantity: 100}
    InventoryRepo-->>InventoryService: InventoryItem

    InventoryService->>InventoryService: Validate: 100 >= 150 → ✗ INSUFFICIENT

    InventoryService-->>RequestService: throw InsufficientStockException<br/>("Insufficient stock for 'Staplers'. Available: 100, Requested: 150")
    RequestService-->>RequestAPI: propagate exception

    RequestAPI-->>Browser: 409 Conflict<br/>{<br/>  error: "Insufficient stock",<br/>  message: "Insufficient stock for 'Staplers'. Available: 100, Requested: 150",<br/>  available: 100,<br/>  requested: 150<br/>}

    Note over Admin,DB: ❌ Approval failed — Admin may choose to reject<br/>or wait for inventory restock
```

---

> **💡 Tip:** Paste any of the Mermaid code blocks above into [https://mermaid.live/](https://mermaid.live/) to see the rendered diagram.

*End of Sequence Diagrams*
