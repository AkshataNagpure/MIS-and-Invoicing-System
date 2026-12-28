# Assignment 3 – Chain / Company Management

## MIS and Invoicing System — End-User Guide

## 1. Introduction and Purpose

The **Chain / Company Management** module is part of the **MIS and Invoicing System**. It allows Administrators (`ADMIN`) to manage customer companies (chains) under the customer groups created in Assignment 2.

Each company is associated with one customer group and has a unique 15-character GSTN (GSTIN) number.

The module helps administrators add, view, update, filter, activate, and deactivate company records.

### Main Features

- View all companies/chains, including ACTIVE and INACTIVE records.
- Add new companies under active customer groups.
- Edit company name, GSTN number, and associated group.
- Filter companies by group.
- Display Total Groups and Total Chains summary cards.
- Validate GSTN format and uniqueness.
- Deactivate companies without permanently deleting their records.
- Reactivate previously deactivated companies.
- Display confirmation dialogs before activation and deactivation.
- Display success and error notifications.
- Provide responsive layouts for desktop, tablet, and mobile devices.
- Restrict Chain Management access to Administrators only.

### Business Rules

- One Group can have multiple Companies/Chains.
- Every Company/Chain must belong to exactly one Group.
- Every Company/Chain must have a unique 15-character GSTN number.
- A GSTN number cannot be reused, even if the existing company is INACTIVE.
- Only active Groups can be selected when adding a company or changing its Group.
- Company records are never permanently deleted.
- Sales Persons and unauthenticated users cannot access Chain Management.

---

## 2. Accessing the Application

Open the MIS and Invoicing System using a web browser.

**Live Application:**

https://mis-and-invoicing-system-lake.vercel.app

**Chain Management Page:**

https://mis-and-invoicing-system-lake.vercel.app/admin/chains

### Steps to Access Chain Management

1. Open the application.
2. Navigate to the Login page.
3. Enter valid Administrator login credentials.
4. Click the Login button.
5. After successful login, the Admin Dashboard will open.
6. From the left sidebar, click **Manage Chain**.

The Chain Management dashboard will open.

![Login Page](../Screenshots/login.png)

![Admin Dashboard](../Screenshots/admin-dashboard.png)

![Manage Chain Sidebar Access](../Screenshots/admin-chain-access.png)

---

## 3. Chain Management Dashboard

The Chain Management Dashboard provides an overview of all customer companies and their associated groups.

### Dashboard Features

- **Manage Chain Heading:** Displays the name of the current module.
- **Add Company Button:** Opens the form to add a new company.
- **Total Groups:** Displays the total number of customer groups.
- **Total Chains:** Displays the total number of companies/chains.
- **Companies / Chains Table:** Displays company records and their details.
- **Filter by Group:** Allows administrators to view companies belonging to a selected group.
- **Notifications:** Displays success and error messages after operations.
- **Responsive Layout:** Adjusts the dashboard layout according to screen size.

![Chain Management Dashboard](../Screenshots/chain-dashboard.png)

---

## 4. Total Groups and Total Chains

The dashboard contains two summary cards.

### Total Groups

Displays the total number of records available in the `customer_groups` table, including active and inactive groups.

### Total Chains

Displays the total number of records available in the `customer_chains` table, including active and inactive companies.

The summary counts refresh automatically after adding, editing, activating, or deactivating a company.

![Total Groups and Total Chains](../Screenshots/chain-summary-cards.png)

---

## 5. View Companies / Chain List

The Companies / Chains table displays all company records stored in the database.

### Table Columns

| Column | Description |
| --- | --- |
| Sr. No. | Displays the sequential row number. |
| Group Name | Displays the group associated with the company. |
| Company Name | Displays the company or chain name. |
| GSTN | Displays the unique 15-character GSTN number. |
| Status | Displays ACTIVE or INACTIVE status. |
| Edit | Opens the form to update company details. |
| Action | Displays Activate or Deactivate depending on the current status. |

Both ACTIVE and INACTIVE company records remain visible in the table.

![Company / Chain List](../Screenshots/chain-list.png)

---

## 6. Filter by Group

The Filter by Group feature allows administrators to view companies belonging to a particular customer group.

### Steps to Filter Companies

1. Open the **Manage Chain** dashboard.
2. Locate the **Filter by Group** panel.
3. Select **All Groups** to display all companies.
4. Select a specific group to display only companies associated with that group.
5. The company table updates according to the selected group.

Inactive groups are also displayed with an Inactive label when they are associated with existing company records.

If no companies belong to the selected group, the message below is displayed:

`No companies found for the selected group.`

![Filter by Group](../Screenshots/chain-filter-by-group.png)

---

## 7. Add Company Functionality

The Add Company feature allows administrators to register a new company under an existing active customer group.

### Required Fields

| Field | Description | Validation |
| --- | --- | --- |
| Company Name | Enter the company or chain name. | Required, maximum 255 characters. |
| GSTN Number | Enter the company's GSTN number. | Required, valid 15-character GSTIN, unique. |
| Select Group | Select the associated customer group. | Required, active groups only. |

### Steps to Add a Company

1. Open the **Manage Chain** dashboard.
2. Click the **Add Company** button.
3. Enter the Company Name.
4. Enter the GSTN Number.
5. Select an active Group from the dropdown.
6. Click **Save Company**.
7. After successful submission, the company is added to the database.
8. The dashboard refreshes and displays the newly added company.

A success message is displayed:

`Company added successfully.`

If no active groups are available, create or activate a group from the **Manage Groups** module first.

![Add Company Form](../Screenshots/add-company.png)

![Add Company Validation](../Screenshots/add-company-validation.png)

![Add Company Success](../Screenshots/add-company-success.png)

---

## 8. GSTN Validation

The system validates the GSTN number before saving or updating a company.

### GSTN Validation Rules

- GSTN number is mandatory.
- Empty or whitespace-only values are not accepted.
- Leading and trailing spaces are removed.
- Alphabetic characters are converted to uppercase.
- GSTN must contain exactly 15 characters.
- GSTN must follow the standard Indian GSTIN format.
- Duplicate GSTN numbers are not allowed.
- A GSTN number cannot be reused from an inactive company.

**Example of a valid GSTN format:**

`27AABCU9603R1ZM`

If the GSTN number already exists, the system displays:

`GSTN number already exists. Please enter a unique GSTN number.`

![GSTN Validation](../Screenshots/gstn-validation.png)

---

## 9. Edit Company Functionality

The Edit Company feature allows administrators to update the details of an existing company.

### Editable Fields

- Company Name
- GSTN Number
- Group

### Steps to Edit a Company

1. Open the **Manage Chain** dashboard.
2. Locate the company that needs to be updated.
3. Click the **Edit** button in that company's row.
4. The Edit Company form opens with the existing details.
5. Update the required fields.
6. Click **Update Company**.
7. After successful submission, the company details are updated.
8. The dashboard refreshes automatically.

The system displays a success message:

`Company updated successfully.`

### Important Validations

- Company Name cannot be empty.
- GSTN must follow the valid 15-character format.
- Duplicate GSTN numbers are not accepted.
- Only active groups can be selected when changing a company's group.
- The existing company's own GSTN number can remain unchanged.

![Edit Company Form](../Screenshots/edit-company.png)

![Edit Company Validation](../Screenshots/edit-company-validation.png)

![Edit Company Success](../Screenshots/edit-company-success.png)

---

## 10. Deactivate Company

The Deactivate Company feature allows administrators to deactivate an active company.

The system uses **soft delete**. Company records are not permanently deleted from the database.

### Steps to Deactivate a Company

1. Open the **Manage Chain** dashboard.
2. Locate an ACTIVE company.
3. Click **Deactivate** in the Action column.
4. A confirmation dialog appears with the company name and GSTN.
5. Review the company details.
6. Click **Confirm Deactivate** to proceed.
7. Click **Cancel** if you do not want to deactivate the company.

After successful deactivation:

- The company status changes from ACTIVE to INACTIVE.
- The company remains available in the database.
- The company details are preserved.
- The GSTN number remains reserved.
- The Action button changes to **Activate**.
- A success message is displayed.

`Company deactivated successfully.`

![Deactivate Confirmation](../Screenshots/chain-deactivate-confirmation.png)

![Deactivate Success](../Screenshots/chain-deactivate-success.png)

---

## 11. Activate Company

The Activate Company feature allows administrators to reactivate a previously deactivated company.

### Steps to Activate a Company

1. Open the **Manage Chain** dashboard.
2. Locate an INACTIVE company.
3. Click **Activate** in the Action column.
4. A confirmation dialog appears with the company name and GSTN.
5. Review the company details.
6. Click **Confirm Activate** to proceed.
7. Click **Cancel** if you do not want to activate the company.

After successful activation:

- The company status changes from INACTIVE to ACTIVE.
- The existing company details are preserved.
- The Action button changes to **Deactivate**.
- The dashboard refreshes automatically.
- A success message is displayed.

`Company activated successfully.`

![Activate Confirmation](../Screenshots/chain-activate-confirmation.png)

![Activate Success](../Screenshots/chain-activate-success.png)

---

## 12. Validation and Error Handling

The system displays validation messages when users enter incorrect or incomplete information.

| Condition | Message |
| --- | --- |
| Empty Company Name | Company name is required. |
| Company Name exceeds 255 characters | Company name must not exceed 255 characters. |
| Empty GSTN Number | GSTN number is required. |
| Invalid GSTN format | Enter a valid 15-character GSTN number. |
| No Group selected | Group selection is required. |
| Inactive Group selected | Only active groups can be selected. |
| Duplicate GSTN Number | GSTN number already exists. Please enter a unique GSTN number. |
| Company not found | Company was not found. |
| Deactivating an already inactive company | This company is already inactive. |
| Activating an already active company | This company is already active. |

Success and error notifications appear on the dashboard and automatically disappear after 5 seconds.

![Company Validation Messages](../Screenshots/company-validation-messages.png)

---

## 13. Security and Access Restrictions

Chain Management is accessible only to users with the Administrator (`ADMIN`) role.

| User Role | Access |
| --- | --- |
| ADMIN | Full access to view, filter, add, edit, deactivate, and activate companies. |
| SALES_PERSON | Access denied. |
| Unauthenticated User | Redirected to the Login page. |

The application uses JWT authentication and role-based authorization to protect the Chain Management module.

If a Sales Person attempts to access `/admin/chains`, the application redirects the user to the Unauthorized page.

![Sales Person Access Denied](../Screenshots/sales-person-chain-access-denied.png)

![Unauthorized Access](../Screenshots/unauthorized-access.png)

---

## 14. Database Overview

The Chain Management module uses the following MySQL tables:

### customer_groups

Stores customer group information created in Assignment 2.

| Column | Description |
| --- | --- |
| group_id | Unique group ID. |
| group_name | Name of the customer group. |
| is_active | Indicates whether the group is active or inactive. |
| created_at | Group creation date and time. |
| updated_at | Last updated date and time. |

### customer_chains

Stores company/chain information created through Assignment 3.

| Column | Description |
| --- | --- |
| chain_id | Unique auto-generated company/chain ID. |
| company_name | Name of the company. |
| gstn_no | Unique 15-character GSTN number. |
| group_id | Associated customer group ID. |
| is_active | Indicates whether the company is active or inactive. |
| created_at | Company creation date and time. |
| updated_at | Last updated date and time. |

### Database Relationship

- One customer group can have multiple companies.
- Each company is associated with a customer group through `group_id`.
- GSTN numbers are unique across company records.
- Company activation and deactivation are managed through the `is_active` column.

![Customer Chains Table Structure](../Screenshots/chain-table-structure.png)

![Customer Chains Table Records](../Screenshots/chain-table-records.png)