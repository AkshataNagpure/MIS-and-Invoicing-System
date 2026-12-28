# MIS and Invoicing System
## Assignment 3 — Chain / Company Management End-User Guide

| Item | Details |
| --- | --- |
| Project | MIS and Invoicing System |
| Document | Chain / Company Management End-User Guide |
| Assignment | Assignment 3 |
| Target Audience | Administrators (`ADMIN`) |
| Version | 1.0 |
| Last Updated | December 28, 2026 |

---

## Table of Contents

1. [Introduction](#1-introduction)
2. [Purpose of Chain Management](#2-purpose-of-chain-management)
3. [Accessing Chain Management](#3-accessing-chain-management)
4. [Chain Dashboard Overview](#4-chain-dashboard-overview)
5. [Total Groups and Total Chains](#5-total-groups-and-total-chains)
6. [Company List](#6-company-list)
7. [Filter by Group](#7-filter-by-group)
8. [Adding a Company](#8-adding-a-company)
9. [GSTN Validation](#9-gstn-validation)
10. [Editing a Company](#10-editing-a-company)
11. [Deactivating and Activating a Company](#11-deactivating-and-activating-a-company)
12. [Brand Relationship Protection Status](#12-brand-relationship-protection-status)
13. [User Permissions](#13-user-permissions)
14. [Database Overview](#14-database-overview)
15. [API Reference](#15-api-reference)
16. [Screenshots](#16-screenshots)
17. [Related Documentation](#17-related-documentation)

---

## 1. Introduction

The **Chain / Company Management** module lets Administrators (`ADMIN`) in the MIS and Invoicing System manage customer companies (chains) associated with existing customer groups from Assignment 2.

All records are persisted in the existing MySQL tables (`customer_groups` and `customer_chains`) and accessed through JWT-protected Spring Boot REST APIs.

---

## 2. Purpose of Chain Management

Chain Management links legal/billing companies to their parent customer group and enforces key business rules:

- One Group can have multiple Companies/Chains.
- Every Company/Chain must belong to exactly one Group.
- Every Chain must have a unique, valid 15-character **GSTN** number across both active and inactive records.
- Only **active** Groups can be selected when adding a Company or changing a Company's Group.
- Companies are deactivated softly (`is_active = false`); records are never permanently deleted.
- Inactive companies can be activated again from the **Action** column (`PATCH /api/admin/chains/{chainId}/activate`).
- Only `ADMIN` users can access Chain Management.

---

## 3. Accessing Chain Management

| Environment | Frontend URL | Chain Management URL |
| --- | --- | --- |
| Live Deployment (Vercel) | https://mis-and-invoicing-system-lake.vercel.app | https://mis-and-invoicing-system-lake.vercel.app/admin/chains |
| Local Development (Vite) | http://localhost:5173 | http://localhost:5173/admin/chains |

1. Sign in with an active, email-verified **Administrator (`ADMIN`)** account.
2. From the **Admin Dashboard** (`/admin/dashboard`), click **Manage Chain**, or use the sidebar navigation item **Manage Chain**.

---

## 4. Chain Dashboard Overview

The `/admin/chains` dashboard includes:

- **Header:** MIS and Invoicing System branding, logged-in user display, and **Logout** button.
- **Left Sidebar Navigation:**
  - Active links: **Dashboard** (`/admin/dashboard`), **Manage Groups** (`/admin/groups`), **Manage Chain** (`/admin/chains`).
  - Planned future modules (disabled, marked *Soon*): **Manage Brands**, **Manage SubZones**, **Manage Estimate**, **Manage Invoices**.
  - Collapses into a toggle menu on smaller screens.
- **Primary Action:** **Add Company** button.
- **Summary Cards:** **Total Groups** and **Total Chains**.
- **Company Table:** Lists all companies with actions.
- **Right-Side Panel:** **Filter by Group** (moves above the table and collapses on mobile).
- **Notifications:** Error and success alert banners auto-dismiss after **5 seconds**.

*Screenshot pending – capture from the running application.* (Suggested file: `documentation/Screenshots/chain-dashboard.png`)

---

## 5. Total Groups and Total Chains

The two summary cards load real counts directly from `GET /api/admin/chains/summary`:

- **Total Groups:** Total number of records in `customer_groups`.
- **Total Chains:** Total number of records in `customer_chains`.

Counts automatically refresh after adding, updating, activating, or deactivating a company.

---

## 6. Company List

The **Companies / Chains** table shows:

| Column | Description |
| --- | --- |
| **Sr. No.** | Sequential row number |
| **Group Name** | Associated customer group name from `customer_groups` |
| **Company Name** | Company/chain name |
| **GSTN** | Unique 15-character GSTIN |
| **Status** | `ACTIVE` (green badge) or `INACTIVE` (red badge) |
| **Edit** | **Edit** button (all rows) |
| **Action** | **Deactivate** button for `ACTIVE` companies; **Activate** button for `INACTIVE` companies |

Loading, empty (no companies yet / no companies for selected group), and error states are displayed clearly.

*Screenshot pending – capture from the running application.* (Suggested file: `documentation/Screenshots/chain-list.png`)

---

## 7. Filter by Group

The **Filter by Group** panel on the right side loads available groups dynamically from `GET /api/admin/chains/groups`:

1. **All Groups** displays every active and inactive company.
2. Selecting a specific Group calls `GET /api/admin/chains?groupId={id}` and updates the table without reloading the page.
3. Inactive groups are labeled `(Inactive)` if present.
4. On mobile/tablet viewports, the filter panel appears above the table with a **Show / Hide** toggle.

*Screenshot pending – capture from the running application.* (Suggested file: `documentation/Screenshots/chain-filter-by-group.png`)

---

## 8. Adding a Company

1. Click **Add Company**.
2. Fill in the required fields:
   - **Company Name** — mandatory, trimmed, maximum 255 characters.
   - **GSTN Number** — mandatory, valid 15-character GSTIN (automatically converted to uppercase).
   - **Select Group** — mandatory dropdown containing **active Groups only**.
3. Click **Save Company**.
4. On success, the backend:
   - Saves the record to `customer_chains` with `is_active = true`.
   - Auto-generates `chain_id`.
   - Populates `created_at` and `updated_at`.
   - Closes the form, returns to `/admin/chains`, refreshes the table and counts, and displays **"Company added successfully."**

If no active groups exist, a warning message prompts you to create or activate a group in **Manage Groups** first.

*Add Company form:* Screenshot pending – capture from the running application. (Suggested file: `documentation/Screenshots/add-company.png`)
*Add Company validation:* Screenshot pending – capture from the running application. (Suggested file: `documentation/Screenshots/add-company-validation.png`)

---

## 9. GSTN Validation

Both frontend and backend enforce GSTN rules:

- Required and must be exactly **15 characters** after trimming spaces.
- Converted to uppercase automatically.
- Validated against the official GSTIN pattern:
  `^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]$`
  (Example valid format: `27AABCU9603R1ZM`).
- Uniqueness is enforced at both the service level (`findByGstnNoIgnoreCase`) and the database level (`UNIQUE KEY uk_customer_chains_gstn_no`).
- Duplicate GSTNs belonging to **inactive** companies are also rejected with HTTP `409 Conflict`:
  > **"GSTN number already exists. Please enter a unique GSTN number."**

---

## 10. Editing a Company

1. Click **Edit** on any company row.
2. The form loads the latest company details from `GET /api/admin/chains/{chainId}` and prepopulates **Company Name**, **GSTN Number**, and **Select Group**.
3. Update any field:
   - You may retain the company's own existing GSTN.
   - Changing GSTN to another company's GSTN (active or inactive) is rejected.
   - Only **active** groups can be chosen when changing a company's group.
4. Click **Update Company**.
5. On success, `chain_id`, `created_at`, and `is_active` are preserved, `updated_at` is updated, the dashboard refreshes, and **"Company updated successfully."** is displayed.

*Edit Company form:* Screenshot pending – capture from the running application. (Suggested file: `documentation/Screenshots/edit-company.png`)
*Edit Company validation:* Screenshot pending – capture from the running application. (Suggested file: `documentation/Screenshots/edit-company-validation.png`)

---

## 11. Deactivating and Activating a Company

Deactivation performs a **soft delete only** — the record is never permanently deleted from MySQL. Inactive companies can be activated again from the **Action** column.

### Deactivating a Company

1. Click **Deactivate** on an `ACTIVE` company in the **Action** column.
2. Review the **Confirm Deactivation** dialog showing the company name and GSTN.
3. Click **Cancel** to abort, or **Confirm Deactivate** to proceed.
4. On success:
   - `is_active` is set to `false`.
   - `chain_id`, `company_name`, `gstn_no`, `group_id`, and `created_at` are preserved.
   - `updated_at` is updated automatically.
   - The GSTN remains reserved (cannot be reused by another record).
   - The dashboard refreshes showing `INACTIVE` status and **"Company deactivated successfully."**.

### Activating a Company

1. Click **Activate** on an `INACTIVE` company in the **Action** column.
2. Review the **Confirm Activation** dialog showing the company name and GSTN.
3. Click **Cancel** to abort, or **Confirm Activate** to proceed.
4. On success:
   - The backend calls `PATCH /api/admin/chains/{chainId}/activate`.
   - `is_active` is set back to `true`.
   - `chain_id`, `company_name`, `gstn_no`, `group_id`, and `created_at` are preserved.
   - `updated_at` is updated automatically.
   - The dashboard refreshes showing `ACTIVE` status and **"Company activated successfully."**.

`DELETE /api/admin/chains/{id}` is not supported and returns HTTP `405 Method Not Allowed`.

*Deactivation confirmation:* Screenshot pending – capture from the running application. (Suggested file: `documentation/Screenshots/chain-deactivate-confirmation.png` — note: `deactivate-confirmation.png` is already used by Assignment 2.)
*Deactivation success:* Screenshot pending – capture from the running application. (Suggested file: `documentation/Screenshots/chain-deactivate-success.png` — note: `deactivate-success.png` is already used by Assignment 2.)
*Activation confirmation:* Screenshot pending – capture from the running application. (Suggested file: `documentation/Screenshots/chain-activate-confirmation.png`)
*Activation success:* Screenshot pending – capture from the running application. (Suggested file: `documentation/Screenshots/chain-activate-success.png`)

---

## 12. Brand Relationship Protection Status

**Status: Pending Assignment 4 (Brand Management).**

The existing project contains **no Brand entity, no Brand table, no Brand repository, and no Brand-to-Chain relationship**. Per project instructions:

- No fake Brand records or placeholder checks were created.
- Deactivating a Chain currently sets `is_active = false` without a Brand linkage check.
- Once Assignment 4 introduces the real Brand table and foreign key referencing `customer_chains.chain_id`, deactivation blocking must be added in `CustomerChainService.deactivateChain(...)`.

*`brand-linked-deactivation-blocked.png`:* Not applicable yet (pending Assignment 4).

---

## 13. User Permissions

| Role | Frontend (`/admin/chains`) | Backend (`/api/admin/chains/**`) |
| --- | --- | --- |
| `ADMIN` | Full access (View, Filter, Add, Edit, Activate, Deactivate) | Allowed (`200` / `201`) |
| `SALES_PERSON` | Redirected to `/unauthorized` | Denied (`403 Forbidden`) |
| Unauthenticated | Redirected to `/login` | Denied (`401 Unauthorized`) |

Existing JWT authentication, BCrypt password hashing, registration, email verification, password reset, Admin Dashboard, User Management, and Group Management remain intact.

*`SALES_PERSON` access denied:* Screenshot pending – capture from the running application. (Suggested file: `documentation/Screenshots/sales-person-chain-access-denied.png`)

---

## 14. Database Overview

Reuses existing tables — **no duplicate tables were created**:

- **`customer_groups`** — preserved unchanged from Assignment 2.
- **`customer_chains`** — updated non-destructively to support:

| Column | Type / Constraint | Purpose |
| --- | --- | --- |
| `chain_id` | `INT`, `PRIMARY KEY`, `AUTO_INCREMENT` | Existing primary key |
| `company_name` | `VARCHAR(255)`, `NOT NULL` | Company/chain name (renamed from `chain_name` in migration script) |
| `gstn_no` | `VARCHAR(15)`, `NOT NULL`, `UNIQUE` (`uk_customer_chains_gstn_no`) | Unique 15-character GSTIN |
| `group_id` | `INT`, `NOT NULL`, `FK` → `customer_groups(group_id)` | Foreign key (`fk_customer_chains_group_id`) |
| `is_active` | `BOOLEAN`, `NOT NULL` | Soft-delete status flag |
| `created_at` | `DATETIME(6)`, `NOT NULL` (updatable = false) | Creation timestamp |
| `updated_at` | `DATETIME(6)`, `NOT NULL` | Last update timestamp |

Reference migration SQL (safe, non-destructive):
[`mis-backend/src/main/resources/db/migrations/chain_management_schema.sql`](../../mis-backend/src/main/resources/db/migrations/chain_management_schema.sql)

---

## 15. API Reference

All endpoints require `Authorization: Bearer <admin-jwt>`.

| Method | Endpoint | Purpose | Success Status |
| --- | --- | --- | --- |
| `GET` | `/api/admin/chains` | List all companies (optional `?groupId={id}` filter) | `200 OK` |
| `GET` | `/api/admin/chains/summary` | Get `totalGroups` and `totalChains` | `200 OK` |
| `GET` | `/api/admin/chains/groups` | List groups for filter panel / dropdown (optional `?activeOnly=true`) | `200 OK` |
| `GET` | `/api/admin/chains/{chainId}` | Get company by ID | `200 OK` |
| `POST` | `/api/admin/chains` | Add a new company | `201 Created` |
| `PUT` | `/api/admin/chains/{chainId}` | Update company details | `200 OK` |
| `PATCH` | `/api/admin/chains/{chainId}/deactivate` | Soft-deactivate company | `200 OK` |
| `PATCH` | `/api/admin/chains/{chainId}/activate` | Activate an inactive company | `200 OK` |

---

## 16. Screenshots

| Suggested Filename (`documentation/Screenshots/`) | Status |
| --- | --- |
| `chain-dashboard.png` | Pending – capture from running application |
| `chain-filter-by-group.png` | Pending – capture from running application |
| `add-company.png` | Pending – capture from running application |
| `add-company-validation.png` | Pending – capture from running application |
| `chain-list.png` | Pending – capture from running application |
| `edit-company.png` | Pending – capture from running application |
| `edit-company-validation.png` | Pending – capture from running application |
| `chain-deactivate-confirmation.png` | Pending – capture from running application (avoid overwriting Assignment 2 `deactivate-confirmation.png`) |
| `chain-deactivate-success.png` | Pending – capture from running application (avoid overwriting Assignment 2 `deactivate-success.png`) |
| `chain-activate-confirmation.png` | Pending – capture from running application |
| `chain-activate-success.png` | Pending – capture from running application |
| `brand-linked-deactivation-blocked.png` | Not applicable – pending Assignment 4 (no Brand relationship exists) |
| `sales-person-chain-access-denied.png` | Pending – capture from running application |

---

## 17. Related Documentation

- [Project README](../../README.md)
- [Assignment 1 — Login and Registration End-User Guide](../Assignment-1/End-User-Guide.md)
- [Assignment 2 — Group Management End-User Guide](../Assignment-2/End-User-Guide.md)
- [Chain Management Reference SQL Migration](../../mis-backend/src/main/resources/db/migrations/chain_management_schema.sql)
