# Office Supply Management System

## Tech Stack
- Java 17, Spring Boot 3.2.5, Spring Security, Spring Data JPA
- H2 Database (in-memory), Thymeleaf + Bootstrap 5, Maven

## Quick Start
```bash
cd office-supply-mgmt
mvn clean install
mvn spring-boot:run
```
Open http://localhost:8080

## Demo Accounts
| Username | Password | Role |
|----------|----------|------|
| admin | admin123 | Admin |
| john | john123 | Employee |
| jane | jane123 | Employee |

## Run Tests
```bash
mvn test
```

## Test Coverage Report
```bash
mvn test jacoco:report
# Open target/site/jacoco/index.html
```

## Features
- Employee: Submit supply requests, view own request history
- Admin: View inventory, approve/reject requests, manage stock
- Role-based access control with Spring Security
- Full request history with status tracking

## Test Suite (84 tests)
| File | Type | Tests |
|------|------|-------|
| SupplyRequestServiceTest | Unit | 20 |
| InventoryServiceTest | Unit | 10 |
| SupplyRequestApiControllerTest | Integration | 16 |
| InventoryApiControllerTest | Integration | 8 |
| SupplyRequestIntegrationTest | E2E | 11 |
| SecurityConfigTest | Security | 19 |
