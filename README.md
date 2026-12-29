# MIS and Invoicing System

A full-stack web application developed using **Java, Spring Boot, React.js, and MySQL** to manage user authentication and administrative business operations through a centralized platform.

The application provides secure, role-based access and supports business hierarchy management:

**Group → Chain → Brand → Zone**

It also includes Estimate Management for creating and maintaining service estimates and Invoice Management for generating invoices, recording partial and full payments, tracking outstanding balances, generating PDF invoices, and delivering invoices through email using **Brevo Transactional Email API**.

## Live Application

| Component | URL |
|---|---|
| Frontend | [MIS and Invoicing System](https://mis-and-invoicing-system-lake.vercel.app/) |
| Backend | [Spring Boot API](https://codeb-mis-backend.onrender.com/) |
| API Base URL | [Production API](https://codeb-mis-backend.onrender.com/api) |
| Health Check | [Backend Health](https://codeb-mis-backend.onrender.com/api/health) |
| Source Code | [GitHub Repository](https://github.com/AkshataNagpure/MIS-and-Invoicing-System) |

## Project Overview

The system manages business information through a hierarchical structure:

**Group → Chain → Brand → Zone**

Each module is integrated with the relevant business data to maintain consistency across estimates, invoices, and payment records.

## Key Features

- JWT-based authentication and role-based authorization.
- Separate Admin and Sales Person dashboards.
- User registration, email verification, and password recovery.
- User account management, including activation and deactivation.
- Hierarchical Group, Chain, Brand, and Zone management.
- Cascading dropdowns based on business relationships.
- Service estimate creation and management.
- Automatic estimate amount calculations.
- Form validation and duplicate record prevention.
- Relationship-based restrictions to maintain data integrity.
- Invoice generation against existing estimates.
- Sequential invoice number generation.
- Recording new partial and full payments.
- Automatic cumulative payment and outstanding balance calculation.
- GSTIN details retrieved from the associated Chain.
- Invoice PDF preview and download.
- Transactional email delivery using Brevo.
- Invoice search, filtering, updating, and deletion.
- REST API integration between frontend and backend.
- Responsive user interface.

## Application Modules and End-User Documentation

The project is divided into seven assignments. Each assignment has a separate End-User Guide containing detailed module functionality, workflows, validation scenarios, and application screenshots.

| Assignment | Module | Description | Documentation |
|---|---|---|---|
| 1 | Authentication and User Management | Handles user registration, login, email verification, password recovery, JWT authentication, and user management. | [View End-User Guide](documentation/Assignment-1/End-User-Guide.md) |
| 2 | Group Management | Allows administrators to create, view, update, activate, and deactivate Groups. | [View End-User Guide](documentation/Assignment-2/End-User-Guide.md) |
| 3 | Chain Management | Manages Chains associated with Groups, including GSTIN details, validation, and activation status. | [View End-User Guide](documentation/Assignment-3/End-User-Guide.md) |
| 4 | Brand Management | Manages Brands associated with Chains, including Group and Chain relationships, filtering, and status management. | [View End-User Guide](documentation/Assignment-4/End-User-Guide.md) |
| 5 | Zone/Subzone Management | Manages Zones associated with Brands and maintains the Group–Chain–Brand–Zone hierarchy. | [View End-User Guide](documentation/Assignment-5/End-User-Guide.md) |
| 6 | Estimate Management | Allows administrators to create, view, update, filter, activate, and deactivate service estimates with automatic amount calculations. | [View End-User Guide](documentation/Assignment-6/End-User-Guide.md) |
| 7 | Invoice Management | Generates invoices from estimates, records partial and full payments, calculates outstanding balances, retrieves Chain GSTIN details, generates PDFs, and delivers invoices through Brevo. | [View End-User Guide](documentation/Assignment-7/End-User-Guide.md) |

## Technology Stack

### Frontend

| Technology | Purpose |
|---|---|
| React 19 | User interface development |
| Vite | Frontend development and build tool |
| JavaScript (ES6+) | Application logic |
| Bootstrap 5 | Responsive UI styling |
| Lucide React | Interface icons |
| Axios | REST API communication |
| React Router | Client-side navigation |

### Backend

| Technology | Purpose |
|---|---|
| Java 21 | Backend development |
| Spring Boot 3.3.5 | REST API development |
| Spring Security | Authentication and authorization |
| JWT | Token-based authentication |
| BCrypt | Password hashing |
| Spring Data JPA | Database operations |
| Hibernate | Object-relational mapping |
| Maven Wrapper | Backend build and dependency management |

### Database and External Services

| Technology | Purpose |
|---|---|
| MySQL | Local relational database |
| TiDB | Production database |
| Brevo Transactional Email API | Email verification, password recovery, and invoice email delivery |
| PDF Generation | Invoice PDF creation, preview, and download |

### Development and Deployment Tools

| Tool | Purpose |
|---|---|
| Git | Version control |
| GitHub | Source code hosting |
| npm | Frontend dependency management |
| Vercel | Frontend hosting |
| Render | Backend hosting |

## System Architecture

The application follows a client-server architecture with separate frontend, backend, database, PDF generation, and external email service components.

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
                 MySQL / TiDB
                        |
              ---------------------
              |                   |
        PDF Generation       Brevo Email API
                                  |
                         Transactional Emails
```

**Frontend:** Handles the user interface, navigation, forms, and communication with backend APIs.

**Backend:** Handles business logic, request validation, authentication, and authorization.

**Database:** Stores user accounts, business information, estimates, invoices, and payment records.

**PDF Generation:** Generates invoice documents for preview and download.

**Email Service:** Uses Brevo Transactional Email API to deliver application emails, including verification emails, password recovery emails, and invoices.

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

Configure the required variables for your local environment.

Do not commit actual credentials, API keys, or secret values.

Example PowerShell configuration for the backend:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/codeb_mis"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "<your-mysql-password>"
$env:JWT_SECRET = "<your-jwt-secret>"
$env:FRONTEND_URL = "http://localhost:5173"
```

**Brevo Email Integration**

Configure the following environment variables to enable transactional email delivery:

```powershell
$env:BREVO_API_KEY = "<your-brevo-api-key>"
$env:BREVO_FROM_EMAIL = "<your-verified-sender-email>"
```

The sender email address must be verified with Brevo.

Verify all environment variable names against the actual backend configuration and `.env.example` files.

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
| Email Service | Brevo | Handles transactional email delivery. |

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

The backend uses environment variables configured in Render for database connectivity, authentication, frontend communication, and email delivery.

### Database Deployment

The production environment uses the hosted TiDB database configured for the backend.

Local MySQL and production TiDB are separate environments. Database schema changes and migrations must be applied to the appropriate environment before deploying dependent functionality.

### Email Service Configuration

Brevo is used for transactional email delivery.

The backend requires:

- `BREVO_API_KEY`
- `BREVO_FROM_EMAIL`

The sender email address must be verified with Brevo. Keep the API key securely configured as an environment variable rather than storing it in source code.

**Important:** Never commit production credentials, database passwords, JWT secrets, or API keys to the GitHub repository.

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

## Project Links

| Resource | Link |
|---|---|
| GitHub Repository | [MIS and Invoicing System](https://github.com/AkshataNagpure/MIS-and-Invoicing-System) |
| Live Frontend | [Open Application](https://mis-and-invoicing-system-lake.vercel.app/) |
| Live Backend | [Spring Boot API](https://codeb-mis-backend.onrender.com/) |
| Backend Health | [Health Check](https://codeb-mis-backend.onrender.com/api/health) |

## Conclusion

The MIS and Invoicing System brings user authentication, business hierarchy management, estimate preparation, invoice generation, and payment tracking together in one application. Its modular architecture provides an organized approach to managing business operations through a centralized platform.


## Author

**Akshata Nagpure**

- GitHub: [AkshataNagpure](https://github.com/AkshataNagpure)
- LinkedIn: [Akshata Nagpure](https://linkedin.com/in/akshata-nagpure)

**Project:** MIS and Invoicing System

**Backend:** Java 21, Spring Boot 3.3.5

**Frontend:** React 19, Vite, Bootstrap 5

**Database:** MySQL / TiDB

**Authentication:** Spring Security, JWT, BCrypt

**Email Service:** Brevo Transactional Email API
