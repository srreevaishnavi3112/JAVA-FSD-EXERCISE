# Approval Workflow Management System (FSD-17)

## 1. Project Overview
A full-stack **Approval Workflow Management System** built for **Assignment FSD-17**. It allows **CREATOR** users to submit approval requests and dynamically track their status, while **APPROVER** users review pending requests and approve or reject them. The system enforces JWT authentication, strict role-based access control (RBAC), persistent MongoDB storage, and the critical business rule: **a creator must not be allowed to approve their own request**.

---

## 2. Tech Stack Used
- **Backend:** Java 21, Spring Boot 3.5.7, Spring Web, Spring Security, Spring Data MongoDB, Bean Validation, JJWT 0.12.6, Springdoc OpenAPI (Swagger UI)
- **Database:** MongoDB (`users` and `approval_requests` collections)
- **Frontend:** HTML5, CSS3, Vanilla ES6+ JavaScript (Fetch API with Bearer JWT)
- **Deployment Ready:** Docker (`backend/Dockerfile`), Docker Compose (`docker-compose.yml`), Vercel (`frontend/vercel.json`)

---

## 3. User Roles and Permissions

| Operation | `CREATOR` | `APPROVER` | Notes |
|---|---|---|---|
| Register & Login | Allowed | Allowed | Returns JWT Bearer token |
| Create Approval Request (`POST /api/requests`) | Allowed | Denied (`403`) | Initial status is `PENDING` |
| View Own Requests (`GET /api/requests/my`) | Allowed | Denied (`403`) | Scoped to authenticated user |
| View Pending Queue (`GET /api/requests/pending`) | Denied (`403`) | Allowed | Returns all `PENDING` requests |
| View All Requests (`GET /api/requests`) | Own Only | All Requests | Filterable by `?status=` |
| View Request Details (`GET /api/requests/{id}`) | Own Only | All Requests | `403` for other creators' requests |
| Approve Request (`POST /api/requests/{id}/approve`) | Denied (`403`) | Allowed* | *Rejected (`403`) if approver is the creator |
| Reject Request (`POST /api/requests/{id}/reject`) | Denied (`403`) | Allowed* | *Rejected (`403`) if approver is the creator |

### Critical Business Rule Enforcement
- **Self-Approval Prevention:** Even if an account holds the `APPROVER` role, `RequestService.decide(...)` verifies both `createdByUserId` and `createdByEmail` against the authenticated user and rejects any self-approval or self-rejection attempt with `403 Forbidden`.
- Only `PENDING` requests can be approved or rejected; subsequent decision attempts return `400 Bad Request`.

---

## 4. API Endpoints

### Public Endpoints
| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/health` | Service health check |
| `POST` | `/api/auth/register` | Register a `CREATOR` or `APPROVER` account |
| `POST` | `/api/auth/login` | Authenticate user and receive JWT Bearer token |

### Protected Endpoints (Require `Authorization: Bearer <JWT>`)
| Method | Endpoint | Allowed Role(s) | Description |
|---|---|---|---|
| `GET` | `/api/auth/me` | `CREATOR`, `APPROVER` | Get current authenticated user profile |
| `POST` | `/api/requests` | `CREATOR` | Submit a new approval request (`PENDING`) |
| `GET` | `/api/requests/my` | `CREATOR` | List creator's own requests (optional `?status=`) |
| `GET` | `/api/requests/pending` | `APPROVER` | List all pending approval requests |
| `GET` | `/api/requests` | `CREATOR` (own), `APPROVER` (all) | List requests (optional `?status=`) |
| `GET` | `/api/requests/{id}` | `CREATOR` (own), `APPROVER` (all) | Fetch single request details |
| `POST` | `/api/requests/{id}/approve` | `APPROVER` | Approve a pending request (optional `{ comment }`) |
| `POST` | `/api/requests/{id}/reject` | `APPROVER` | Reject a pending request (optional `{ comment }`) |

Swagger UI is available locally at `http://localhost:8080/swagger-ui.html`.

---

## 5. Database Schema (MongoDB Collections)

### `users` Collection
| Field | Type | Constraints | Description |
|---|---|---|---|
| `_id` | `ObjectId` | Primary Key | Unique user ID |
| `name` | `String` | Required | Display name |
| `email` | `String` | Required, Unique Index | Login email (lowercased) |
| `passwordHash` | `String` | Required | BCrypt password hash |
| `role` | `String` | Required (`CREATOR` \| `APPROVER`) | RBAC role |
| `createdAt` | `Date` | Required | Account creation timestamp |
| `updatedAt` | `Date` | Required | Last update timestamp |
| `lastLoginAt` | `Date` | Optional | Last login timestamp |

### `approval_requests` Collection
| Field | Type | Constraints | Description |
|---|---|---|---|
| `_id` | `ObjectId` | Primary Key | Unique request ID |
| `requestNumber` | `String` | Required, Unique Index | Human-readable ID (`REQ-XXXXXXXX`) |
| `title` | `String` | Required | Request summary title |
| `description` | `String` | Required | Detailed justification |
| `category` | `String` | Required (`EXPENSE`, `LEAVE`, `ACCESS`, `PROCUREMENT`, `OTHER`) | Request category |
| `priority` | `String` | Required (`LOW`, `MEDIUM`, `HIGH`, `URGENT`) | Urgency level |
| `amount` | `Decimal128` | Optional | Monetary amount if applicable |
| `status` | `String` | Required, Indexed (`PENDING`, `APPROVED`, `REJECTED`) | Current workflow status |
| `createdByUserId` | `String` | Required, Indexed | Creator's `users._id` |
| `createdByName` | `String` | Required | Creator's name snapshot |
| `createdByEmail` | `String` | Required | Creator's email snapshot |
| `decision` | `Object` | Optional (`null` while `PENDING`) | `{ outcome, approverId, approverName, approverEmail, comment, decidedAt }` |
| `createdAt` | `Date` | Required | Creation timestamp |
| `updatedAt` | `Date` | Required | Last update timestamp |

---

## 6. Steps to Run Locally

### Prerequisites
- Java 21+ (or JDK 21/24)
- MongoDB (local via Docker Compose or MongoDB Atlas URI)
- Python 3 (or any static file server) for serving `frontend/`

### 1. Configure Environment Variables
Copy `backend/.env.example` and set environment variables:
```bash
export MONGODB_URI="mongodb://localhost:27017/fsd17_approval_db"
export JWT_SECRET="your-base64-encoded-256-bit-secret"
export ALLOWED_ORIGINS="http://localhost:5500,http://127.0.0.1:5500"
```
On Windows PowerShell:
```powershell
$env:MONGODB_URI = "mongodb://localhost:27017/fsd17_approval_db"
$env:JWT_SECRET = "replace-with-a-base64-encoded-256-bit-secret-key-before-deploying"
$env:ALLOWED_ORIGINS = "http://localhost:5500,http://127.0.0.1:5500"
```

### 2. Start MongoDB (optional if using MongoDB Atlas)
```bash
cd 07-FSD-17-Approval-Workflow-System
docker compose up -d
```

### 3. Run the Backend
```bash
cd backend
./mvnw test
./mvnw spring-boot:run
```
Backend runs at `http://localhost:8080`.

### 4. Run the Frontend
```bash
cd frontend
python -m http.server 5500
```
Open `http://localhost:5500` in your browser.

---

## 7. Live Deployment Links
- **Frontend Deployment:** Deploy `07-FSD-17-Approval-Workflow-System/frontend` to Vercel (`vercel.json` included) or Netlify, and set the Backend API URL in the UI or `frontend/js/config.js`.
- **Backend Deployment:** Deploy `07-FSD-17-Approval-Workflow-System/backend` to Render / Railway using `backend/Dockerfile` with `MONGODB_URI`, `JWT_SECRET`, and `ALLOWED_ORIGINS` environment variables configured.
- **Live Frontend URL:** _Pending live deployment by repository owner_
- **Live Backend URL:** _Pending live deployment by repository owner_
