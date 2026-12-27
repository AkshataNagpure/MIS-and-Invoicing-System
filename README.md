# MIS and Invoicing System Authentication

The MIS and Invoicing System is a full-stack internship project for management information and invoicing. This repository implements the authentication module: registration, login, JWT security, role-based dashboards, password recovery, email verification, account activation/deactivation, and protected API access.

The invoicing modules are not part of this implementation.

## Live Deployment

- **Frontend Application:** https://mis-and-invoicing-system-lake.vercel.app
- **Backend API:** https://codeb-mis-backend.onrender.com
- **API Base URL:** https://codeb-mis-backend.onrender.com/api
- **Backend Health Check:** https://codeb-mis-backend.onrender.com/api/health

### Application Pages

- Login: https://mis-and-invoicing-system-lake.vercel.app/login
- Registration: https://mis-and-invoicing-system-lake.vercel.app/register
- Email Verification: https://mis-and-invoicing-system-lake.vercel.app/verify-email
- Forgot Password: https://mis-and-invoicing-system-lake.vercel.app/forgot-password
- Reset Password: https://mis-and-invoicing-system-lake.vercel.app/reset-password
- Admin Dashboard: https://mis-and-invoicing-system-lake.vercel.app/admin/dashboard
- Sales Person Dashboard: https://mis-and-invoicing-system-lake.vercel.app/sales/dashboard
- Group Management: https://mis-and-invoicing-system-lake.vercel.app/admin/groups

**Note:** Dashboard pages require authentication. Verification and reset-password pages require valid tokens.

## Technology

### Backend

- Java 21
- Spring Boot 3.3.5
- Spring Security
- Spring Data JPA
- Spring Web / REST
- Bean Validation
- JJWT
- BCrypt
- Brevo Transactional Email API (Spring RestClient)
- Maven
- MySQL

### Frontend

- React 19
- Vite
- JavaScript
- React Router DOM
- Axios
- Bootstrap 5
- Lucide React icons
- Oxlint

## Project structure

```text
CODEB-MIS/
├── mis-backend/
│   ├── src/main/java/com/codeb/mis/
│   ├── src/main/resources/application.properties
│   ├── src/test/java/com/codeb/mis/
│   ├── Dockerfile
│   └── mvnw.cmd
├── mis-frontend/
│   ├── src/
│   ├── .env.example
│   └── package.json
├── render.yaml
├── vercel.json
├── documentation/
│   ├── Assignment-1/
│   │   └── End-User-Guide.md
│   ├── Assignment-2/
│   │   └── End-User-Guide.md
│   └── Screenshots/
└── README.md
```

## Prerequisites

- JDK 21
- Node.js 20 or newer
- MySQL 8 or compatible
- Maven is optional because the backend includes `mvnw.cmd`
- A Brevo account with Transactional Email API enabled for verification and password-reset emails

## Database setup

Create the database:

```sql
CREATE DATABASE codeb_mis CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Hibernate uses `spring.jpa.hibernate.ddl-auto=update`. This is suitable for local development but not as a production migration strategy.

The `users` table stores:

| Field | Type | Purpose |
| --- | --- | --- |
| `user_id` | INT, primary key | User identifier |
| `full_name` | VARCHAR(100) | User display name |
| `email` | VARCHAR(100), unique | Login and email address |
| `password_hash` | VARCHAR(255) | BCrypt password hash |
| `role` | `ADMIN` or `SALES_PERSON` | Authorization role |
| `status` | `ACTIVE` or `INACTIVE` | Account status |
| `email_verified` | BOOLEAN | Email verification state |
| `created_at` | TIMESTAMP | Registration time |

The `customer_groups` table stores:

| Field | Type | Purpose |
| --- | --- | --- |
| `group_id` | BIGINT, primary key | Group identifier |
| `group_name` | VARCHAR(255), unique display name | Group name |
| `normalized_name` | VARCHAR(255), unique | Case-insensitive duplicate detection key |
| `is_active` | BOOLEAN | Active or inactive status |
| `created_at` | DATETIME | Creation time |
| `updated_at` | DATETIME | Last update time |

Hibernate creates or updates this table because `spring.jpa.hibernate.ddl-auto=update`. Groups are never permanently deleted; deactivation sets `is_active=false`.

Password reset and email verification tokens are stored separately with SHA-256 token hashes, expiry timestamps, and usage timestamps. Raw reset or verification tokens are not stored.

## Backend environment variables

Never commit real passwords or signing keys.

| Variable | Required | Default | Purpose |
| --- | --- | --- | --- |
| `SERVER_PORT` | No | `8080` | Backend HTTP port |
| `DB_URL` | Yes | `jdbc:mysql://localhost:3306/codeb_mis` | MySQL JDBC URL |
| `DB_USERNAME` | Yes | `root` | MySQL username |
| `DB_PASSWORD` | Yes | none | MySQL password |
| `JWT_SECRET` | Yes | none | Base64 key with at least 32 bytes |
| `JWT_EXPIRATION_SECONDS` | No | `3600` | JWT lifetime |
| `BOOTSTRAP_ADMIN_ENABLED` | No | `false` | Enables one-time admin creation |
| `ADMIN_BOOTSTRAP_NAME` | With bootstrap | none | Initial admin name |
| `ADMIN_BOOTSTRAP_EMAIL` | With bootstrap | none | Initial admin email |
| `ADMIN_BOOTSTRAP_PASSWORD` | With bootstrap | none | Initial admin password |
| `FRONTEND_URL` | Recommended | `http://localhost:5173` | Base URL used in emailed links |
| `PASSWORD_RESET_EXPIRATION_MINUTES` | No | `15` | Reset-link lifetime |
| `EMAIL_VERIFICATION_EXPIRATION_MINUTES` | No | `1440` | Verification-link lifetime |
| `BREVO_API_KEY` | For email | none | Brevo API key; sent using the `api-key` header |
| `BREVO_FROM_EMAIL` | For email | none | Verified sender email address in Brevo |
| `BREVO_FROM_NAME` | No | `MIS and Invoicing System` | Sender display name |
| `BREVO_CONNECT_TIMEOUT_MS` | No | `5000` | Brevo HTTP connection timeout |
| `BREVO_READ_TIMEOUT_MS` | No | `10000` | Brevo HTTP response timeout |

The repository includes [mis-backend/.env.example](<mis-backend/.env.example>) as a variable-name template.

## Generate a JWT key

PowerShell:

```powershell
$keyBytes = New-Object byte[] 32
$generator = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$generator.GetBytes($keyBytes)
$generator.Dispose()
$env:JWT_SECRET = [Convert]::ToBase64String($keyBytes)
```

## Run locally

Set the database, JWT, and Brevo variables in PowerShell. Do not paste real secrets into source files.

Example:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/codeb_mis"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "<your-mysql-password>"
$env:JWT_SECRET = "<your-base64-jwt-key>"
```

Start the backend:

```powershell
.\mis-backend\mvnw.cmd -f .\mis-backend\pom.xml spring-boot:run
```

Start the frontend in another terminal:

```powershell
Push-Location .\mis-frontend
npm install
npm run dev
Pop-Location
```

The Vite server proxies `/api` to `http://localhost:8080`. Open the URL printed by Vite, normally `http://localhost:5173`.

To send verification or reset emails, configure Brevo in the backend process:

```powershell
$env:BREVO_API_KEY = "<brevo-api-key>"
$env:BREVO_FROM_EMAIL = "verified-sender@example.com"
$env:BREVO_FROM_NAME = "MIS and Invoicing System"
$env:FRONTEND_URL = "http://localhost:5173"
```

The backend can start without Brevo credentials, but email-dependent operations return HTTP 503 until the API key and verified sender email are configured.

## Initial administrator

There is no fixed production administrator password. Create the first admin with environment variables:

```powershell
$env:BOOTSTRAP_ADMIN_ENABLED = "true"
$env:ADMIN_BOOTSTRAP_NAME = "System Administrator"
$env:ADMIN_BOOTSTRAP_EMAIL = "admin@example.com"
$env:ADMIN_BOOTSTRAP_PASSWORD = "<unique-strong-admin-password>"
.\mis-backend\mvnw.cmd -f .\mis-backend\pom.xml spring-boot:run
```

After the account is created, restart with:

```powershell
$env:BOOTSTRAP_ADMIN_ENABLED = "false"
```

The bootstrap does not overwrite an existing account.

## Public registration

```http
POST /api/auth/register
Content-Type: application/json
```

```json
{
  "fullName": "Alex Morgan",
  "email": "alex@example.com",
  "password": "StrongPass1!",
  "confirmPassword": "StrongPass1!"
}
```

Public registration always assigns `SALES_PERSON`, `ACTIVE`, and `emailVerified=false`. The password must:

- contain 8–72 characters
- contain uppercase and lowercase letters
- contain a number
- contain a symbol
- contain no more than 72 bytes when UTF-8 encoded

Duplicate email addresses return HTTP 409.

## Email verification

Public registration creates an expiring, single-use verification token. With Brevo configured, the backend sends an HTML email containing a link to `/verify-email?token=<token>`.

Configure the verified Brevo sender:

```powershell
$env:BREVO_API_KEY = "<brevo-api-key>"
$env:BREVO_FROM_EMAIL = "noreply@example.com"
$env:BREVO_FROM_NAME = "MIS and Invoicing System"
```

Verification endpoints:

```http
POST /api/auth/verify-email
POST /api/auth/resend-verification
```

```json
{"token":"<verification-token>"}
```

```json
{"email":"alex@example.com"}
```

Unverified users cannot log in. Invalid or expired verification tokens return HTTP 400.

The backend sends mail through `POST https://api.brevo.com/v3/smtp/email`. Email tokens and API keys are not written to application logs. If Brevo is not configured, email-dependent operations return HTTP 503; the application itself can still start.

## Login

```http
POST /api/auth/login
Content-Type: application/json
```

```json
{
  "email": "alex@example.com",
  "password": "StrongPass1!"
}
```

Successful login returns:

```json
{
  "token": "<jwt>",
  "tokenType": "Bearer",
  "expiresInSeconds": 3600,
  "user": {
    "userId": 1,
    "fullName": "Alex Morgan",
    "email": "alex@example.com",
    "role": "SALES_PERSON",
    "status": "ACTIVE",
    "emailVerified": true
  }
}
```

Invalid credentials return 401. Inactive accounts return 403. Unverified accounts return 403 until email verification succeeds.

## Password recovery

Forgot-password request:

```http
POST /api/auth/forgot-password
Content-Type: application/json
```

```json
{"email":"alex@example.com"}
```

The response is intentionally the same for known and unknown addresses. Configure Brevo and set `FRONTEND_URL` for known-account emails.

Reset request:

```http
POST /api/auth/reset-password
Content-Type: application/json
```

```json
{
  "token":"<reset-token>",
  "password":"NewStrongPass1!",
  "confirmPassword":"NewStrongPass1!"
}
```

Reset tokens expire after 15 minutes by default, can be used once, and are stored only as SHA-256 hashes.

Reset links are included only in the email and never in API responses or logs.

## Authorization and protected APIs

Send the login token:

```http
Authorization: Bearer <jwt>
```

| API | Required role |
| --- | --- |
| `GET /api/health` | Public |
| `POST /api/auth/**` | Public |
| `GET /api/admin/dashboard` | `ADMIN` |
| `GET /api/admin/users` | `ADMIN` |
| `PATCH /api/admin/users/{userId}/status` | `ADMIN` |
| `GET /api/sales/profile` | `ADMIN` or `SALES_PERSON` |
| `GET /api/groups` | `ADMIN` |
| `GET /api/groups/{groupId}` | `ADMIN` |
| `POST /api/groups` | `ADMIN` |
| `PUT /api/groups/{groupId}` | `ADMIN` |
| `PATCH /api/groups/{groupId}/deactivate` | `ADMIN` |

Admin user management only lists and modifies `SALES_PERSON` accounts. An account cannot deactivate itself. The existing database admin account is never removed by user-management operations.

Frontend route protection supplements backend authorization. Spring Security remains the authoritative permission boundary.

## Health check

```powershell
Invoke-RestMethod http://localhost:8080/api/health
```

Example when MySQL is available:

```json
{
  "backendStatus": "UP",
  "databaseStatus": "UP",
  "totalUserCount": 1
}
```

Database failure returns HTTP 503 with `databaseStatus: "DOWN"` and a null user count.

## Postman testing

1. Set `baseUrl=http://localhost:8080`.
2. Register a Sales Person.
3. Open the verification email delivered by Brevo.
4. Call `/api/auth/verify-email`.
5. Call `/api/auth/login` and save `token`.
6. Add `Authorization: Bearer {{token}}` to protected requests.
7. Test `/api/admin/dashboard`, `/api/admin/users`, and `/api/sales/profile`.
8. Patch a Sales Person status with `ACTIVE` or `INACTIVE`.
9. Test forgot password, the reset link, and token reuse.

Expected status codes:

- 200–204: successful operations
- 400: validation or invalid/expired token
- 401: missing or invalid JWT
- 403: inactive, unverified, or insufficient role
- 404: missing resource
- 409: duplicate email
- 503: database or Brevo/configuration failure

## Tests

Run all backend tests:

```powershell
.\mis-backend\mvnw.cmd -f .\mis-backend\pom.xml test
```

Run a clean backend build:

```powershell
.\mis-backend\mvnw.cmd -f .\mis-backend\pom.xml clean test
```

Run frontend checks:

```powershell
Push-Location .\mis-frontend
npm run lint
npm run build
Pop-Location
```

The tests use H2 and mocked HTTP responses for Brevo. They verify registration, login, JWT expiry, role authorization, password reset, email verification, Sales-only user management, and Admin-only Group Management CRUD. No real emails are sent by the test suite. A real Brevo delivery test must be performed separately with valid Brevo credentials.

## Security behavior

- Passwords and Brevo API keys are not committed.
- Passwords use BCrypt.
- JWTs are signed from an environment-provided key.
- Reset and verification tokens are cryptographically random and expire.
- Only token hashes are persisted.
- Used and replaced tokens are invalidated.
- Account recovery responses do not confirm registration.
- Reset and verification tokens are not logged or returned by the API.
- React inactivity logout supplements JWT expiration.

## Frontend environment

[mis-frontend/.env.example](<mis-frontend/.env.example>) contains:

| Variable | Default | Purpose |
| --- | --- | --- |
| `VITE_API_BASE_URL` | `/api` | Backend API base |
| `VITE_INACTIVITY_MINUTES` | `15` | Browser inactivity timeout |

For Vite, set `VITE_API_BASE_URL=https://<backend-host>/api` in production.

## Deployment preparation

The project includes [Dockerfile](<mis-backend/Dockerfile>), [render.yaml](<render.yaml>), and [Vercel configuration](<mis-frontend/vercel.json>).

### Render-compatible backend

1. Push the repository to GitHub.
2. Create a Render Web Service using Docker or `render.yaml`.
3. Set `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `FRONTEND_URL`, `BREVO_API_KEY`, and `BREVO_FROM_EMAIL`. Set `BREVO_FROM_NAME` if desired.
5. Use a hosted MySQL database and configure its network access.
6. Verify `/api/health` after deployment.

Deployment is complete only after the hosted backend and database have been tested.

### Vercel frontend

1. Set the Vercel project root to `mis-frontend`.
2. Set `VITE_API_BASE_URL=https://<backend-host>/api`.
3. Set `VITE_INACTIVITY_MINUTES=15`.
4. Run `npm run build`.
5. Use `vercel.json` for SPA route fallback.

### GitHub

Before pushing:

```powershell
git init
git add .
git commit -m "Complete MIS and Invoicing System authentication"
git branch -M main
git remote add origin <your-repository-url>
git push -u origin main
```

Do not commit `.env` files, database passwords, Brevo API keys, JWT secrets, or bootstrap administrator passwords.

## Run information

- Health: `http://localhost:8080/api/health`
- Frontend: `http://localhost:5173`
- Login: `http://localhost:5173/login`
- Registration: `http://localhost:5173/register`
- Forgot password: `http://localhost:5173/forgot-password`
- Email verification: `http://localhost:5173/verify-email`
- Admin groups: `http://localhost:5173/admin/groups`

## End-user documentation

## Documentation

- Assignment-1: [Login and Registration End User Guide](documentation/Assignment-1/End-User-Guide.md)
- Assignment-2: [Group Management End User Guide](documentation/Assignment-2/End-User-Guide.md)
