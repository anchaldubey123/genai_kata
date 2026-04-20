# Office Supply Management System — API Contract

> **Version:** 1.0  
> **Base URL:** `http://localhost:8080`  
> **Content-Type:** `application/json` (for API endpoints)  
> **Authentication:** Session-based (JSESSIONID cookie via Spring Security form login)

---

## Table of Contents

1. [Authentication](#1-authentication)
2. [Inventory Management](#2-inventory-management)
3. [Supply Requests](#3-supply-requests)
4. [Request History](#4-request-history)
5. [DTO Schemas](#5-dto-schemas)
6. [Error Response Schema](#6-error-response-schema)
7. [Thymeleaf Page Routes](#7-thymeleaf-page-routes)

---

## 1. Authentication

Spring Security handles authentication via form-based login. The API endpoints below integrate with Spring Security's built-in form login mechanism.

---

### 1.1 POST `/api/auth/login`

**Description:** Authenticate a user and establish a session.

> **Note:** Spring Security's form login handles this natively at `/login` (POST). This API endpoint provides a JSON-based alternative for programmatic/AJAX login.

| Property        | Value                              |
|-----------------|------------------------------------|
| **Method**      | POST                               |
| **Path**        | `/api/auth/login`                  |
| **Access**      | PUBLIC (no authentication required)|
| **Content-Type**| `application/json`                 |

**Request Body:**

```json
{
  "username": "john",
  "password": "john123"
}
```

| Field    | Type   | Required | Constraints                | Description       |
|----------|--------|----------|----------------------------|-------------------|
| username | String | Yes      | Not blank, max 50 chars    | Login username     |
| password | String | Yes      | Not blank                  | Plain-text password|

**Response — 200 OK (Success):**

```json
{
  "message": "Login successful",
  "user": {
    "id": 2,
    "username": "john",
    "fullName": "John Doe",
    "email": "john@company.com",
    "role": "ROLE_EMPLOYEE"
  }
}
```

**Response — 401 Unauthorized (Failure):**

```json
{
  "status": 401,
  "error": "Unauthorized",
  "message": "Invalid username or password"
}
```

---

### 1.2 POST `/api/auth/logout`

**Description:** Invalidate the current session and log out.

| Property        | Value                              |
|-----------------|------------------------------------|
| **Method**      | POST                               |
| **Path**        | `/api/auth/logout`                 |
| **Access**      | AUTHENTICATED (any role)           |

**Request Body:** None

**Response — 200 OK:**

```json
{
  "message": "Logout successful"
}
```

---

### 1.3 GET `/api/auth/me`

**Description:** Get the currently authenticated user's information.

| Property        | Value                              |
|-----------------|------------------------------------|
| **Method**      | GET                                |
| **Path**        | `/api/auth/me`                     |
| **Access**      | AUTHENTICATED (any role)           |

**Request Body:** None

**Response — 200 OK:**

```json
{
  "id": 2,
  "username": "john",
  "fullName": "John Doe",
  "email": "john@company.com",
  "role": "ROLE_EMPLOYEE"
}
```

**Response — 401 Unauthorized:**

```json
{
  "status": 401,
  "error": "Unauthorized",
  "message": "Not authenticated"
}
```

---

## 2. Inventory Management

All inventory endpoints require **ADMIN** role.

---

### 2.1 GET `/api/inventory`

**Description:** Retrieve all inventory items.

| Property        | Value                              |
|-----------------|------------------------------------|
| **Method**      | GET                                |
| **Path**        | `/api/inventory`                   |
| **Access**      | ADMIN only                         |

**Query Parameters (Optional):**

| Parameter | Type   | Description                                    | Example              |
|-----------|--------|------------------------------------------------|----------------------|
| search    | String | Filter items by name (case-insensitive partial) | `?search=pen`        |
| lowStock  | Boolean| If true, only return items at/below reorder level | `?lowStock=true`   |

**Response — 200 OK:**

```json
[
  {
    "id": 1,
    "itemName": "Pens",
    "description": "Blue ballpoint pens, pack of 10",
    "quantity": 475,
    "reorderLevel": 50,
    "lowStock": false,
    "createdAt": "2025-01-15T09:00:00",
    "updatedAt": "2025-01-16T14:30:00"
  },
  {
    "id": 2,
    "itemName": "Notebooks",
    "description": "A4 ruled notebooks, 200 pages",
    "quantity": 190,
    "reorderLevel": 30,
    "lowStock": false,
    "createdAt": "2025-01-15T09:00:00",
    "updatedAt": "2025-01-16T15:00:00"
  },
  {
    "id": 3,
    "itemName": "Staplers",
    "description": "Standard desktop staplers",
    "quantity": 8,
    "reorderLevel": 15,
    "lowStock": true,
    "createdAt": "2025-01-15T09:00:00",
    "updatedAt": "2025-01-15T09:00:00"
  }
]
```

**Response — 403 Forbidden (non-admin):**

```json
{
  "status": 403,
  "error": "Forbidden",
  "message": "Access denied. Admin role required."
}
```

---

### 2.2 GET `/api/inventory/{id}`

**Description:** Retrieve a specific inventory item by ID.

| Property        | Value                              |
|-----------------|------------------------------------|
| **Method**      | GET                                |
| **Path**        | `/api/inventory/{id}`              |
| **Access**      | ADMIN only                         |

**Path Parameters:**

| Parameter | Type | Description                  |
|-----------|------|------------------------------|
| id        | Long | Inventory item ID            |

**Response — 200 OK:**

```json
{
  "id": 1,
  "itemName": "Pens",
  "description": "Blue ballpoint pens, pack of 10",
  "quantity": 475,
  "reorderLevel": 50,
  "lowStock": false,
  "createdAt": "2025-01-15T09:00:00",
  "updatedAt": "2025-01-16T14:30:00"
}
```

**Response — 404 Not Found:**

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Inventory item not found with id: 99"
}
```

---

## 3. Supply Requests

---

### 3.1 POST `/api/requests`

**Description:** Employee submits a new supply request.

| Property        | Value                              |
|-----------------|------------------------------------|
| **Method**      | POST                               |
| **Path**        | `/api/requests`                    |
| **Access**      | EMPLOYEE only                      |
| **Content-Type**| `application/json`                 |

**Request Body:**

```json
{
  "itemName": "Notebooks",
  "quantity": 10,
  "remarks": "For upcoming team workshop"
}
```

| Field    | Type    | Required | Constraints                       | Description                    |
|----------|---------|----------|-----------------------------------|--------------------------------|
| itemName | String  | Yes      | Not blank, max 100 chars          | Name of the requested item     |
| quantity | Integer | Yes      | Not null, minimum 1               | Number of items requested      |
| remarks  | String  | No       | Max 500 chars                     | Optional notes or justification|

**Response — 201 Created:**

```json
{
  "id": 1,
  "employee": {
    "id": 2,
    "fullName": "John Doe",
    "username": "john"
  },
  "itemName": "Notebooks",
  "quantity": 10,
  "remarks": "For upcoming team workshop",
  "status": "PENDING",
  "rejectionReason": null,
  "processedBy": null,
  "createdAt": "2025-01-16T10:30:00",
  "updatedAt": "2025-01-16T10:30:00"
}
```

**Response — 400 Bad Request (Validation Errors):**

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "fieldErrors": [
    {
      "field": "itemName",
      "message": "Item name must not be blank"
    },
    {
      "field": "quantity",
      "message": "Quantity must be at least 1"
    }
  ]
}
```

**Response — 403 Forbidden:**

```json
{
  "status": 403,
  "error": "Forbidden",
  "message": "Access denied. Employee role required."
}
```

---

### 3.2 GET `/api/requests`

**Description:** Retrieve supply requests. Behavior depends on the caller's role:
- **EMPLOYEE**: Returns only their own requests
- **ADMIN**: Returns all requests (optionally filtered by status)

| Property        | Value                              |
|-----------------|------------------------------------|
| **Method**      | GET                                |
| **Path**        | `/api/requests`                    |
| **Access**      | AUTHENTICATED (ADMIN or EMPLOYEE)  |

**Query Parameters (Optional):**

| Parameter | Type   | Description                                             | Example               |
|-----------|--------|---------------------------------------------------------|-----------------------|
| status    | String | Filter by request status: PENDING, APPROVED, REJECTED   | `?status=PENDING`     |

**Response — 200 OK:**

```json
[
  {
    "id": 1,
    "employee": {
      "id": 2,
      "fullName": "John Doe",
      "username": "john"
    },
    "itemName": "Notebooks",
    "quantity": 10,
    "remarks": "For upcoming team workshop",
    "status": "PENDING",
    "rejectionReason": null,
    "processedBy": null,
    "createdAt": "2025-01-16T10:30:00",
    "updatedAt": "2025-01-16T10:30:00"
  },
  {
    "id": 2,
    "employee": {
      "id": 3,
      "fullName": "Jane Smith",
      "username": "jane"
    },
    "itemName": "Pens",
    "quantity": 25,
    "remarks": null,
    "status": "APPROVED",
    "rejectionReason": null,
    "processedBy": {
      "id": 1,
      "fullName": "System Administrator",
      "username": "admin"
    },
    "createdAt": "2025-01-16T09:15:00",
    "updatedAt": "2025-01-16T11:00:00"
  }
]
```

---

### 3.3 GET `/api/requests/{id}`

**Description:** Retrieve a specific supply request by ID.

| Property        | Value                              |
|-----------------|------------------------------------|
| **Method**      | GET                                |
| **Path**        | `/api/requests/{id}`               |
| **Access**      | AUTHENTICATED                      |

**Access Rules:**
- ADMIN: Can view any request
- EMPLOYEE: Can view only own requests

**Path Parameters:**

| Parameter | Type | Description         |
|-----------|------|---------------------|
| id        | Long | Supply request ID   |

**Response — 200 OK:**

```json
{
  "id": 1,
  "employee": {
    "id": 2,
    "fullName": "John Doe",
    "username": "john"
  },
  "itemName": "Notebooks",
  "quantity": 10,
  "remarks": "For upcoming team workshop",
  "status": "APPROVED",
  "rejectionReason": null,
  "processedBy": {
    "id": 1,
    "fullName": "System Administrator",
    "username": "admin"
  },
  "createdAt": "2025-01-16T10:30:00",
  "updatedAt": "2025-01-16T14:00:00"
}
```

**Response — 404 Not Found:**

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Supply request not found with id: 99"
}
```

**Response — 403 Forbidden (Employee viewing another's request):**

```json
{
  "status": 403,
  "error": "Forbidden",
  "message": "Access denied. You can only view your own requests."
}
```

---

### 3.4 PUT `/api/requests/{id}/approve`

**Description:** Admin approves a pending supply request. This operation atomically:
1. Validates the request is in PENDING status
2. Checks inventory has sufficient stock
3. Deducts the requested quantity from inventory
4. Updates the request status to APPROVED

| Property        | Value                              |
|-----------------|------------------------------------|
| **Method**      | PUT                                |
| **Path**        | `/api/requests/{id}/approve`       |
| **Access**      | ADMIN only                         |
| **Transactional**| Yes (atomic operation)            |

**Path Parameters:**

| Parameter | Type | Description         |
|-----------|------|---------------------|
| id        | Long | Supply request ID   |

**Request Body:** None

**Response — 200 OK (Approved Successfully):**

```json
{
  "id": 1,
  "employee": {
    "id": 2,
    "fullName": "John Doe",
    "username": "john"
  },
  "itemName": "Notebooks",
  "quantity": 10,
  "remarks": "For upcoming team workshop",
  "status": "APPROVED",
  "rejectionReason": null,
  "processedBy": {
    "id": 1,
    "fullName": "System Administrator",
    "username": "admin"
  },
  "createdAt": "2025-01-16T10:30:00",
  "updatedAt": "2025-01-16T14:00:00"
}
```

**Response — 400 Bad Request (Not PENDING):**

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Request is not in PENDING state. Current status: APPROVED"
}
```

**Response — 404 Not Found:**

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Supply request not found with id: 99"
}
```

**Response — 409 Conflict (Insufficient Stock):**

```json
{
  "status": 409,
  "error": "Conflict",
  "message": "Insufficient stock for 'Staplers'. Available: 8, Requested: 15",
  "details": {
    "itemName": "Staplers",
    "availableQuantity": 8,
    "requestedQuantity": 15
  }
}
```

**Response — 404 Not Found (Item not in inventory):**

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Inventory item not found with name: 'Projector'"
}
```

---

### 3.5 PUT `/api/requests/{id}/reject`

**Description:** Admin rejects a pending supply request with an optional reason.

| Property        | Value                              |
|-----------------|------------------------------------|
| **Method**      | PUT                                |
| **Path**        | `/api/requests/{id}/reject`        |
| **Access**      | ADMIN only                         |
| **Content-Type**| `application/json`                 |

**Path Parameters:**

| Parameter | Type | Description         |
|-----------|------|---------------------|
| id        | Long | Supply request ID   |

**Request Body:**

```json
{
  "rejectionReason": "Item not available in standard supply catalog. Please raise a special procurement request."
}
```

| Field           | Type   | Required | Constraints    | Description                      |
|-----------------|--------|----------|----------------|----------------------------------|
| rejectionReason | String | No       | Max 500 chars  | Reason for rejecting the request |

> **Note:** If `rejectionReason` is not provided or is blank, the request body can be empty `{}` or omitted entirely. The request is still rejected, just without a stated reason.

**Response — 200 OK (Rejected Successfully):**

```json
{
  "id": 2,
  "employee": {
    "id": 3,
    "fullName": "Jane Smith",
    "username": "jane"
  },
  "itemName": "Projector",
  "quantity": 2,
  "remarks": "Needed for conference room B",
  "status": "REJECTED",
  "rejectionReason": "Item not available in standard supply catalog. Please raise a special procurement request.",
  "processedBy": {
    "id": 1,
    "fullName": "System Administrator",
    "username": "admin"
  },
  "createdAt": "2025-01-16T09:00:00",
  "updatedAt": "2025-01-16T14:30:00"
}
```

**Response — 400 Bad Request (Not PENDING):**

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Request is not in PENDING state. Current status: APPROVED"
}
```

**Response — 404 Not Found:**

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Supply request not found with id: 99"
}
```

---

## 4. Request History

---

### 4.1 GET `/api/requests/history`

**Description:** Retrieve the full history of supply requests with their statuses. Behavior varies by role:
- **ADMIN**: Sees all requests across all employees
- **EMPLOYEE**: Sees only their own request history

| Property        | Value                              |
|-----------------|------------------------------------|
| **Method**      | GET                                |
| **Path**        | `/api/requests/history`            |
| **Access**      | AUTHENTICATED (ADMIN or EMPLOYEE)  |

**Query Parameters (Optional):**

| Parameter | Type   | Description                                             | Example               |
|-----------|--------|---------------------------------------------------------|-----------------------|
| status    | String | Filter by status: PENDING, APPROVED, REJECTED           | `?status=APPROVED`    |

**Response — 200 OK:**

```json
[
  {
    "id": 1,
    "employee": {
      "id": 2,
      "fullName": "John Doe",
      "username": "john"
    },
    "itemName": "Notebooks",
    "quantity": 10,
    "remarks": "For upcoming team workshop",
    "status": "APPROVED",
    "rejectionReason": null,
    "processedBy": {
      "id": 1,
      "fullName": "System Administrator",
      "username": "admin"
    },
    "createdAt": "2025-01-16T10:30:00",
    "updatedAt": "2025-01-16T14:00:00"
  },
  {
    "id": 2,
    "employee": {
      "id": 3,
      "fullName": "Jane Smith",
      "username": "jane"
    },
    "itemName": "Projector",
    "quantity": 2,
    "remarks": "Needed for conference room B",
    "status": "REJECTED",
    "rejectionReason": "Not in standard supply catalog",
    "processedBy": {
      "id": 1,
      "fullName": "System Administrator",
      "username": "admin"
    },
    "createdAt": "2025-01-16T09:00:00",
    "updatedAt": "2025-01-16T14:30:00"
  },
  {
    "id": 3,
    "employee": {
      "id": 2,
      "fullName": "John Doe",
      "username": "john"
    },
    "itemName": "Pens",
    "quantity": 50,
    "remarks": null,
    "status": "PENDING",
    "rejectionReason": null,
    "processedBy": null,
    "createdAt": "2025-01-17T08:00:00",
    "updatedAt": "2025-01-17T08:00:00"
  }
]
```

---

## 5. DTO Schemas

### 5.1 SupplyRequestCreateDTO (Input)

Used in: `POST /api/requests`

```java
public class SupplyRequestCreateDTO {
    @NotBlank(message = "Item name must not be blank")
    @Size(max = 100, message = "Item name must not exceed 100 characters")
    private String itemName;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;

    @Size(max = 500, message = "Remarks must not exceed 500 characters")
    private String remarks;
}
```

```json
{
  "itemName": "string (required, max 100)",
  "quantity": "integer (required, min 1)",
  "remarks": "string (optional, max 500)"
}
```

### 5.2 RejectRequestDTO (Input)

Used in: `PUT /api/requests/{id}/reject`

```java
public class RejectRequestDTO {
    @Size(max = 500, message = "Rejection reason must not exceed 500 characters")
    private String rejectionReason;
}
```

```json
{
  "rejectionReason": "string (optional, max 500)"
}
```

### 5.3 LoginRequestDTO (Input)

Used in: `POST /api/auth/login`

```java
public class LoginRequestDTO {
    @NotBlank(message = "Username is required")
    private String username;

    @NotBlank(message = "Password is required")
    private String password;
}
```

```json
{
  "username": "string (required)",
  "password": "string (required)"
}
```

### 5.4 SupplyRequestResponseDTO (Output)

Used in: All `/api/requests/**` responses

```json
{
  "id": "long",
  "employee": {
    "id": "long",
    "fullName": "string",
    "username": "string"
  },
  "itemName": "string",
  "quantity": "integer",
  "remarks": "string | null",
  "status": "PENDING | APPROVED | REJECTED",
  "rejectionReason": "string | null",
  "processedBy": {
    "id": "long",
    "fullName": "string",
    "username": "string"
  } | null,
  "createdAt": "ISO 8601 datetime string",
  "updatedAt": "ISO 8601 datetime string"
}
```

### 5.5 InventoryItemResponseDTO (Output)

Used in: All `/api/inventory/**` responses

```json
{
  "id": "long",
  "itemName": "string",
  "description": "string | null",
  "quantity": "integer",
  "reorderLevel": "integer",
  "lowStock": "boolean (quantity <= reorderLevel)",
  "createdAt": "ISO 8601 datetime string",
  "updatedAt": "ISO 8601 datetime string"
}
```

### 5.6 UserSummaryDTO (Embedded in responses)

Used as nested object within SupplyRequestResponseDTO (for `employee` and `processedBy` fields).

```json
{
  "id": "long",
  "fullName": "string",
  "username": "string"
}
```

---

## 6. Error Response Schema

All error responses follow a consistent structure:

### 6.1 Standard Error Response

```json
{
  "status": "integer (HTTP status code)",
  "error": "string (HTTP status name)",
  "message": "string (human-readable description)",
  "timestamp": "ISO 8601 datetime string"
}
```

### 6.2 Validation Error Response (400)

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "fieldErrors": [
    {
      "field": "string (field name)",
      "message": "string (validation message)"
    }
  ],
  "timestamp": "ISO 8601 datetime string"
}
```

### 6.3 Insufficient Stock Error (409)

```json
{
  "status": 409,
  "error": "Conflict",
  "message": "string (description)",
  "details": {
    "itemName": "string",
    "availableQuantity": "integer",
    "requestedQuantity": "integer"
  },
  "timestamp": "ISO 8601 datetime string"
}
```

### 6.4 HTTP Status Code Reference

| Status Code | Name                 | When Used                                                  |
|-------------|----------------------|------------------------------------------------------------|
| 200         | OK                   | Successful GET, PUT operations                             |
| 201         | Created              | Successful POST (resource created)                         |
| 400         | Bad Request          | Validation failures, invalid state transitions             |
| 401         | Unauthorized         | Not authenticated                                          |
| 403         | Forbidden            | Authenticated but insufficient role/permissions            |
| 404         | Not Found            | Resource does not exist                                    |
| 409         | Conflict             | Business rule conflict (e.g., insufficient stock)          |
| 500         | Internal Server Error| Unexpected server errors                                   |

---

## 7. Thymeleaf Page Routes

These are server-side rendered pages (not REST API). They return HTML views via Thymeleaf.

| Method | Path                       | Access   | Controller              | View Template                | Description                        |
|--------|----------------------------|----------|-------------------------|------------------------------|------------------------------------|
| GET    | `/login`                   | PUBLIC   | LoginController         | `login.html`                 | Login form page                    |
| GET    | `/`                        | PUBLIC   | LoginController         | Redirect → `/login`          | Root redirect                      |
| GET    | `/admin/dashboard`         | ADMIN    | AdminWebController      | `admin/dashboard.html`       | Admin home with summary stats      |
| GET    | `/admin/inventory`         | ADMIN    | AdminWebController      | `admin/inventory.html`       | Inventory list with stock levels   |
| GET    | `/admin/requests`          | ADMIN    | AdminWebController      | `admin/requests.html`        | All requests (filterable by status)|
| GET    | `/employee/dashboard`      | EMPLOYEE | EmployeeWebController   | `employee/dashboard.html`    | Employee home with recent requests |
| GET    | `/employee/requests`       | EMPLOYEE | EmployeeWebController   | `employee/requests.html`     | Employee's own request list        |
| GET    | `/employee/requests/new`   | EMPLOYEE | EmployeeWebController   | `employee/request-form.html` | New supply request form            |
| GET    | `/access-denied`           | ANY      | ErrorController         | `error/403.html`             | Access denied page                 |

### Spring Security URL Authorization Matrix

```
URL Pattern                      | ADMIN | EMPLOYEE | ANONYMOUS
---------------------------------|-------|----------|-----------
/login                           |  ✓    |    ✓     |    ✓
/css/**, /js/**, /images/**      |  ✓    |    ✓     |    ✓
/api/auth/**                     |  ✓    |    ✓     |    ✓
/h2-console/**                   |  ✓    |    ✗     |    ✗
/admin/**                        |  ✓    |    ✗     |    ✗
/api/inventory/**                |  ✓    |    ✗     |    ✗
/api/requests/**/approve         |  ✓    |    ✗     |    ✗
/api/requests/**/reject          |  ✓    |    ✗     |    ✗
/employee/**                     |  ✗    |    ✓     |    ✗
/api/requests (POST)             |  ✗    |    ✓     |    ✗
/api/requests (GET)              |  ✓    |    ✓     |    ✗
/api/requests/history (GET)      |  ✓    |    ✓     |    ✗
```

---

## Appendix: Quick Reference Card

### All REST API Endpoints

```
 METHOD  PATH                           ROLE(S)          DESCRIPTION
 ──────  ─────────────────────────────   ───────────────  ──────────────────────────────────
 POST    /api/auth/login                 PUBLIC           Authenticate user
 POST    /api/auth/logout                AUTHENTICATED    End session
 GET     /api/auth/me                    AUTHENTICATED    Get current user info

 GET     /api/inventory                  ADMIN            List all inventory items
 GET     /api/inventory/{id}             ADMIN            Get single inventory item

 POST    /api/requests                   EMPLOYEE         Submit new supply request
 GET     /api/requests                   ADMIN/EMPLOYEE   List requests (role-scoped)
 GET     /api/requests/{id}              ADMIN/EMPLOYEE   Get single request detail
 PUT     /api/requests/{id}/approve      ADMIN            Approve pending request
 PUT     /api/requests/{id}/reject       ADMIN            Reject pending request
 GET     /api/requests/history           ADMIN/EMPLOYEE   Full request history
```

### cURL Examples

**Login:**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"john","password":"john123"}' \
  -c cookies.txt
```

**Submit Request (as Employee):**
```bash
curl -X POST http://localhost:8080/api/requests \
  -H "Content-Type: application/json" \
  -b cookies.txt \
  -d '{"itemName":"Notebooks","quantity":10,"remarks":"For workshop"}'
```

**View Inventory (as Admin):**
```bash
curl -X GET http://localhost:8080/api/inventory \
  -b admin-cookies.txt
```

**Approve Request (as Admin):**
```bash
curl -X PUT http://localhost:8080/api/requests/1/approve \
  -b admin-cookies.txt
```

**Reject Request (as Admin):**
```bash
curl -X PUT http://localhost:8080/api/requests/2/reject \
  -H "Content-Type: application/json" \
  -b admin-cookies.txt \
  -d '{"rejectionReason":"Not in standard catalog"}'
```

**View Request History:**
```bash
curl -X GET "http://localhost:8080/api/requests/history?status=APPROVED" \
  -b cookies.txt
```

---

*End of API Contract*
