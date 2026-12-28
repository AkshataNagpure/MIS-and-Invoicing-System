# MIS and Invoicing System

A full-stack web application developed using **Java, Spring Boot, React, and MySQL** to manage user authentication and administrative business operations.

The system provides secure, role-based access and centralized management of Groups, Chains, and Brands through an administrative dashboard.

## Live Application

| Component | URL |
|---|---|
| Frontend | [MIS and Invoicing System](https://mis-and-invoicing-system-lake.vercel.app) |
| Backend | [Spring Boot API](https://codeb-mis-backend.onrender.com) |
| API Base URL | https://codeb-mis-backend.onrender.com/api |
| Health Check | [Backend Health](https://codeb-mis-backend.onrender.com/api/health) |
| Source Code | [GitHub Repository](https://github.com/AkshataNagpure/MIS-and-Invoicing-System) |

**Deployment status:** Assignments 1–3 are deployed. Assignment 4 (Brand Management) is implemented and tested locally; deployment is pending.

## Key Features

- JWT-based authentication and role-based authorization.
- Separate Admin and Sales Person dashboards.
- Email verification and password recovery using Brevo.
- User account management.
- Group, Chain, and Brand management.
- Data validation and duplicate prevention.
- Relationship-based deactivation restrictions.
- Responsive user interface.
- REST API integration between frontend and backend.

## Application Modules

| Module | Description |
|---|---|
| Authentication | Registration, login, email verification, password recovery, and user management. |
| Group Management | Create, update, view, activate, and deactivate Groups. |
| Chain Management | Manage Chains and their associated Groups. |
| Brand Management | Manage Brands associated with Chains. |

Detailed functionality and usage instructions are available in the individual End-User Guides under `documentation/`.

## Technology Stack

| Layer | Technologies |
|---|---|
| Backend | Java 21, Spring Boot 3.3.5, Spring Security, Spring Data JPA |
| Frontend | React 19, Vite, JavaScript, React Router DOM |
| UI | Bootstrap 5, Lucide React |
| Database | MySQL |
| Authentication | JWT, BCrypt |
| Email Service | Brevo Transactional Email API |
| API Communication | REST APIs, Axios |
| Build Tools | Maven Wrapper, npm |
| Frontend Hosting | Vercel |
| Backend Hosting | Render |
| Version Control | Git, GitHub |

## Architecture

The application follows a client-server architecture.

```text
          React + Vite Frontend
                   |
                   | Axios / REST API
                   |
             Spring Boot
                   |
          Spring Security + JWT
                   |
          Service / Business Logic
                   |
             Spring Data JPA
                   |
                MySQL
                   |
          Brevo Transactional Email
```

- **Frontend:** Handles the user interface, navigation, forms, and API communication.
- **Backend:** Handles business logic, validation, authentication, and authorization.
- **Database:** Stores application users and management records.
- **Email service:** Sends verification and password recovery emails through Brevo.

## Project Structure

```text
CODEB-MIS/
│
├── documentation/
│   ├── Assignment-1/
│   │   └── End-User-Guide.md
│   ├── Assignment-2/
│   │   └── End-User-Guide.md
│   ├── Assignment-3/
│   │   └── End-User-Guide.md
│   ├── Assignment-4/
│   │   └── End-User-Guide.md
│   └── Screenshots/
│
├── screenshots/
│
├── mis-backend/
│   ├── .mvn/
│   ├── .settings/
│   ├── src/
│   ├── target/
│   ├── .env.example
│   ├── Dockerfile
│   ├── mvnw
│   ├── mvnw.cmd
│   └── pom.xml
│
├── mis-frontend/
│   ├── public/
│   ├── src/
│   ├── dist/
│   ├── node_modules/
│   ├── .env.example
│   ├── package.json
│   ├── package-lock.json
│   ├── vite.config.js
│   └── vercel.json
│
├── .gitignore
├── render.yaml
└── README.md
```

## Database

The application uses MySQL for persistent data storage.

Main database entities:

| Entity | Responsibility |
|---|---|
| Users | User accounts, roles, and authentication details |
| Groups | Customer Group information |
| Chains | Chain information and Group association |
| Brands | Brand information and Chain association |

### Entity Relationships

```text
Group
  |
  | One-to-Many
  |
Chain
  |
  | One-to-Many
  |
Brand
```

A Chain belongs to a Group, and a Brand belongs to a Chain. These relationships are also checked when performing deactivation operations.

### Database Configuration

Create the database before starting the backend:

```sql
CREATE DATABASE codeb_mis
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
```

Use the database name `codeb_mis` in the backend configuration.

**Note:** The MySQL table name `groups` should be quoted with backticks in SQL queries:

```sql
SELECT * FROM `groups`;
```

Back up existing data before applying any database schema changes or migrations.

## Prerequisites

Install the following:

- JDK 21
- Node.js 20 or newer
- MySQL 8 or compatible version
- Git
- VS Code or Eclipse

Maven does not need to be installed separately because the project includes Maven Wrapper scripts.

## Environment Configuration

Environment templates:

- Backend: [`mis-backend/.env.example`](mis-backend/.env.example)
- Frontend: [`mis-frontend/.env.example`](mis-frontend/.env.example)

### Backend Configuration

Configure the required database and security variables:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/codeb_mis"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "<your-mysql-password>"
$env:JWT_SECRET = "<your-base64-jwt-secret>"
$env:FRONTEND_URL = "http://localhost:5173"
```

### Brevo Email Configuration

The application uses the **Brevo Transactional Email API** for:

- Email verification.
- Password recovery.

Configure the following backend environment variables:

```powershell
$env:BREVO_API_KEY = "<your-brevo-api-key>"
$env:BREVO_FROM_EMAIL = "<your-verified-sender-email>"
$env:FRONTEND_URL = "http://localhost:5173"
```

Use a verified sender address in Brevo. Keep API keys and credentials private.

### Frontend Configuration

For local development, configure the API base URL according to the frontend environment template.

Example:

```env
VITE_API_BASE_URL=http://localhost:8080/api
```

For production, use:

```env
VITE_API_BASE_URL=https://codeb-mis-backend.onrender.com/api
```

## Running Locally

### 1. Clone the Repository

```powershell
git clone https://github.com/AkshataNagpure/MIS-and-Invoicing-System.git

cd MIS-and-Invoicing-System
```

### 2. Configure MySQL

Create the `codeb_mis` database and configure the backend database credentials.

### 3. Start the Backend

From the project root:

```powershell
.\mis-backend\mvnw.cmd -f .\mis-backend\pom.xml spring-boot:run
```

Backend:

http://localhost:8080

Health check:

http://localhost:8080/api/health

### 4. Start the Frontend

Open another terminal:

```powershell
cd mis-frontend

npm install

npm run dev
```

Frontend:

http://localhost:5173

Ensure the Vite proxy or frontend API configuration points to the local Spring Boot backend.

## Authentication and Authorization

The application uses JWT authentication and role-based access control.

| Role | Access |
|---|---|
| ADMIN | Administrative dashboard, user management, and management modules |
| SALES_PERSON | Sales Person dashboard and permitted user functionality |

Protected backend endpoints require a valid JWT:

```http
Authorization: Bearer <jwt-token>
```

The backend enforces authorization independently of frontend route protection.

## Testing

### Backend

Run the backend tests:

```powershell
.\mis-backend\mvnw.cmd -f .\mis-backend\pom.xml test
```

Run a clean test:

```powershell
.\mis-backend\mvnw.cmd -f .\mis-backend\pom.xml clean test
```

### Frontend

```powershell
cd mis-frontend

npm run lint

npm run build
```

**Latest reported local verification for Assignment 4:** 61 backend tests passed, with no failures or skipped tests. Frontend linting and production build also completed successfully.

## Deployment

| Component | Platform | Deployment |
|---|---|---|
| Frontend | Vercel | Live |
| Backend | Render | Live |
| Database | MySQL | Hosted database |
| Transactional Emails | Brevo | Integrated |

### Production Configuration

The deployed frontend communicates with the backend using the production API URL.

The backend requires the appropriate environment variables for:

- MySQL database connectivity.
- JWT authentication.
- Frontend URL.
- Brevo email delivery.

Do not store production credentials in source code or commit them to GitHub.

## Documentation

Each assignment has a separate End-User Guide containing detailed workflows and screenshots.

| Assignment | Guide |
|---|---|
| Assignment 1 – Authentication | [End-User Guide](documentation/Assignment-1/End-User-Guide.md) |
| Assignment 2 – Group Management | [End-User Guide](documentation/Assignment-2/End-User-Guide.md) |
| Assignment 3 – Chain Management | [End-User Guide](documentation/Assignment-3/End-User-Guide.md) |
| Assignment 4 – Brand Management | [End-User Guide](documentation/Assignment-4/End-User-Guide.md) |

Screenshots are maintained in `documentation/Screenshots/` and referenced from the respective guides.

## Version Control

Check repository changes:

```powershell
git status
```

Stage changes:

```powershell
git add .
```

Commit:

```powershell
git commit -m "Update MIS and Invoicing System"
```

Push:

```powershell
git push origin main
```

Ensure the following are excluded from Git:

- Environment files containing secrets.
- Database passwords.
- JWT signing keys.
- Brevo API keys.
- Administrator credentials.

---

**Project:** MIS and Invoicing System  
**Backend:** Java 21 | Spring Boot  
**Frontend:** React | Vite  
**Database:** MySQL  
**Email Service:** Brevo Transactional Email API