# MIS and Invoicing System

The **MIS and Invoicing System** is a full-stack internship project developed using Java, Spring Boot, React, and MySQL.

The project currently includes two implemented assignments:

- **Assignment 1 – Authentication Module:** User registration, login, JWT authentication, role-based access, email verification, password recovery, and account activation/deactivation.
- **Assignment 2 – Group Management:** Create, view, update, activate, and deactivate customer groups with database validation and Chain relationship checks.

The application provides separate dashboards and protected functionality for Admin and Sales Person users.

## Live Deployment

| Component | URL |
|---|---|
| Frontend Application | [Open Application](https://mis-and-invoicing-system-lake.vercel.app) |
| Backend API | [Backend URL](https://codeb-mis-backend.onrender.com) |
| API Base URL | https://codeb-mis-backend.onrender.com/api |
| Backend Health Check | [Check Backend Health](https://codeb-mis-backend.onrender.com/api/health) |
| GitHub Repository | [MIS and Invoicing System](https://github.com/AkshataNagpure/MIS-and-Invoicing-System) |

### Application Pages

| Page | URL |
|---|---|
| Login | https://mis-and-invoicing-system-lake.vercel.app/login |
| Registration | https://mis-and-invoicing-system-lake.vercel.app/register |
| Email Verification | https://mis-and-invoicing-system-lake.vercel.app/verify-email |
| Forgot Password | https://mis-and-invoicing-system-lake.vercel.app/forgot-password |
| Reset Password | https://mis-and-invoicing-system-lake.vercel.app/reset-password |
| Admin Dashboard | https://mis-and-invoicing-system-lake.vercel.app/admin/dashboard |
| Sales Person Dashboard | https://mis-and-invoicing-system-lake.vercel.app/sales/dashboard |
| Group Management | https://mis-and-invoicing-system-lake.vercel.app/admin/groups |
| Chain / Company Management | https://mis-and-invoicing-system-lake.vercel.app/admin/chains |

**Note:** Dashboard pages require authentication. Email verification and password reset pages require valid tokens.

## Features

### Assignment 1 – Authentication Module

- User registration.
- User login and logout.
- JWT-based authentication.
- Role-based access control.
- Admin Dashboard.
- Sales Person Dashboard.
- Email verification.
- Forgot password and reset password.
- Secure password hashing using BCrypt.
- Admin user management.
- Sales Person account activation and deactivation.
- Protected backend APIs.

### Assignment 2 – Group Management

- Group Management Dashboard.
- Add new customer groups.
- Automatically generated Group IDs.
- View active and inactive groups.
- Display total group count and active group count.
- Update existing group names.
- Validate mandatory group names.
- Prevent duplicate group names.
- Activate inactive groups.
- Deactivate active groups using soft deletion.
- Check Chain relationships before deactivation.
- Admin-only access to Group Management.

### Group Activation and Deactivation

The Group Management dashboard displays both active and inactive groups.

The Actions column provides:

- **Edit:** Update an existing group name.
- **Deactivate:** Change an active group to inactive.
- **Activate:** Change an inactive group to active.

Group records are not permanently deleted.

Before deactivation, the backend checks whether the group is associated with any Chain ID.

- If a Chain relationship exists, deactivation is blocked.
- If no Chain relationship exists, deactivation is allowed.

Reactivation updates the existing record and does not create a new group.

### Assignment 3 – Chain / Company Management

- Chain / Company Management Dashboard (`/admin/chains`) with sidebar navigation and responsive layout.
- Add, view, edit, activate, and softly deactivate Companies/Chains linked to existing Groups (`chains` table).
- Summary cards displaying **Total Groups** and **Total Chains** from backend APIs.
- Right-side **Filter by Group** panel (All Groups + dynamic Groups fetched from MySQL; collapses on mobile).
- Valid 15-character GSTIN format and case-insensitive uniqueness validation (including inactive Chain records).
- Active-Group-only dropdown when adding or changing a Company's Group.
- **Edit** and **Action** columns (**Deactivate** / **Activate** with confirmation dialogs, soft delete only, no permanent delete).
- **Note:** Brand-to-Chain deactivation protection is pending Assignment 4 (Brand Management does not exist yet).
- Admin-only access (`ADMIN`); `SALES_PERSON` and unauthenticated users are blocked.

## Technology Stack

### Backend

- Java 21
- Spring Boot 3.3.5
- Spring Security
- Spring Data JPA
- Spring Web / REST APIs
- Bean Validation
- JJWT
- BCrypt
- Brevo Transactional Email API
- Maven
- MySQL

### Frontend

- React 19
- Vite
- JavaScript
- React Router DOM
- Axios
- Bootstrap 5
- Lucide React
- Oxlint

### Deployment

- Vercel – Frontend hosting
- Render – Backend hosting
- MySQL – Database

## Project Structure

```text
CODEB-MIS/
│
├── mis-backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/codeb/mis/
│   │   │   └── resources/
│   │   │       ├── application.properties
│   │   │       └── db/migrations/
│   │   │           └── group_management_schema.sql
│   │   └── test/
│   │       └── java/com/codeb/mis/
│   │
│   ├── Dockerfile
│   ├── mvnw
│   └── mvnw.cmd
│
├── mis-frontend/
│   ├── src/
│   ├── public/
│   ├── .env.example
│   ├── package.json
│   ├── vite.config.js
│   └── vercel.json
│
├── documentation/
│   ├── Assignment-1/
│   │   └── End-User-Guide.md
│   │
│   ├── Assignment-2/
│   │   └── End-User-Guide.md
│   │
│   └── Screenshots/
│
├── render.yaml
└── README.md
```

## Prerequisites

Install the following software before running the project:

- JDK 21
- Node.js 20 or newer
- MySQL 8 or compatible
- Git
- VS Code or Eclipse
- MySQL Workbench (recommended)

Maven installation is optional because the backend includes Maven Wrapper scripts.

## Database Setup

Create the MySQL database:

```sql
CREATE DATABASE codeb_mis
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
```

Select the database:

```sql
USE codeb_mis;
```

### Users Table

The `users` table stores user account information.

| Field | Type | Description |
|---|---|---|
| `user_id` | INT, Primary Key | Unique user identifier |
| `full_name` | VARCHAR(100) | User's full name |
| `email` | VARCHAR(100), Unique | User email address |
| `password_hash` | VARCHAR(255) | BCrypt password hash |
| `role` | VARCHAR | User role: ADMIN or SALES_PERSON |
| `status` | VARCHAR | Account status: ACTIVE or INACTIVE |
| `email_verified` | BOOLEAN | Email verification status |
| `created_at` | TIMESTAMP | Account creation time |

### Group Table

The `` `groups` `` table stores customer group information.

| Field | Type | Description |
|---|---|---|
| `group_id` | INT, Primary Key, Auto Increment | Unique group identifier |
| `group_name` | VARCHAR(255), Unique, Not Null | Unique customer group name |
| `is_active` | BIT(1), Not Null | Indicates whether the group is active |
| `created_at` | DATETIME(6), Not Null | Group creation timestamp |
| `updated_at` | DATETIME(6), Not Null | Last modification timestamp |

**Important:** MySQL 8.0+ treats `GROUPS` as a reserved keyword. Database queries and JPA table mapping quote the table name (`` `groups` ``).

### Chain Relationship

The `chains` table maintains the relationship between Chains and Groups through `group_id`.

The relationship is:

`` `groups`.group_id `` → `chains.group_id`

Before deactivating a group, the backend checks whether any Chain record references that group.

- Groups linked to a Chain cannot be deactivated.
- Groups without a Chain relationship can be deactivated.

A separate Chain Management dashboard or Chain CRUD interface is not part of Assignment 2.

### Database Migration

Schema scripts are located in `mis-backend/src/main/resources/db/migrations/`:

- `rename_customer_groups_to_groups.sql` — safe, ordered migration replacing `customer_groups` with `` `groups` `` while preserving all Group IDs and `chains` records/relationships.
- `group_management_schema.sql` — fresh schema reference for `` `groups` `` and `chains`.
- `chain_management_schema.sql` — fresh schema / legacy `customer_chains` → `chains` script.

The intended final database structure contains:

- One `` `groups` `` table (no `customer_groups` table and no `normalized_name` column).
- One `chains` table referencing `` `groups`.group_id ``.
- Preserved existing Group and Chain records and IDs.
- A valid `fk_chains_group_id` foreign-key relationship.

**Important:** Back up the database before applying the migration. Hibernate's `ddl-auto=update` does not automatically migrate or rename existing tables. Verify the migration before starting the application.

Verification queries:

```sql
SHOW TABLES;

DESCRIBE `groups`;

SELECT * FROM `groups`;
```

Verify the Chain relationship:

```sql
SELECT
    TABLE_NAME,
    COLUMN_NAME,
    REFERENCED_TABLE_NAME,
    REFERENCED_COLUMN_NAME
FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'codeb_mis'
  AND TABLE_NAME = 'chains'
  AND COLUMN_NAME = 'group_id';
```

## Backend Environment Variables

Never commit real passwords, API keys, or JWT secrets.

| Variable | Required | Purpose |
|---|---|---|
| `SERVER_PORT` | No | Backend port; default 8080 |
| `DB_URL` | Yes | MySQL JDBC URL |
| `DB_USERNAME` | Yes | MySQL username |
| `DB_PASSWORD` | Yes | MySQL password |
| `JWT_SECRET` | Yes | Base64 JWT signing key |
| `JWT_EXPIRATION_SECONDS` | No | JWT lifetime; default 3600 seconds |
| `BOOTSTRAP_ADMIN_ENABLED` | No | Enables one-time admin creation |
| `ADMIN_BOOTSTRAP_NAME` | With bootstrap | Initial administrator name |
| `ADMIN_BOOTSTRAP_EMAIL` | With bootstrap | Initial administrator email |
| `ADMIN_BOOTSTRAP_PASSWORD` | With bootstrap | Initial administrator password |
| `FRONTEND_URL` | Recommended | Frontend base URL |
| `PASSWORD_RESET_EXPIRATION_MINUTES` | No | Password reset token lifetime |
| `EMAIL_VERIFICATION_EXPIRATION_MINUTES` | No | Email verification token lifetime |
| `BREVO_API_KEY` | For email | Brevo API key |
| `BREVO_FROM_EMAIL` | For email | Verified Brevo sender address |
| `BREVO_FROM_NAME` | No | Email sender display name |
| `BREVO_CONNECT_TIMEOUT_MS` | No | Brevo connection timeout |
| `BREVO_READ_TIMEOUT_MS` | No | Brevo response timeout |

The repository includes an environment variable template:

[Backend .env.example](mis-backend/.env.example)

### Generate a JWT Secret

Run the following PowerShell commands:

```powershell
$keyBytes = New-Object byte[] 32
$generator = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$generator.GetBytes($keyBytes)
$generator.Dispose()

$env:JWT_SECRET = [Convert]::ToBase64String($keyBytes)
```

Use the generated value as your JWT secret. Keep it private.

## Run the Project Locally

### 1. Clone the Repository

```powershell
git clone https://github.com/AkshataNagpure/MIS-and-Invoicing-System.git

cd MIS-and-Invoicing-System
```

### 2. Configure the Backend

Set the required environment variables in PowerShell:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/codeb_mis"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "<your-mysql-password>"
$env:JWT_SECRET = "<your-base64-jwt-key>"
```

Configure Brevo for email verification and password recovery:

```powershell
$env:BREVO_API_KEY = "<your-brevo-api-key>"
$env:BREVO_FROM_EMAIL = "<your-verified-sender-email>"
$env:BREVO_FROM_NAME = "MIS and Invoicing System"
$env:FRONTEND_URL = "http://localhost:5173"
```

The backend can start without Brevo credentials, but email-dependent operations require a valid API key and verified sender.

### 3. Start the Backend

From the project root:

```powershell
.\mis-backend\mvnw.cmd -f .\mis-backend\pom.xml spring-boot:run
```

Backend URL:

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

Frontend URL:

http://localhost:5173

The Vite development server proxies `/api` requests to the local Spring Boot backend.

## Initial Administrator Setup

There is no fixed production administrator password.

To create the first administrator, configure:

```powershell
$env:BOOTSTRAP_ADMIN_ENABLED = "true"
$env:ADMIN_BOOTSTRAP_NAME = "System Administrator"
$env:ADMIN_BOOTSTRAP_EMAIL = "admin@example.com"
$env:ADMIN_BOOTSTRAP_PASSWORD = "<unique-strong-admin-password>"
```

Start the backend.

After the administrator account is created, disable bootstrap:

```powershell
$env:BOOTSTRAP_ADMIN_ENABLED = "false"
```

The bootstrap process does not overwrite an existing administrator account.

## Authentication APIs

### Registration

```http
POST /api/auth/register
Content-Type: application/json
```

Example request:

```json
{
  "fullName": "Alex Morgan",
  "email": "alex@example.com",
  "password": "StrongPass1!",
  "confirmPassword": "StrongPass1!"
}
```

Public registration assigns the `SALES_PERSON` role.

### Login

```http
POST /api/auth/login
Content-Type: application/json
```

Example request:

```json
{
  "email": "alex@example.com",
  "password": "StrongPass1!"
}
```

Successful login returns a JWT token and user information.

### Email Verification

```http
POST /api/auth/verify-email
```

```http
POST /api/auth/resend-verification
```

### Password Recovery

```http
POST /api/auth/forgot-password
```

```http
POST /api/auth/reset-password
```

Password reset and email verification tokens are time-limited and single-use.

## Group Management APIs

All Group Management APIs require ADMIN authorization.

Send the JWT token in the request header:

```http
Authorization: Bearer <jwt-token>
```

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/groups` | Retrieve all groups |
| GET | `/api/groups/{groupId}` | Retrieve a group by ID |
| POST | `/api/groups` | Create a new group |
| PUT | `/api/groups/{groupId}` | Update a group |
| PATCH | `/api/groups/{groupId}/deactivate` | Deactivate a group |
| PATCH | `/api/groups/{groupId}/activate` | Activate a group |

**Note:** These routes should be kept in sync with the actual backend controller mappings.

### Group Management Rules

- Group names must be unique.
- Empty group names are not allowed.
- Group IDs are generated automatically.
- Newly created groups are active.
- Updating a group does not change its Group ID.
- Deactivation uses soft deletion.
- Reactivation updates the existing group record.
- Deactivation is blocked when a Chain relationship exists.
- Group records are not permanently deleted.

## Chain / Company Management APIs

All Chain / Company Management APIs require ADMIN authorization (`Authorization: Bearer <jwt-token>`).

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/admin/chains` | Retrieve all companies (optional `?groupId={id}` filter) |
| GET | `/api/admin/chains/summary` | Retrieve `totalGroups` and `totalChains` |
| GET | `/api/admin/chains/groups` | Retrieve groups for filter panel / dropdown (optional `?activeOnly=true`) |
| GET | `/api/admin/chains/{chainId}` | Retrieve a company by ID |
| POST | `/api/admin/chains` | Add a new company |
| PUT | `/api/admin/chains/{chainId}` | Update company details |
| PATCH | `/api/admin/chains/{chainId}/deactivate` | Deactivate a company (soft delete) |
| PATCH | `/api/admin/chains/{chainId}/activate` | Activate an inactive company |

## Authorization and Security

The application uses JWT authentication and role-based access control.

| Feature | ADMIN | SALES_PERSON |
|---|---|---|
| Login | Yes | Yes |
| Admin Dashboard | Yes | No |
| Sales Person Dashboard | Yes | Yes |
| User Management | Yes | No |
| Group Management | Yes | No |
| Chain / Company Management | Yes | No |

Security features include:

- BCrypt password hashing.
- JWT-based authentication.
- Role-based authorization.
- Protected backend APIs.
- Email verification.
- Secure password reset.
- Time-limited verification and reset tokens.
- Admin-only Group Management and Chain / Company Management operations.

Backend authorization is the authoritative access-control layer. Frontend route protection provides an additional security layer.

## Postman Testing

The APIs can be tested using Postman.

Recommended testing sequence:

1. Register a Sales Person account.
2. Verify the email using the verification link.
3. Log in and obtain a JWT token.
4. Test protected Sales Person APIs.
5. Log in as an administrator.
6. Test Admin Dashboard APIs.
7. Test user management.
8. Create a new group.
9. Test empty and duplicate group-name validation.
10. Update an existing group.
11. Test group activation and deactivation.
12. Test Chain-linked deactivation restrictions.

## Testing

### Backend Tests

Run the backend test suite:

```powershell
.\mis-backend\mvnw.cmd -f .\mis-backend\pom.xml test
```

Run a clean test build:

```powershell
.\mis-backend\mvnw.cmd -f .\mis-backend\pom.xml clean test
```

### Frontend Checks

```powershell
cd mis-frontend

npm run lint

npm run build
```

Run these commands before committing changes.

Tests using H2 and mocked Brevo responses do not replace testing against the actual MySQL database or a real email delivery test.

## Deployment

### Frontend – Vercel

The frontend is deployed on Vercel.

Configuration:

| Setting | Value |
|---|---|
| Root Directory | `mis-frontend` |
| Framework | Vite |
| Build Command | `npm run build` |
| Output Directory | `dist` |
| Environment Variable | `VITE_API_BASE_URL=https://<backend-host>/api` |

### Backend – Render

The backend is deployed on Render.

Configure the required environment variables:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_SECRET`
- `FRONTEND_URL`
- `BREVO_API_KEY`
- `BREVO_FROM_EMAIL`

Use a hosted MySQL database and configure database connectivity before deploying.

After deployment, verify the backend health endpoint and test the frontend against the deployed API.

## Frontend Environment Variables

The frontend environment template is available at:

[Frontend .env.example](mis-frontend/.env.example)

| Variable | Default | Purpose |
|---|---|---|
| `VITE_API_BASE_URL` | `/api` | Backend API base URL |
| `VITE_INACTIVITY_MINUTES` | `15` | Browser inactivity timeout |

For production, configure `VITE_API_BASE_URL` with the deployed backend API URL.

## Documentation

The project includes separate End-User Guides for each assignment.

### Assignment 1 – Authentication Module

[Open Assignment 1 End-User Guide](documentation/Assignment-1/End-User-Guide.md)

Covers:

- Registration.
- Login.
- Email verification.
- Forgot password.
- Reset password.
- Admin Dashboard.
- Sales Person Dashboard.
- User Management.

### Assignment 2 – Group Management

[Open Assignment 2 End-User Guide](documentation/Assignment-2/End-User-Guide.md)

Covers:

- Group Management Dashboard.
- Add Group.
- View Groups.
- Update Group.
- Activate Group.
- Deactivate Group.
- Chain relationship validation.
- Database overview.

### Assignment 3 – Chain / Company Management

[Open Assignment 3 End-User Guide](documentation/Assignment-3/End-User-Guide.md)

Covers:

- Chain Management Dashboard & sidebar navigation.
- Total Groups and Total Chains summary cards.
- Company list & Filter by Group panel.
- Add Company & GSTN validation.
- Edit Company.
- Soft deactivation, activation, and Brand relationship protection status (pending Assignment 4).
- Database overview & safe migration script (`chain_management_schema.sql`).

### Screenshots

All assignment screenshots are maintained in one shared folder:

`documentation/Screenshots/`

Screenshots are referenced from the corresponding End-User Guide using relative Markdown image paths.

## Git Commands

Check the current changes:

```powershell
git status
```

Stage the project changes:

```powershell
git add .
```

Commit:

```powershell
git commit -m "Update MIS authentication and Group Management"
```

Push to GitHub:

```powershell
git push origin main
```

Do not commit:

- `.env` files.
- Database passwords.
- JWT secrets.
- Brevo API keys.
- Administrator bootstrap passwords.

## Local Application URLs

| Component | Local URL |
|---|---|
| Frontend | http://localhost:5173 |
| Backend | http://localhost:8080 |
| Health Check | http://localhost:8080/api/health |
| Login | http://localhost:5173/login |
| Registration | http://localhost:5173/register |
| Forgot Password | http://localhost:5173/forgot-password |
| Email Verification | http://localhost:5173/verify-email |
| Admin Dashboard | http://localhost:5173/admin/dashboard |
| Sales Person Dashboard | http://localhost:5173/sales/dashboard |
| Group Management | http://localhost:5173/admin/groups |
| Chain / Company Management | http://localhost:5173/admin/chains |

---

**Project:** MIS and Invoicing System  
**Backend:** Java 21 and Spring Boot  
**Frontend:** React and Vite  
**Database:** MySQL