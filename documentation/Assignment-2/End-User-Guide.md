# MIS and Invoicing System (Code-B)
## Group Management End User Guide

| Item | Information |
| --- | --- |
| Project | MIS and Invoicing System |
| Organization | Code-B |
| Document | Group Management End User Guide |
| Assignment | Assignment-2 |
| Version | 1.0 |
| Date | December 27, 2026 |

## 1. Introduction

Group Management is planned as an Administrator feature for organizing customers into business relationship groups, such as regional or brand-related customer groups.

**Current implementation status:** Group Management is implemented for **ADMIN** users. Administrators can view, add, edit, and deactivate groups. The application stores groups in the MySQL `customer_groups` table. Chain Management is not implemented, so there is no Chain relationship restriction available yet.

## 2. Purpose

After implementation, customer groups will help Administrators organize customer data consistently for later business workflows involving Chains, Brands, Subzones, Estimates, and Invoices.

This guide records the planned end-user workflow without inventing features that are not currently available.

## 3. Accessing the Application

Open the live application:

- **Frontend:** https://mis-and-invoicing-system-lake.vercel.app
- **Admin Dashboard:** https://mis-and-invoicing-system-lake.vercel.app/admin/dashboard
- **Sales Person Dashboard:** https://mis-and-invoicing-system-lake.vercel.app/sales/dashboard

Sign in with an account authorized by the system administrator. The page must use an Administrator account for Group Management functions.

## 4. Admin Dashboard

When Group Management is implemented, the Administrator Dashboard should provide a separate **Manage Groups** navigation item. It must remain separate from **User management — Sales Persons**.

Actual screenshots are available in [the common screenshots folder](../Screenshots/):

- [Current Admin Dashboard screenshot](../Screenshots/admin-dashboard.png)
- [Current user-management screenshot](../Screenshots/user-management.png)

The implemented Dashboard includes a separate **Manage Groups** button. Selecting it opens `/admin/groups`.

![Current Admin Dashboard](../Screenshots/admin-dashboard.png)

## 5. Manage Groups Dashboard

The planned dashboard will include:

- **Manage Groups** heading and description.
- Total group count.
- Add Group button.
- A responsive table containing serial number, group name, status, Edit action, and Deactivate/Delete action.
- Loading, empty, success, and error states.
- Active and inactive group information.

The actual Group Management dashboard screenshot is not available because the page has not been implemented.

**Screenshot location reserved for a future actual capture:**

Reserved future file: `documentation/Screenshots/group-dashboard.png`

Do not use this reference until `group-dashboard.png` is captured from the running implementation.

## 6. Adding a New Group

Planned workflow:

1. Open **Manage Groups** as an Administrator.
2. Select **Add Group**.
3. Enter a unique group name.
4. Select **Save**.
5. Verify that the new active group appears in the list.

Planned validation:

- The group name is required.
- Empty or whitespace-only values are rejected.
- Leading and trailing spaces are trimmed.
- Duplicate names are rejected with: **"Group name already exists. Please enter a different group name."**
- The new group is saved with an active status.

The live form is displayed on the Manage Groups page.

**Reserved screenshot location:**

Reserved future file: `documentation/Screenshots/add-group.png`

## 7. Viewing Groups

Groups are loaded from the backend and MySQL database. The table shows the serial number, group name, active/inactive status, Edit action, and Deactivate action. The dashboard also shows total and active group counts.

## 8. Editing a Group

Planned workflow:

1. Open **Manage Groups**.
2. Find the group in the list.
3. Select **Edit**.
4. Update the group name.
5. Select **Update**.
6. Verify that the updated name appears in the list.

Planned validation:

- The name is mandatory.
- Empty or whitespace-only values are rejected.
- Duplicate names are rejected.
- The current unchanged name remains valid.

The live Edit form is displayed on the Manage Groups page.

**Reserved screenshot location:**

Reserved future file: `documentation/Screenshots/edit-group.png`

## 9. Deactivating a Group

Planned workflow:

1. Open **Manage Groups**.
2. Select **Delete** or **Deactivate** for the group.
3. Confirm the action.
4. Verify that the group is marked inactive rather than deleted.

Planned behavior:

- Inactive groups remain in MySQL for history.
- A deactivated group is not permanently removed.
- An already-inactive group is handled without creating a duplicate or invalid update.

The live Deactivate control is available for active groups in the table.

**Reserved screenshot location:**

Reserved future file: `documentation/Screenshots/deactivate-group.png`

## 10. Chain Relationship Restriction

There is no Chain Management module or Chain entity in the project. The application therefore does not perform a Chain-to-group relationship check.

No Chain-related deactivation message is currently implemented. A Chain restriction must be added later if Chain Management creates a real relationship to `customer_groups`.

## 11. Validation and Error Messages

The following Group Management message is specified for future implementation:

| Condition | Specified message |
| --- | --- |
| Empty or whitespace-only name | Group name is required. |
| Duplicate or case-insensitive duplicate name | Group name already exists. Please enter a different group name. |
| Invalid group ID | Group was not found. |
| Already-inactive group | This group is already inactive. |
| Group linked to a Chain | Not applicable: Chain relationships are not implemented. |

## 12. Role-Based Access

The roles currently implemented are:

| Role | Current access |
| --- | --- |
| ADMIN | Admin Dashboard, Sales Person account information and status management, and protected Admin APIs. |
| SALES_PERSON | Sales Person Dashboard and own profile. |

Implemented Group Management permissions:

- **ADMIN:** view, add, edit, and deactivate groups.
- **SALES_PERSON:** no access to Group Management APIs or the protected `/admin/groups` page.

Both the frontend route and Spring Security backend endpoints enforce the Admin-only boundary.

## 13. Troubleshooting

| Problem | What to do |
| --- | --- |
| Manage Groups is missing | Sign in as an Administrator and open `/admin/groups` or use the Manage Groups button. |
| A Group API does not respond | Refresh the page and confirm the backend is running and MySQL is available. |
| Group data does not appear | Check the loading or error message and verify your Administrator session. |
| Duplicate name rejected | Use a different name. Duplicate detection is not case-sensitive. |
| A group cannot be deactivated | The group may already be inactive or the request may be invalid. |
| Access-denied response | Sign in with an account whose role is permitted for the requested feature. |
| Session ended | Sign in again if the JWT expired or the inactivity period ended. |

## 14. Security Guidelines

- Sign out when finished, especially on a shared device.
- Do not share passwords or bearer tokens.
- Use only the application URL supplied by your organization.
- Do not publish account credentials in screenshots or documentation.
- Administrators should verify the selected group before editing or deactivation.
- Report unexpected access or account activity to the system administrator.

## 15. Support Information

No Group Management support contact is configured in the project. Contact the organization's system administrator for access or implementation questions.

## 16. Current Implementation Scope

The implemented module includes:

- `customer_groups` database table.
- Group entity, repository, service, controller, and request/response DTOs.
- Admin-only `/api/groups` endpoints.
- Group Management frontend page and Admin Dashboard navigation.
- Trimmed names, mandatory validation, case-insensitive duplicate prevention, editing, and soft deactivation.

Chain relationship validation and Group screenshots are pending because no Chain module or captured Group screenshot exists.
