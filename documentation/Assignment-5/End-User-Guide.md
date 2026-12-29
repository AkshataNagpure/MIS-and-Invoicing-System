# Assignment 5 – Zone Management (Subzone Management)
## MIS and Invoicing System — End-User Guide

| Item | Details |
| --- | --- |
| Project | MIS and Invoicing System |
| Document | Zone Management End-User Guide |
| Assignment | Assignment 5 |
| Target Audience | Administrators (`ADMIN`) |
| Version | 1.0 |
| Last Updated | December 29, 2026 |

---

## Table of Contents

1. [Introduction and Purpose](#1-introduction-and-purpose)
2. [Accessing Zone Management](#2-accessing-zone-management)
3. [Zone Management Dashboard](#3-zone-management-dashboard)
4. [Summary Cards](#4-summary-cards)
5. [Zone Listing](#5-zone-listing)
6. [Filters (Group, Chain/Company, Brand)](#6-filters-group-chaincompany-brand)
7. [Add Zone](#7-add-zone)
8. [Add Zone Validation](#8-add-zone-validation)
9. [Update Zone](#9-update-zone)
10. [Activate Zone](#10-activate-zone)
11. [Deactivate Zone](#11-deactivate-zone)
12. [Brand Deactivation Protection](#12-brand-deactivation-protection)
13. [Validation Messages](#13-validation-messages)
14. [Role-Based Access Control](#14-role-based-access-control)
15. [Database Design](#15-database-design)
16. [API Reference](#16-api-reference)
17. [Troubleshooting](#17-troubleshooting)
18. [Conclusion](#18-conclusion)
19. [Related Documentation](#19-related-documentation)

---

## 1. Introduction and Purpose

The **Zone Management** (Subzone Management) module is part of the **MIS and Invoicing System**. It enables Administrators (`ADMIN`) to create, view, update, activate, and deactivate Zones associated with existing Brands.

The system follows the hierarchy:

**Customer Group → Chain → Brand → Zone**

Each Zone belongs to exactly one Brand (`zones.brand_id` → `brands.brand_id`). Chain/Company and Group information are resolved through existing database relationships without duplicating columns in the `zones` table.

### Main Features

- Create Zones under active Brands.
- View all Zones (active and inactive) with Brand, Chain/Company, and Group details.
- Display real-time counts for **Total Groups**, **Total Chains**, **Total Brands**, and **Total Zones**.
- Filter Zones individually or together by **Group**, **Chain/Company**, and **Brand** with cascading options and **Clear Filters**.
- Update Zone name and associated Brand while preserving Zone ID, creation timestamp, and active status.
- Soft-deactivate and soft-activate Zones with confirmation dialogs (`is_active` flag; no physical deletion).
- Prevent Brand deactivation when associated Zones exist.
- Strict Administrator-only access (`ADMIN`).

---

## 2. Accessing Zone Management

**Local Development URL:** `http://localhost:5173/admin/zones`

*Note: Live deployment details will be added after deployment is explicitly authorized and verified.*

1. Sign in with an active, email-verified **Administrator (`ADMIN`)** account.
2. In the left navigation sidebar, click **Manage SubZones**.
3. The **Manage Zones** dashboard opens at `/admin/zones`.

![Login Page](../Screenshots/login.png)

---

## 3. Zone Management Dashboard

The dashboard reuses the shared header (`MIS and Invoicing System`, logged-in user, **Logout**) and left sidebar navigation (**Dashboard**, **Manage Groups**, **Manage Chain**, **Manage Brands**, **Manage SubZones**).

![Zone Management Dashboard](../Screenshots/zone-dashboard.png)

*Screenshot pending – capture from the running application.*

---

## 4. Summary Cards

Four responsive summary cards display live counts from `GET /api/admin/zones/summary`:

- **Total Groups** — Total records in `` `groups` ``.
- **Total Chains** — Total records in `chains`.
- **Total Brands** — Total records in `brands`.
- **Total Zones** — Total records in `zones`.

![Zone Summary Cards](../Screenshots/zone-summary-cards.png)

*Screenshot pending – capture from the running application.*

---

## 5. Zone Listing

The **Zones** table displays all Zones loaded from MySQL (`GET /api/admin/zones`):

| Column | Description |
| --- | --- |
| **Sr. No.** | Sequential row number |
| **Zone** | Name of the Zone |
| **Brand** | Associated Brand name |
| **Chain/Company** | Associated Chain/Company name (via Brand) |
| **Group** | Associated Group name (via Chain) |
| **Status** | `ACTIVE` (green badge) or `INACTIVE` (red badge) |
| **Edit** | Opens the Edit Zone form prefilled with current details |
| **Action** | **Deactivate** for active Zones; **Activate** for inactive Zones |

Loading, empty (`No zones have been added yet.` / `No zones found for the selected filters.`), success, and error states are handled consistently. Alert banners auto-dismiss after **5 seconds**.

![Zone List](../Screenshots/zone-list.png)

*Screenshot pending – capture from the running application.*

---

## 6. Filters (Group, Chain/Company, Brand)

The right-side panel (collapsible above the table on mobile/tablet) provides three cascading filters:

1. **Filter by Group** — Shows all groups from `` `groups` ``. Selecting a Group limits the Chain/Company and Brand filter options to that Group.
2. **Filter by Chain/Company** — Shows Chains belonging to the selected Group (or all Chains). Selecting a Chain limits the Brand filter options to that Chain.
3. **Filter by Brand** — Shows Brands belonging to the selected Chain/Group (or all Brands).
4. **Clear Filters** — Resets all three filters back to `All`.

Whenever a parent filter changes, any child selection that is no longer valid automatically clears to `All`.

![Filter by Group](../Screenshots/zone-filter-by-group.png)

*Screenshot pending – capture from the running application.*

![Filter by Chain](../Screenshots/zone-filter-by-chain.png)

*Screenshot pending – capture from the running application.*

![Filter by Brand](../Screenshots/zone-filter-by-brand.png)

*Screenshot pending – capture from the running application.*

![Combined Filters](../Screenshots/zone-combined-filters.png)

*Screenshot pending – capture from the running application.*

---

## 7. Add Zone

1. Open **Manage Zones** (`/admin/zones`).
2. Click **Add Zone**.
3. Enter **Zone Name** (placeholder: `Enter Zone Name`, max 50 characters).
4. Choose an active Brand from **Select Brand**.
5. Click the **Add Zone** submit button.
6. On success, the form closes, the dashboard refreshes, and **"Zone added successfully."** is displayed.

![Add Zone Form](../Screenshots/add-zone.png)

*Screenshot pending – capture from the running application.*

![Add Zone Success](../Screenshots/add-zone-success.png)

*Screenshot pending – capture from the running application.*

---

## 8. Add Zone Validation

- Zone Name is required (empty or whitespace-only values are rejected).
- Zone Name must not exceed **50 characters**.
- Brand selection is required and must be an **active** Brand.
- Duplicate Zone names under the **same Brand** are rejected case-insensitively (including inactive Zones).
- The **same Zone name under a different Brand** is allowed.

![Add Zone Validation](../Screenshots/add-zone-validation.png)

*Screenshot pending – capture from the running application.*

---

## 9. Update Zone

1. Click **Edit** on any Zone row.
2. The **Edit Zone** form loads the latest record (`GET /api/admin/zones/{zoneId}`) and prefills **Zone Name** and **Select Brand**.
3. Update the Zone name and/or select another **active** Brand. (If the Zone's current Brand is inactive, it remains displayed as `(Inactive — current)` so you can still rename the Zone without losing its association.)
4. Click **Update Zone**.
5. On success, `zone_id`, `created_at`, and `is_active` are preserved, `updated_at` is updated, the dashboard refreshes, and **"Zone updated successfully."** is displayed.

![Edit Zone Form](../Screenshots/edit-zone.png)

*Screenshot pending – capture from the running application.*

![Edit Zone Success](../Screenshots/edit-zone-success.png)

*Screenshot pending – capture from the running application.*

---

## 10. Activate Zone

1. Locate an `INACTIVE` Zone in the **Zones** table.
2. Click **Activate** in the **Action** column.
3. Confirm in the **Confirm Activation** dialog.
4. On success, `is_active` is set to `true`, `updated_at` is updated, and **"Zone activated successfully."** is displayed.

![Zone Activate Confirmation](../Screenshots/zone-activate-confirmation.png)

*Screenshot pending – capture from the running application.*

![Zone Activate Success](../Screenshots/zone-activate-success.png)

*Screenshot pending – capture from the running application.*

---

## 11. Deactivate Zone

Deactivation performs a **soft delete only** (`is_active = false`); Zone records are never physically deleted.

1. Locate an `ACTIVE` Zone in the **Zones** table.
2. Click **Deactivate** in the **Action** column.
3. Confirm in the **Confirm Deactivation** dialog.
4. On success, `is_active` is set to `false`, `updated_at` is updated, and **"Zone deactivated successfully."** is displayed.

`DELETE /api/admin/zones/{zoneId}` is not permitted and returns HTTP `405 Method Not Allowed`.

![Zone Deactivate Confirmation](../Screenshots/zone-deactivate-confirmation.png)

*Screenshot pending – capture from the running application.*

![Zone Deactivate Success](../Screenshots/zone-deactivate-success.png)

*Screenshot pending – capture from the running application.*

---

## 12. Brand Deactivation Protection

Because Zones belong to Brands, attempting to deactivate a Brand that has one or more associated Zones is **blocked** in `BrandService.deactivateBrand(...)`:

- HTTP Status: `409 Conflict`
- Message: **`This brand cannot be deactivated because it is associated with one or more zones.`**
- The Brand remains `ACTIVE`.
- Brands with **no** associated Zones can be deactivated normally.

![Brand Deactivation Blocked by Zone](../Screenshots/zone-brand-deactivation-blocked.png)

*Screenshot pending – capture from the running application.*

---

## 13. Validation Messages

| Condition | HTTP Status | Message |
| --- | --- | --- |
| Empty or whitespace-only Zone Name | `400 Bad Request` | `Zone name is required.` |
| Zone Name exceeds 50 characters | `400 Bad Request` | `Zone name must not exceed 50 characters.` |
| Brand not selected | `400 Bad Request` | `Brand selection is required.` |
| Brand ID does not exist | `400 Bad Request` | `Selected brand was not found.` |
| Inactive Brand on Add | `400 Bad Request` | `Only active brands can be selected when adding a zone.` |
| Inactive Brand on Brand change | `400 Bad Request` | `Only active brands can be selected when changing a zone's brand.` |
| Duplicate Zone name under same Brand | `409 Conflict` | `Zone already exists for the selected brand.` |
| Zone ID not found | `404 Not Found` | `Zone was not found.` |
| Non-numeric Zone ID | `400 Bad Request` | `Invalid request parameter value.` |
| Deactivating an already-inactive Zone | `400 Bad Request` | `This zone is already inactive.` |
| Activating an already-active Zone | `400 Bad Request` | `This zone is already active.` |
| Deactivating a Brand linked to Zones | `409 Conflict` | `This brand cannot be deactivated because it is associated with one or more zones.` |
| Physical delete (`DELETE`) | `405 Method Not Allowed` | `HTTP method is not supported for this endpoint.` |
| Missing/invalid JWT | `401 Unauthorized` | `Authentication is required or the bearer token is invalid or expired.` |
| `SALES_PERSON` access | `403 Forbidden` | `You are not authorized to access this resource.` |

![Zone Validation Messages](../Screenshots/zone-validation-messages.png)

*Screenshot pending – capture from the running application.*

---

## 14. Role-Based Access Control

| Role | Frontend (`/admin/zones`) | Backend (`/api/admin/zones/**`) |
| --- | --- | --- |
| **`ADMIN`** | Full access (View, Filter, Add, Edit, Activate, Deactivate) | Allowed (`200 OK` / `201 Created`) |
| **`SALES_PERSON`** | Redirected to `/unauthorized` | Denied (`403 Forbidden`) |
| **Unauthenticated** | Redirected to `/login` | Denied (`401 Unauthorized`) |

---

## 15. Database Design

Table: `zones`  
SQL Migration Script: [`mis-backend/src/main/resources/db/migrations/zone_management_schema.sql`](../../mis-backend/src/main/resources/db/migrations/zone_management_schema.sql)

| Column | Type / Constraint | Purpose |
| --- | --- | --- |
| `zone_id` | `INT`, `PRIMARY KEY`, `AUTO_INCREMENT` | Unique Zone ID |
| `zone_name` | `VARCHAR(50)`, `NOT NULL` | Zone name (unique per Brand: `uk_zones_brand_zone_name`) |
| `brand_id` | `INT`, `NOT NULL`, `FK` → `brands(brand_id)` | Foreign key (`fk_zones_brand_id`), indexed (`idx_zones_brand_id`) |
| `is_active` | `BOOLEAN`, `NOT NULL`, `DEFAULT TRUE` | Active/inactive soft-delete flag, indexed (`idx_zones_is_active`) |
| `created_at` | `DATETIME(6)`, `NOT NULL` (updatable = false) | Creation timestamp |
| `updated_at` | `DATETIME(6)`, `NOT NULL` | Last updated timestamp |

![Zones Table Structure](../Screenshots/zone-table-structure.png)

*Screenshot pending – capture from MySQL.*

![Zones Table Records](../Screenshots/zone-table-records.png)

*Screenshot pending – capture from MySQL.*

---

## 16. API Reference

All endpoints require `Authorization: Bearer <admin-jwt>`.

| Method | Endpoint | Purpose | Success Status |
| --- | --- | --- | --- |
| `GET` | `/api/admin/zones` | List Zones (optional `?groupId=&chainId=&brandId=`) | `200 OK` |
| `GET` | `/api/admin/zones/summary` | Get `totalGroups`, `totalChains`, `totalBrands`, `totalZones` | `200 OK` |
| `GET` | `/api/admin/zones/brands` | Brand options (`?activeOnly=true\|false`) | `200 OK` |
| `GET` | `/api/admin/zones/chains` | Chain options (`?activeOnly=true\|false`) | `200 OK` |
| `GET` | `/api/admin/zones/groups` | Group options (`?activeOnly=true\|false`) | `200 OK` |
| `GET` | `/api/admin/zones/{zoneId}` | Get Zone by ID | `200 OK` |
| `POST` | `/api/admin/zones` | Create a new active Zone | `201 Created` |
| `PUT` | `/api/admin/zones/{zoneId}` | Update Zone name and/or Brand | `200 OK` |
| `PATCH` | `/api/admin/zones/{zoneId}/deactivate` | Soft-deactivate Zone | `200 OK` |
| `PATCH` | `/api/admin/zones/{zoneId}/activate` | Activate inactive Zone | `200 OK` |

---

## 17. Troubleshooting

| Issue | Likely Cause | Resolution |
| --- | --- | --- |
| Cannot open `/admin/zones` | Not signed in or signed in as `SALES_PERSON` | Sign in with an active, verified `ADMIN` account. |
| **Add Zone** button disabled inside form | No active Brands available | Create or activate a Brand under **Manage Brands** first. |
| `Zone already exists for the selected brand.` | Same Zone name (case-insensitive) already exists under that Brand | Choose a unique Zone name or select a different Brand. |
| Brand cannot be deactivated | Brand is linked to one or more Zones | Expected protection; Brand remains `ACTIVE`. |
| Zones fail to load | Backend down, MySQL unavailable, or expired JWT | Verify `GET /api/health` is `UP` and sign in again. |

---

## 18. Conclusion

The Zone Management module completes the **Group → Chain → Brand → Zone** hierarchy in the MIS and Invoicing System with full CRUD (soft delete), cascading filters, Brand deactivation protection, strict `ADMIN`-only security, and MySQL persistence.

---

## 19. Related Documentation

- [Project README](../../README.md)
- [Assignment 1 — Authentication Module End-User Guide](../Assignment-1/End-User-Guide.md)
- [Assignment 2 — Group Management End-User Guide](../Assignment-2/End-User-Guide.md)
- [Assignment 3 — Chain / Company Management End-User Guide](../Assignment-3/End-User-Guide.md)
- [Assignment 4 — Brand Management End-User Guide](../Assignment-4/End-User-Guide.md)
- [Zone Management SQL Migration](../../mis-backend/src/main/resources/db/migrations/zone_management_schema.sql)

**End of Assignment 5 – Zone Management**
