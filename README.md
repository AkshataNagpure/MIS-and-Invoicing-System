# MIS and Invoicing System

A full-stack web application developed using **Java, Spring Boot, React, and MySQL** to manage user authentication and administrative business operations through a centralized platform.

The application provides secure, role-based access and supports business hierarchy management:

**Group → Chain → Brand → Zone**

It also includes Estimate Management for creating, maintaining, and tracking service estimates associated with business entities.

## Live Application

| Component | URL |
|---|---|
| Frontend | [MIS and Invoicing System](https://mis-and-invoicing-system-lake.vercel.app) |
| Backend | [Spring Boot API](https://codeb-mis-backend.onrender.com) |
| API Base URL | [Production API](https://codeb-mis-backend.onrender.com/api) |
| Health Check | [Backend Health](https://codeb-mis-backend.onrender.com/api/health) |
| Source Code | [GitHub Repository](https://github.com/AkshataNagpure/MIS-and-Invoicing-System) |

### Deployment Status

| Assignment | Module | Status |
|---|---|---|
| 1 | Authentication | Deployed |
| 2 | Group Management | Deployed |
| 3 | Chain Management | Deployed |
| 4 | Brand Management | Deployed |
| 5 | Zone Management | Deployed |
| 6 | Estimate Management | Deployed |
| 7 | Invoice Management | Implemented (local verification pending deployment approval) |

## Features

- JWT-based authentication and role-based authorization.
- Separate Admin and Sales Person dashboards.
- User registration, email verification, and password recovery.
- User account management.
- Hierarchical Group, Chain, Brand, and Zone management.
- Service estimate creation and management.
- Cascading dropdowns based on business relationships.
- Form validation and duplicate record prevention.
- Record activation and deactivation.
- Relationship-based restrictions to maintain data integrity.
- REST API integration between frontend and backend.
- Responsive user interface.

## Application Modules

| Assignment | Module | Description |
|---|---|---|
| 1 | Authentication | Handles user registration, login, email verification, password recovery, and user management. |
| 2 | Group Management | Allows administrators to create, view, update, activate, and deactivate Groups. |
| 3 | Chain Management | Manages Chains associated with existing Groups. |
| 4 | Brand Management | Manages Brands associated with Chains. |
| 5 | Zone Management | Manages Zones associated with Brands. |
| 6 | Estimate Management | Allows administrators to create, view, update, filter, activate, and deactivate service estimates. |
| 7 | Invoice Management | Generates invoices from estimates with partial/full payment tracking, Chain GSTN lookup, PDF export, and Brevo email delivery. |

For detailed functionality, workflows, validation scenarios, and screenshots, refer to the respective End-User Guide for each assignment in the [Documentation](#documentation) section.

## Technology Stack

| Category | Technologies |
|---|---|
| Backend | Java 21, Spring Boot 3.3.5 |
| Backend Security | Spring Security, JWT, BCrypt |
| Persistence | Spring Data JPA, Hibernate |
| Frontend | React 19, Vite, JavaScript |
| UI | Bootstrap 5, Lucide React |
| Database | MySQL (local), TiDB (production) |
| API Communication | REST APIs, Axios |
| Email Service | Brevo Transactional Email API |
| Backend Build | Maven Wrapper |
| Frontend Build | npm |
| Frontend Hosting | Vercel |
| Backend Hosting | Render |
| Version Control | Git, GitHub |

## Architecture

The application follows a client-server architecture with separate frontend, backend, database, and email service components.

```text
                 React + Vite
                   Frontend
                      |
                      | HTTP / REST APIs
                      | Axios
                      |
                 Spring Boot
                   Backend
                      |
              Spring Security + JWT
                      |
               Business Services
                      |
               Spring Data JPA
                      |
              MySQL / TiDB Database

                 Spring Boot
                      |
                Brevo Email API
              (Transactional Emails)
```

**Frontend:** Handles the user interface, navigation, forms, and communication with backend APIs.

**Backend:** Handles business logic, request validation, authentication, and authorization.

**Database:** Stores user accounts and business management information.

**Email Service:** Handles transactional emails for verification and password recovery.

## Project Structure

```text
MIS-and-Invoicing-System/
│
├── mis-frontend/
│   ├── public/
│   ├── src/
│   ├── .env.example
│   ├── package.json
│   ├── package-lock.json
│   ├── vite.config.js
│   └── vercel.json
│
├── mis-backend/
│   ├── .mvn/
│   ├── src/
│   │   ├── main/
│   │   └── test/
│   ├── .env.example
│   ├── Dockerfile
│   ├── mvnw
│   ├── mvnw.cmd
│   └── pom.xml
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
│   ├── Assignment-5/
│   │   └── End-User-Guide.md
│   ├── Assignment-6/
│   │   └── End-User-Guide.md
│   ├── Assignment-7/
│   │   └── End-User-Guide.md
│   └── Screenshots/
│
├── .gitignore
├── render.yaml
└── README.md
```

*This is a high-level representation of the project structure. Refer to the repository for the complete source code and package organization.*

## Prerequisites

Install the following software before running the application locally:

| Software | Version |
|---|---|
| Java JDK | 21 |
| Node.js | 20 or newer |
| npm | Included with Node.js |
| MySQL Server | 8 or compatible |
| Git | Latest stable version |

Maven is included through Maven Wrapper, so a separate Maven installation is not required.

## Local Development Setup

Follow these steps to run the frontend and backend locally.

### 1. Clone the Repository

Open a terminal and execute:

```bash
git clone https://github.com/AkshataNagpure/MIS-and-Invoicing-System.git

cd MIS-and-Invoicing-System
```

### 2. Configure the Database

Start MySQL Server and create the application database:

```sql
CREATE DATABASE codeb_mis
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
```

The local backend should connect to the `codeb_mis` database.

Apply the required SQL migration scripts or schema changes before running modules that depend on newly introduced tables.

**Note:** The MySQL table named `groups` should be enclosed in backticks when used in SQL queries.

```sql
SELECT * FROM `groups`;
```

### 3. Configure Environment Variables

The project provides environment templates:

- Backend: `mis-backend/.env.example`
- Frontend: `mis-frontend/.env.example`

Configure the required variables for your local environment. Do not commit actual credentials, API keys, or secret values.

Example PowerShell configuration for the backend:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/codeb_mis"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "<your-mysql-password>"
$env:JWT_SECRET = "<your-jwt-secret>"
$env:FRONTEND_URL = "http://localhost:5173"
```

For Brevo email integration:

```powershell
$env:BREVO_API_KEY = "<your-brevo-api-key>"
$env:BREVO_FROM_EMAIL = "<your-verified-sender-email>"
```

These examples assume the backend configuration uses the environment variable names shown. Verify them against the actual backend configuration and `.env.example` files.

For the frontend, configure the API base URL using the variable expected by the frontend source code.

Example:

```env
VITE_API_BASE_URL=http://localhost:8080/api
```

### 4. Start the Backend

Open a terminal in the project root and execute:

```powershell
.\mis-backend\mvnw.cmd -f .\mis-backend\pom.xml spring-boot:run
```

The Spring Boot backend will start at:

`http://localhost:8080`

Backend health check:

`http://localhost:8080/api/health`

### 5. Start the Frontend

Open a second terminal:

```bash
cd mis-frontend
```

Install the project dependencies:

```bash
npm install
```

Start the Vite development server:

```bash
npm run dev
```

The React frontend will start at:

`http://localhost:5173`

### 6. Access the Application

Open the frontend URL in your browser:

[http://localhost:5173](http://localhost:5173)

Log in using an authorized application account.

### Local Application URLs

| Component | URL |
|---|---|
| Frontend | [http://localhost:5173](http://localhost:5173) |
| Backend | [http://localhost:8080](http://localhost:8080) |
| API Base URL | [http://localhost:8080/api](http://localhost:8080/api) |
| Health Check | [http://localhost:8080/api/health](http://localhost:8080/api/health) |

Keep both frontend and backend services running during local development. Ensure that the frontend API configuration or Vite proxy points to the local backend.

## Production Environment

The production application uses separate hosting services for the frontend and backend.

| Component | Platform | Purpose |
|---|---|---|
| Frontend | Vercel | Hosts the React production application. |
| Backend | Render | Hosts the Spring Boot REST API. |
| Database | TiDB | Stores production application data. |
| Email Service | Brevo | Handles transactional emails. |

### Frontend Deployment

The React application is hosted on Vercel.

**Production URL:**

[https://mis-and-invoicing-system-lake.vercel.app](https://mis-and-invoicing-system-lake.vercel.app)

The production frontend communicates with the deployed backend using the production API URL.

Example production configuration:

```env
VITE_API_BASE_URL=https://codeb-mis-backend.onrender.com/api
```

### Backend Deployment

The Spring Boot application is hosted on Render.

**Production URL:**

[https://codeb-mis-backend.onrender.com](https://codeb-mis-backend.onrender.com)

Configure the required production environment variables in Render, including:

- Database connection URL and credentials.
- JWT secret.
- Frontend URL.
- Brevo API key.
- Verified sender email address.

### Database Deployment

The production environment uses the hosted TiDB database configured for the backend.

Local MySQL and production TiDB are separate environments. Database schema changes and migrations must be applied to the appropriate environment before deploying dependent functionality.

**Important:** Never commit production credentials, database passwords, or API keys to the GitHub repository.

## Authentication and Authorization

The application uses JWT-based authentication and role-based authorization.

| Role | Permissions |
|---|---|
| ADMIN | Access to the administrative dashboard, user management, and authorized management modules. |
| SALES_PERSON | Access to the Sales Person dashboard and permitted functionality. |

Protected backend endpoints require a valid JWT token.

Example HTTP request header:

```http
Authorization: Bearer <jwt-token>
```

Authorization is enforced at the backend. Frontend route protection alone is not sufficient to secure application resources.

## Testing and Build

### Backend Tests

Run all backend tests from the project root:

```powershell
.\mis-backend\mvnw.cmd -f .\mis-backend\pom.xml test
```

Run a clean test:

```powershell
.\mis-backend\mvnw.cmd -f .\mis-backend\pom.xml clean test
```

### Frontend Linting

Run from the frontend directory:

```bash
cd mis-frontend

npm run lint
```

### Frontend Production Build

```bash
npm run build
```

The production build is generated in the `dist/` directory.

## Documentation

Each assignment has a separate End-User Guide containing detailed module functionality, user workflows, validation scenarios, and screenshots.

| Assignment | Module | End-User Guide |
|---|---|---|
| 1 | Authentication | [View Guide](documentation/Assignment-1/End-User-Guide.md) |
| 2 | Group Management | [View Guide](documentation/Assignment-2/End-User-Guide.md) |
| 3 | Chain Management | [View Guide](documentation/Assignment-3/End-User-Guide.md) |
| 4 | Brand Management | [View Guide](documentation/Assignment-4/End-User-Guide.md) |
| 5 | Zone Management | [View Guide](documentation/Assignment-5/End-User-Guide.md) |
| 6 | Estimate Management | [View Guide](documentation/Assignment-6/End-User-Guide.md) |
| 7 | Invoice Management | [View Guide](documentation/Assignment-7/End-User-Guide.md) |

All assignment screenshots are maintained centrally in:

`documentation/Screenshots/`

Refer to the respective End-User Guide for step-by-step instructions and relevant application screenshots.

## Version Control

The project uses Git and GitHub for source code management.

Check the working tree:

```bash
git status
```

Stage changes:

```bash
git add .
```

Commit changes:

```bash
git commit -m "Describe your changes"
```

Push changes to the main branch:

```bash
git push origin main
```

Ensure that `.gitignore` excludes:

- Environment files containing actual credentials.
- Database passwords and connection secrets.
- JWT signing secrets.
- Brevo API keys.
- Dependency folders such as `node_modules/`.
- Generated build folders such as `dist/` and `target/`.

---

## Project Links

| Resource | Link |
|---|---|
| GitHub Repository | [MIS and Invoicing System](https://github.com/AkshataNagpure/MIS-and-Invoicing-System) |
| Live Frontend | [Open Application](https://mis-and-invoicing-system-lake.vercel.app) |
| Live Backend | [Spring Boot API](https://codeb-mis-backend.onrender.com) |
| Backend Health | [Health Check](https://codeb-mis-backend.onrender.com/api/health) |

---

**Project:** MIS and Invoicing System

**Backend:** Java 21, Spring Boot 3.3.5

**Frontend:** React 19, Vite, Bootstrap 5

**Database:** MySQL / TiDB

**Authentication:** Spring Security, JWT, BCrypt

**Email Service:** Brevo Transactional Email API

