# MIS and Invoicing System Frontend

React and Vite frontend for the MIS and Invoicing System authentication module.

## Run locally

```powershell
npm install
npm run dev
```

The Vite development server proxies `/api` to `http://localhost:8080`.

## Environment

Copy `.env.example` and set:

```text
VITE_API_BASE_URL=/api
VITE_INACTIVITY_MINUTES=15
```

For a hosted backend:

```text
VITE_API_BASE_URL=https://<backend-host>/api
VITE_INACTIVITY_MINUTES=15
```

## Validation

```powershell
npm run lint
npm run build
```

The frontend includes login, registration, password recovery, email verification, protected role routes, Admin Dashboard, Sales Dashboard, unauthorized access, and not-found pages.
