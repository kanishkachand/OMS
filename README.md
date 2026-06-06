# Order Management System (OMS) Pro

Production-quality Order Management System for office supplies.
Built with Java 26, Spring Boot 3, React 19, Material UI, and PostgreSQL.

## Architecture Highlights
- **Clean Architecture & SOLID**: strict separation of concerns, DTOs, mappers, pure service layer.
- **Domain-Driven Design (DDD)**: Order Aggregate Root, strict entity boundaries.
- **State Machine**: enforced order lifecycle (DRAFT → SUBMITTED → REJECTED/RETURNED/COMPLETED).
- **Security**: JWT stateless authentication, role-based access control (RBAC).

## Getting Started (Docker)

Ensure you have Docker and Docker Compose installed.

```bash
docker-compose up --build -d
```

Access the application:
- Frontend: `http://localhost`
- Backend API Docs: `http://localhost:8080/swagger-ui.html`

## Demo Accounts

All demo accounts have the password: `password`

- **Admin**: `admin` (can manage users, view all orders, view audit logs)
- **Creator**: `creator` (can create, edit, and submit orders)
- **Purchaser**: `purchaser` (can approve, reject, or return submitted orders)

## Local Development Setup

### Backend (H2 Database Profile)
```bash
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

### Frontend (Vite)
```bash
cd frontend
npm install
npm run dev
```

## Business Rules Validated
- Only creators can edit their own drafts.
- Submitted orders are immutable.
- No duplicate items across SUBMITTED orders (cross-order unique validation).
- Expired orders are automatically handled via scheduled job.
- Full audit log of all system actions.
