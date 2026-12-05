# Student Hostel Room Allocation

Use case **7.1** of the Academic ERP, built for the *Enterprise Software Development* mini project.

An Estate office employee signs in with Google, sees every hostel room with its occupant, filters rooms (availability, hostel, floor, search), and allocates, modifies or deallocates rooms. Students sign in with a separate Google account and see their own room (read-only).

---

## Table of contents

1. [Features](#features)
2. [Tech stack](#tech-stack)
3. [Architecture](#architecture)
4. [Repository structure](#repository-structure)
5. [Prerequisites](#prerequisites)
6. [Setup and run](#setup-and-run)
7. [Roles and test accounts](#roles-and-test-accounts)
8. [Database design](#database-design)
9. [REST API](#rest-api)
10. [Error handling](#error-handling)
11. [Troubleshooting](#troubleshooting)
12. [Documentation](#documentation)

---

## Features

**Estate employee (Admin role)**
- View all rooms with hostel, floor, room number, status (Available / Allocated) and occupant (roll number and name)
- Filter by availability, hostel and floor; search by room number, roll number or student name; paginated list
- Allocate an available room to a student who has no room
- Modify an allocation: replace the occupant, or move the occupant to another available room
- Deallocate a room (with confirmation)

**Student (Normal User role)**
- View own hostel, floor and room number (read-only)

**Cross-cutting**
- Google OAuth 2.0 sign-in with role-based access control (RBAC)
- Business rules: one student per room, one room per student, enforced in the service layer **and** in the database
- Optimistic locking for two admins editing the same room
- Validation and exception handling: expected errors return clear JSON messages with the right status code, never a 500

---

## Tech stack

| Layer | Technology |
|---|---|
| Frontend | React 18, Vite 5, react-router-dom 6, axios |
| Backend | Java 17, Spring Boot 3.3.5, Spring Web, Spring Data JPA, Bean Validation, Lombok |
| Security | Spring Security 6, OAuth2 client (OIDC), session cookie + CSRF token |
| Database | MySQL 8 |
| Build tools | Maven, npm |

---

## Architecture

```
 Browser (React SPA, :5173)
        |  cookies + X-XSRF-TOKEN
        v
 Spring Security filter chain  <---->  Google OAuth 2.0 / OIDC
   (CORS, CSRF, login, roles)
        v
 Controllers  ->  Service (business rules, @Transactional)  ->  Repositories (JPA)  ->  MySQL (hostel_db)
        |
 GlobalExceptionHandler / RestSecurityErrorHandler  ->  JSON ErrorResponse
```

Layer rules: controllers only bind and validate; the service holds all business logic; repositories hold queries only; DTOs (not entities) go over the wire.

---

## Repository structure

```
.
├── README.md
├── db/
│   ├── create_hostel.sql        # tables (columns, PKs, NOT NULL)
│   ├── alter_hostel.sql         # unique / check / foreign keys / indexes
│   └── insert_hostel.sql        # seed data (edit the emails first!)
├── backend/                     # Spring Boot application
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/esd/hostel/
│       │   ├── entity/          # Department, Employee, Student, HostelRoom
│       │   ├── repository/      # HostelRoom / Student / Employee repositories
│       │   ├── dto/             # request and response records
│       │   ├── service/         # HostelRoomService(+Impl): business rules
│       │   ├── controller/      # HostelRoomController, AuthController
│       │   ├── security/        # SecurityConfig, Google role mapping, handlers
│       │   └── exception/       # custom exceptions, ErrorResponse, GlobalExceptionHandler
│       └── resources/application.properties
├── frontend/                    # React + Vite application
│   ├── package.json, vite.config.js, .env
│   └── src/
│       ├── api/                 # axios client and API functions
│       ├── context/             # AuthContext
│       ├── pages/               # Login, Rooms, MyRoom, AccessDenied, NotFound
│       ├── components/          # table, filters, modals, pickers, toasts, ...
│       ├── hooks/, utils/
│       └── App.jsx, main.jsx, index.css
└── docs/
    ├── Deliverable2_Database_Design.pdf
    └── Project_Report_Hostel_Room_Allocation.pdf
```

---

## Prerequisites

- JDK 17 and Maven
- Node.js 18 or later and npm
- MySQL 8 (CHECK constraints need 8.0.16+)
- A Google account to create OAuth credentials, plus separate Google accounts for the Admin and the Normal User

---

## Setup and run

### 1. Google OAuth credentials

1. Create a project at <https://console.cloud.google.com>.
2. Open the **OAuth consent screen** (Google Auth platform): choose **External**, fill in the app name and contact emails, keep the status as **Testing**.
3. Add **Test users**: both Estate admin emails, the student (Normal User) email, and the Accounts employee email. Only these accounts can sign in while in Testing mode.
4. **Credentials → Create credentials → OAuth client ID → Web application**:
   - Authorized JavaScript origins: `http://localhost:8080` (and `http://localhost:5173`)
   - Authorized redirect URI (exact): `http://localhost:8080/login/oauth2/code/google`
5. Copy the **Client ID** and **Client secret**.

### 2. Database

Edit `db/insert_hostel.sql` and replace every `@example.com` email with a real Google account (these must be the same accounts you added as test users). Then run the scripts **in this order**:

```bash
mysql -u root -p < db/create_hostel.sql
mysql -u root -p < db/alter_hostel.sql
mysql -u root -p < db/insert_hostel.sql
```

> `create_hostel.sql` drops and recreates `hostel_db`. Do not run it against a database with data you want to keep.

### 3. Backend (http://localhost:8080)

Set the environment variables, then start the app.

| Variable | Required | Default | Purpose |
|---|---|---|---|
| `GOOGLE_CLIENT_ID` | yes | - | Google OAuth client id |
| `GOOGLE_CLIENT_SECRET` | yes | - | Google OAuth client secret |
| `DB_PASSWORD` | yes | (empty) | MySQL password |
| `DB_URL` | no | `jdbc:mysql://localhost:3306/hostel_db` | JDBC URL |
| `DB_USER` | no | `root` | MySQL user |
| `FRONTEND_URL` | no | `http://localhost:5173` | CORS origin and post-login redirect |
| `ADMIN_DEPARTMENT` | no | `Estate` | Employees of this department get the Admin role |

Linux / macOS / WSL:

```bash
export GOOGLE_CLIENT_ID="your-client-id"
export GOOGLE_CLIENT_SECRET="your-client-secret"
export DB_PASSWORD="your-mysql-password"
cd backend
mvn spring-boot:run
```

Windows PowerShell:

```powershell
$env:GOOGLE_CLIENT_ID="your-client-id"
$env:GOOGLE_CLIENT_SECRET="your-client-secret"
$env:DB_PASSWORD="your-mysql-password"
cd backend
mvn spring-boot:run
```

Hibernate runs with `ddl-auto=validate`: the SQL scripts are the source of truth for the schema. Never commit real secrets.

### 4. Frontend (http://localhost:5173)

```bash
cd frontend
npm install
npm run dev
```

`frontend/.env` holds `VITE_API_BASE_URL=http://localhost:8080`. The dev server must stay on port 5173 (CORS and the OAuth redirect depend on it).

### 5. Use it

Open <http://localhost:5173> and click **Sign in with Google**. To demo both roles at once, use two browser profiles (or one normal and one incognito window) so the two sessions do not overwrite each other.

---

## Roles and test accounts

Google only proves *who* you are. The backend then looks the email up in its own tables:

| Google email found in | Role | After login | Can do |
|---|---|---|---|
| `Employees`, department **Estate** | `ADMIN` | `/rooms` | List, filter, allocate, modify, deallocate |
| `Students` | `USER` | `/my-room` | View own room only |
| `Employees`, any other department | rejected | login page (`not_authorized`) | nothing |
| neither table | rejected | login page (`account_not_registered`) | nothing |


---

## Database design

Only the classes needed for this use case are modelled.

```
Departments ( department_id PK, name UNIQUE, capacity )
Employees   ( employee_id PK, first_name, last_name, email UNIQUE, title, photograph_path,
              department_id FK -> Departments )
Students    ( student_id PK, roll_number UNIQUE, first_name, last_name, email UNIQUE, photograph_path )
Hostel      ( id PK, name, floor, room_number,
              student_id FK -> Students  UNIQUE, NULLABLE,  version,
              UNIQUE (name, room_number) )
```

- One row of `Hostel` is one room. **`student_id` is NULL when the room is available.**
- `UNIQUE (student_id)` guarantees one room per student; `UNIQUE (name, room_number)` prevents duplicate rooms.
- `ON DELETE SET NULL` frees the room if a student is removed.
- `version` supports optimistic locking.

The full class diagram, OR mapping and script listings are in [`docs/Deliverable2_Database_Design.pdf`](docs/Deliverable2_Database_Design.pdf).

---

## REST API

| Method and path | Role | Description |
|---|---|---|
| `GET /api/auth/me` | any logged in | Current user: `{email, name, role}` (401 if not logged in) |
| `POST /api/auth/logout` | any logged in | End the session (send `X-XSRF-TOKEN`) |
| `GET /api/rooms` | ADMIN | List rooms. Query: `availability` (`ALL`/`AVAILABLE`/`ALLOCATED`), `floor`, `hostelName`, `search`, `page`, `size` |
| `POST /api/rooms/allocate` | ADMIN | Body `{roomId, studentId}` |
| `PUT /api/rooms/modify` | ADMIN | Body `{roomId, newStudentId}` (replace occupant) **or** `{roomId, targetRoomId}` (move occupant) |
| `DELETE /api/rooms/{roomId}/allocation` | ADMIN | Deallocate a room |
| `GET /api/rooms/hostels` | ADMIN | Hostel names for the filter |
| `GET /api/rooms/floors` | ADMIN | Floors for the filter |
| `GET /api/students/unallocated?search=` | ADMIN | Students with no room (max 50) |
| `GET /api/rooms/my-room` | USER | The student's own room (404 `NO_ROOM_ALLOCATED` if none) |

All state-changing requests (POST, PUT, DELETE) must carry the CSRF header; the frontend's axios client does this automatically.

---

## Error handling

Every error returns the same JSON shape:

```json
{
  "timestamp": "2026-12-05T10:15:30Z",
  "status": 409,
  "error": "ROOM_ALREADY_OCCUPIED",
  "message": "Room 101 in Kaveri Hostel is already occupied.",
  "path": "/api/rooms/allocate"
}
```

| Status | Error codes |
|---|---|
| 400 | `INVALID_REQUEST`, `VALIDATION_FAILED` (with `fieldErrors`), `MALFORMED_REQUEST`, `INVALID_PARAMETER`, `MISSING_PARAMETER` |
| 401 | `UNAUTHENTICATED` |
| 403 | `ACCESS_DENIED`, `CSRF_TOKEN_INVALID` |
| 404 | `ROOM_NOT_FOUND`, `STUDENT_NOT_FOUND`, `NO_ROOM_ALLOCATED`, `NOT_FOUND` |
| 405 | `METHOD_NOT_ALLOWED` |
| 409 | `ROOM_ALREADY_OCCUPIED`, `STUDENT_ALREADY_ALLOCATED`, `ROOM_NOT_OCCUPIED`, `CONCURRENT_UPDATE`, `DATA_CONFLICT` |
| 500 | `INTERNAL_ERROR` (unexpected only; details are logged server-side, not returned) |

---

## Troubleshooting

| Problem | Fix |
|---|---|
| Google shows `redirect_uri_mismatch` | The redirect URI in Google Console must be exactly `http://localhost:8080/login/oauth2/code/google` |
| Google says the app is not verified / access blocked | Add the account as a **Test user** on the consent screen |
| Backend fails at startup: schema validation error | Run the three SQL scripts in order; the database must be `hostel_db` |
| Backend fails at startup: Google client id missing | Set `GOOGLE_CLIENT_ID` and `GOOGLE_CLIENT_SECRET` before starting |
| Login returns to the login page with an error | `account_not_registered`: the email is not in `Employees` / `Students`. `not_authorized`: employee is not in the Estate department |
| 403 `CSRF_TOKEN_INVALID` on POST / PUT / DELETE | Check the `XSRF-TOKEN` cookie exists for `localhost`; axios must be 1.6 or newer |
| CORS error in the browser console | `FRONTEND_URL` must exactly equal the page origin; open the app on `localhost`, not `127.0.0.1` |
| Logged in but sent back to login | Open `http://localhost:8080/api/auth/me` in the same browser; a 401 means the session cookie is not being kept |
| Windows "Application Control policy has blocked this file" on `npm run dev` | Add the WASM overrides below to `frontend/package.json`, delete `node_modules` and `package-lock.json`, run `npm install` again (or run the frontend in WSL) |

```json
"overrides": {
  "rollup": "npm:@rollup/wasm-node@^4.24.0",
  "esbuild": "npm:esbuild-wasm@0.21.5"
}
```

---

## Documentation

- [`docs/Deliverable2_Database_Design.pdf`](docs/Deliverable2_Database_Design.pdf): conceptual design (class diagram), logical design (OR mapping) and implementation scripts
- [`docs/Project_Report_Hostel_Room_Allocation.pdf`](docs/Project_Report_Hostel_Room_Allocation.pdf): detailed report covering database, backend, frontend, security, test plan and viva change map

---

## Notes

- Room swapping between two students is use case 7.2 and is not part of this project; the `Hostel` table is shared, so nothing here conflicts with it.
- The configuration is for local development. A production deployment would need HTTPS, secure cookies and a published OAuth consent screen.
