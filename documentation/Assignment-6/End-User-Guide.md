# Assignment 6 – Estimate Management

## MIS and Invoicing System — End-User Guide

## 1. Introduction and Purpose

The Estimate Management module is part of the MIS and Invoicing System. It enables administrators to create, view, update, activate, and deactivate service estimates associated with the organizational hierarchy:

**Group → Chain (Company) → Brand → Zone (Subzone)**

Each estimate is linked directly to its corresponding `chain_id` so it can support future Invoice Generation workflows. Monetary totals are calculated automatically on the backend using precise decimal arithmetic and displayed in Indian Rupees (`₹`).

### Main Features

- Admin-only Estimate Management dashboard.
- Summary cards showing **Total Estimates**, **Active Estimates**, and **Inactive Estimates**.
- Create Estimate form with cascading dropdowns (`Group → Chain → Brand → Zone`).
- Automatic calculation of `Estimated Amount = Total Quantity × Cost Per Quantity` in INR (`₹`).
- Authoritative backend calculation using `BigDecimal`.
- Edit existing estimates while preserving `estimated_id`, `created_at`, and current status.
- Soft activation and deactivation using `is_active` (no permanent deletion).
- Confirmation popups for both Activate and Deactivate actions.
- Filter estimates by Group, Brand, and Status (`All`, `Active`, `Inactive`) with a **Clear Filters** button.
- Duplicate prevention across both active and inactive estimates.
- Role-based access control restricting the module to `ADMIN` users only.

## 2. Accessing Estimate Management

1. Open the MIS and Invoicing System.
2. Log in using an administrator account.
3. Click **Manage Estimate** in the Admin Sidebar.
4. The Estimate Management dashboard opens.

**Application Route:** `/admin/estimates`

**Local Application URL:** `http://localhost:5173/admin/estimates`

*Screenshot pending – capture from the running application.*

## 3. Estimate Management Dashboard

The dashboard provides an overview of all estimates stored in the database along with summary counts and filtering controls.

### 3.1 Summary Cards

| Summary Card | Description |
| --- | --- |
| Total Estimates | Displays the total count of active and inactive estimates. |
| Active Estimates | Displays the number of estimates with `ACTIVE` status. |
| Inactive Estimates | Displays the number of estimates with `INACTIVE` status. |

### 3.2 Estimate Table

| Column | Description |
| --- | --- |
| Sr. No. | Serial number of the displayed record. |
| Group | Associated Group name. |
| Chain ID | Linked `chain_id` from the `chains` table. |
| Brand | Associated Brand name. |
| Zone | Associated Zone (Subzone) name. |
| Service Details | Description of the service provided. |
| Total Units | Quantity (`qty`). |
| Price Per Unit | Cost per unit formatted in INR (`₹`). |
| Total | Automatically calculated total cost formatted in INR (`₹`). |
| Status | `ACTIVE` or `INACTIVE` badge. |
| Edit | Opens the Edit Estimate form prefilled with existing details. |
| Action | Displays **Deactivate** for active estimates and **Activate** for inactive estimates. |

*Screenshot pending – capture from the running application.*

## 4. Creating an Estimate

1. Open the Estimate Management dashboard.
2. Click **Create Estimate**.
3. Select a **Group**. The Chain dropdown updates to show only chains belonging to that group.
4. Select a **Chain ID or Company Name**. The Brand dropdown updates to show only brands belonging to that chain.
5. Select a **Brand**. The Zone dropdown updates to show only zones belonging to that brand.
6. Select a **Zone**.
7. Enter **Service Provided** (maximum 100 characters).
8. Enter **Total Quantity** (positive whole number).
9. Enter **Cost Per Quantity (Rs)** (positive amount, up to 2 decimal places).
10. Review the auto-calculated **Estimated Amount in Rs** field.
11. Choose the **Expected Delivery Date**.
12. Optionally enter **Other Delivery Details** (maximum 500 characters).
13. Click **Create and Save Estimate**.

### Cascading Dropdown Behavior

- Changing **Group** clears the selected Chain, Brand, and Zone.
- Changing **Chain** clears the selected Brand and Zone.
- Changing **Brand** clears the selected Zone.
- Only active parent records can be selected when creating a new estimate.

### Amount Calculation

`Estimated Amount = Total Quantity × Cost Per Quantity`

For example, `10 × ₹500.00 = ₹5,000.00`. The backend always recomputes `total_cost` using Java `BigDecimal` (`RoundingMode.HALF_UP`) and ignores any client-submitted total.

*Screenshot pending – capture from the running application.*

## 5. Updating an Estimate

1. Locate the estimate in the Estimates table.
2. Click **Edit**.
3. The form opens prefilled with the estimate's existing details and hierarchy selections.
4. Update the required fields. The **Estimated Amount in Rs** recalculates automatically when quantity or unit cost changes.
5. Click **Update Estimate**.
6. A success message appears (auto-dismissing after 5 seconds) and the dashboard refreshes.

Updating an estimate preserves its original `estimated_id`, `created_at`, and `is_active` status while updating `updated_at`.

*Screenshot pending – capture from the running application.*

## 6. Filtering Estimates

Use the right-side filter panels to narrow the Estimates table without reloading the page:

- **Filter by Group:** Displays estimates linked to the selected Group.
- **Filter by Brand:** Displays estimates matching the selected Brand name.
- **Filter by Status:** Switch between **All Statuses**, **Active**, and **Inactive**.
- **Clear Filters:** Resets all active filters back to the full listing.

On smaller screens, tap **Show** / **Hide** to toggle the filter panels above the table.

*Screenshot pending – capture from the running application.*

## 7. Deactivating an Estimate (Soft Delete)

Estimates are never permanently deleted from the database.

1. Locate an **ACTIVE** estimate in the table.
2. Click **Deactivate**.
3. Review the confirmation popup showing the estimate ID, service, and total amount.
4. Click **Cancel** to abort, or **Confirm Deactivate** to proceed.
5. The estimate's `is_active` flag is set to `false`, `updated_at` is updated, the record remains in MySQL, and the dashboard refreshes.

*Screenshot pending – capture from the running application.*

## 8. Activating an Inactive Estimate

1. Locate an **INACTIVE** estimate in the table.
2. Click **Activate**.
3. Review the confirmation popup showing the estimate ID, service, and total amount.
4. Click **Cancel** to abort, or **Confirm Activate** to proceed.
5. The existing record's `is_active` flag is updated to `true` and `updated_at` is updated. No new duplicate record is created.

*Screenshot pending – capture from the running application.*

## 9. Validation and Error Handling

| Scenario | Expected Behavior |
| --- | --- |
| Missing Group, Chain, Brand, or Zone | Displays a required-field validation error. |
| Invalid hierarchy combination | Backend rejects with HTTP `400` and descriptive error message. |
| Empty or whitespace-only Service Provided | Rejected with HTTP `400`. |
| Service Provided exceeds 100 characters | Rejected with HTTP `400`. |
| Total Quantity less than 1 or non-integer | Rejected with HTTP `400`. |
| Cost Per Quantity `<= 0` or invalid precision | Rejected with HTTP `400`. |
| Missing Expected Delivery Date | Rejected with HTTP `400`. |
| Other Delivery Details exceeds 500 characters | Rejected with HTTP `400`. |
| Selected Group name exceeds 50 characters | Rejected cleanly with HTTP `400` to match the `estimates.group_name` column width. |
| Duplicate estimate (even if existing record is inactive) | Rejected with HTTP `409 Conflict`. |
| Repeating Deactivate on inactive or Activate on active estimate | Rejected with HTTP `400`. |
| Physical `DELETE` request | Rejected with HTTP `405 Method Not Allowed`. |

All alert banners automatically dismiss after 5 seconds.

## 10. Security and Role-Based Access

| Role | Access |
| --- | --- |
| `ADMIN` | Full access to view, filter, create, edit, activate, and deactivate estimates. |
| `SALES_PERSON` | No access. **Manage Estimate** is hidden from Sales Person views; direct route and API access are denied (`403 Forbidden`). |
| Unauthenticated | Redirected to login; backend APIs return `401 Unauthorized`. |

The module reuses the existing JWT authentication and Spring Security `/api/admin/**` role protection without altering existing authentication flows.

## 11. Database Structure

Table name: `estimates`

| Column | Data Type | Notes |
| --- | --- | --- |
| `estimated_id` | `INT` | Primary Key, Auto Increment |
| `chain_id` | `INT` | NOT NULL, Foreign Key → `chains(chain_id)` |
| `group_name` | `VARCHAR(50)` | NOT NULL |
| `brand_name` | `VARCHAR(50)` | NOT NULL |
| `zone_name` | `VARCHAR(50)` | NOT NULL |
| `service` | `VARCHAR(100)` | NOT NULL |
| `qty` | `INT` | NOT NULL |
| `cost_per_unit` | `DECIMAL(12,2)` | NOT NULL |
| `total_cost` | `DECIMAL(14,2)` | NOT NULL |
| `delivery_date` | `DATE` | NOT NULL |
| `delivery_details` | `VARCHAR(500)` | Nullable |
| `is_active` | `BOOLEAN` | NOT NULL DEFAULT TRUE |
| `created_at` | `DATETIME(6)` | NOT NULL |
| `updated_at` | `DATETIME(6)` | NOT NULL |

Migration script location: `mis-backend/src/main/resources/db/migrations/estimate_management_schema.sql`

## 12. Troubleshooting

- **No dropdown options appear:** Verify that active Groups, Chains, Brands, and Zones exist in their respective Admin modules.
- **"Selected group name exceeds 50 characters":** Shorten the Group name or use a Group whose name fits within the `estimates.group_name` (`VARCHAR(50)`) limit.
- **Database error (`503`) on save:** Ensure the `estimates` table has been created in MySQL using `estimate_management_schema.sql` (or restarted cleanly with schema update enabled).
- **Session expired (`401`):** Log in again with an Administrator account.

## 13. Conclusion

The Estimate Management module provides administrators with a reliable, secure, and auditable workflow for creating and maintaining service estimates linked to the MIS and Invoicing System hierarchy (`Group → Chain → Brand → Zone`), laying the foundation for future Invoice Generation.

**End of Assignment 6**
