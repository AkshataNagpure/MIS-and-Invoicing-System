# Assignment 4 – Brand Management

## MIS and Invoicing System — End-User Guide


## 1. Introduction and Purpose

The Brand Management module is part of the MIS and Invoicing System. It allows administrators to create, view, update, activate, and deactivate Brands associated with existing Chains (Companies).

A Chain (Company) can have multiple Brands. Each Brand is associated with one Chain, and each Chain belongs to an existing Group.

The module helps administrators organize Brand information and maintain relationships between Groups, Chains, and Brands.

### Main Features

- View all Brands and their associated Groups and Chains.
- Add new Brands under existing active Chains.
- Edit Brand names and change their associated Chains.
- Filter Brands by Group and Company.
- Automatically display Companies belonging to the selected Group.
- Activate and deactivate Brands.
- Prevent deactivation of a Chain if it has associated Brands.
- View summary counts for Groups, Chains, and Brands.
- Restrict Brand Management access to administrators.

## 2. Accessing Brand Management

1. Open the MIS and Invoicing System.
2. Log in using an administrator account.
3. Navigate to **Manage Brands** from the Admin Sidebar.
4. The Brand Management dashboard will open.

**Application Route:** `/admin/brands`

**Local Application URL:** `http://localhost:5173/admin/brands`

**Live Application:** `https://mis-and-invoicing-system-lake.vercel.app`

### Screenshot 1 – Brand Management Dashboard

![Brand Management Dashboard](../Screenshots/brand-dashboard.png)

*The dashboard displays the Brand Management page with the Admin Sidebar, summary cards, filters, and Brand list.*

## 3. Brand Management Dashboard

The dashboard provides an overview of existing Groups, Chains (Companies), and Brands.

### 3.1 Summary Cards

The dashboard displays the following summary cards:

| Summary Card | Description |
|---|---|
| Total Groups | Displays the total number of Groups. |
| Total Chains | Displays the total number of Chains (Companies). |
| Total Brands | Displays the total number of Brands. |

The summary values are retrieved from the database.

### Screenshot 2 – Brand Summary Cards

![Brand Summary Cards](../Screenshots/brand-summary-cards.png)

*Displays the Total Groups, Total Chains, and Total Brands summary cards.*

### 3.2 Brand List

The Brand table displays the following information:

| Column | Description |
|---|---|
| Sr. No. | Displays the serial number of the record. |
| Group | Displays the Group associated with the Chain. |
| Company | Displays the associated Chain (Company) name. |
| Brand | Displays the Brand name. |
| Status | Displays whether the Brand is Active or Inactive. |
| Edit | Allows administrators to update Brand information. |
| Action | Allows administrators to Activate or Deactivate a Brand. |

Group and Company names are displayed through their existing relationships. They are not stored as duplicate columns in the Brands table.

### Screenshot 3 – Brand List

![Brand List](../Screenshots/brand-list.png)

*Displays the list of Brands with their Group, Company, Brand Name, Status, and available actions.*

## 4. Adding a New Brand

Administrators can add a new Brand under an existing active Chain (Company).

### 4.1 Steps to Add a Brand

1. Open the Brand Management dashboard.
2. Click the **Add Brand** option.
3. Enter the Brand Name in the text field.
4. Select an existing active Company from the Company dropdown.
5. Click **Save**.
6. After successful submission, the new Brand appears in the Brand list.

### 4.2 Add Brand Form Fields

| Field | Description |
|---|---|
| Brand Name | Enter the name of the Brand. |
| Select Company | Select the existing active Chain (Company) associated with the Brand. |

**Example:**

| Field | Sample Value |
|---|---|
| Brand Name | Persian Biryani |
| Select Company | Persian Darbar Nashik |

*The example values should be used only if the corresponding Company exists in the application.*

### Screenshot 4 – Add Brand Form

![Add Brand Form](../Screenshots/add-brand.png)

*Displays the form used to enter a Brand Name and select an existing Company.*

### Screenshot 5 – Add Brand Validation

![Add Brand Validation](../Screenshots/add-brand-validation.png)

*Displays validation messages when required information is missing or invalid.*

### Screenshot 6 – Add Brand Success

![Add Brand Success](../Screenshots/add-brand-success.png)

*Displays the success message after a Brand is added successfully.*

## 5. Editing an Existing Brand

Administrators can update the name of an existing Brand or change its associated Company.

### 5.1 Steps to Edit a Brand

1. Find the Brand in the Brand list.
2. Click the **Edit** option for that Brand.
3. Update the Brand Name if required.
4. Select another Company if required.
5. Click **Update** or the corresponding save option.
6. The updated information appears in the Brand list.

The existing Brand ID and creation timestamp are preserved when updating a record.

### Screenshot 7 – Edit Brand Form

![Edit Brand Form](../Screenshots/edit-brand.png)

*Displays the edit form with the existing Brand information.*

### Screenshot 8 – Edit Brand Success

![Edit Brand Success](../Screenshots/edit-brand-success.png)

*Displays the updated Brand information after a successful edit.*

## 6. Filtering Brands

The dashboard provides two filters to help administrators find Brands. Administrators can filter records using a Group, a Company, or both filters together.

### 6.1 Filter by Group

1. Open the **Filter by Group** section.
2. Select a Group from the dropdown.
3. The Company filter automatically displays only the Companies belonging to the selected Group.
4. The Brand table displays records matching the selected Group.

### Screenshot 9 – Filter by Group

![Filter by Group](../Screenshots/brand-filter-by-group.png)

*Displays Brands filtered by the selected Group.*

### 6.2 Filter by Company

1. Open the **Filter by Company** section.
2. Select a Company from the dropdown.
3. The Brand table displays only Brands associated with that Company.

### Screenshot 10 – Filter by Company

![Filter by Company](../Screenshots/brand-filter-by-company.png)

*Displays Brands belonging to the selected Company.*

### 6.3 Combined Group and Company Filters

Administrators can use both filters together.

1. Select a Group.
2. Select a Company belonging to that Group.
3. The Brand table displays only Brands matching both selections.

If the Group selection changes, the Company selection is cleared when it no longer belongs to the selected Group. Clearing the Group filter makes all available Companies selectable again.

### Screenshot 11 – Combined Group and Company Filters

![Combined Brand Filters](../Screenshots/brand-combined-filters.png)

*Displays the Brand list filtered by both Group and Company.*

## 7. Deactivating a Brand

Administrators can deactivate a Brand when it is no longer required.

Deactivation is performed as a soft delete. The Brand record remains in the database, and its status changes to Inactive.

### 7.1 Steps to Deactivate a Brand

1. Find the required active Brand in the Brand list.
2. Click the **Deactivate** option.
3. Review the confirmation message.
4. Confirm the action.
5. The Brand status changes to Inactive.

### Screenshot 12 – Deactivate Brand Confirmation

![Deactivate Brand Confirmation](../Screenshots/brand-deactivate-confirmation.png)

*Displays the confirmation dialog before deactivating a Brand.*

### Screenshot 13 – Deactivate Brand Success

![Deactivate Brand Success](../Screenshots/brand-deactivate-success.png)

*Displays the inactive status after successful deactivation.*

## 8. Activating an Inactive Brand

Administrators can activate an inactive Brand again.

### 8.1 Steps to Activate a Brand

1. Find an inactive Brand in the Brand list.
2. Click the **Activate** option.
3. Review and confirm the action if prompted.
4. The Brand status changes to Active.

### Screenshot 14 – Activate Brand Confirmation

![Activate Brand Confirmation](../Screenshots/brand-activate-confirmation.png)

*Displays the confirmation dialog before activating a Brand.*

### Screenshot 15 – Activate Brand Success

![Activate Brand Success](../Screenshots/brand-activate-success.png)

*Displays the active status after successful activation.*

## 9. Chain (Company) Deactivation Protection

The system prevents administrators from deactivating a Chain (Company) that has one or more associated Brands.

This protection maintains the relationship between Chains and Brands and prevents a Chain from being deactivated while dependent Brand records exist.

### 9.1 Steps to Verify

1. Open **Manage Chain**.
2. Find a Chain (Company) that has associated Brands.
3. Click the Deactivate option.
4. The system checks whether the Chain is associated with any Brands.
5. If associated Brands exist, the deactivation request is blocked and an error message is displayed.

**Expected Message:**

"This company cannot be deactivated because it is associated with one or more brands."

### Screenshot 16 – Chain Deactivation Blocked

![Chain Deactivation Blocked](../Screenshots/brand-company-deactivation-blocked.png)

*Displays the error message when attempting to deactivate a Chain (Company) that has associated Brands.*

## 10. Validation and Error Handling

The Brand Management module validates user input before saving or updating records.

| Validation | Expected Behavior |
|---|---|
| Brand Name is empty | Displays a required-field validation message. |
| Brand Name exceeds 50 characters | Rejects the invalid input. |
| Company is not selected | Prevents saving the Brand. |
| Duplicate Brand under the same Company | Displays a duplicate Brand validation message. |
| Inactive Company selected for a new Brand | Prevents adding the Brand. |
| Invalid Brand ID | Displays an appropriate error response. |
| Unauthorized user | Prevents access to the Brand Management module. |

Brand names are checked without case sensitivity within the same Company. The same Brand name can be used under a different Company.

### Screenshot 17 – Brand Validation Messages

![Brand Validation Messages](../Screenshots/brand-validation-messages.png)

*Displays validation messages for duplicate or otherwise invalid Brand information.*

## 11. Role-Based Access

Brand Management is available only to users with the ADMIN role.

| User Role | Access |
|---|---|
| ADMIN | Can access and manage Brands. |
| SALES_PERSON | Cannot access Brand Management. |

The application uses its existing authentication and authorization mechanism to protect Brand Management APIs and pages.

### Screenshot 18 – Unauthorized Access

![Unauthorized Access](../Screenshots/unauthorized-access.png)

*Displays the access-denied response or redirect when a Sales Person attempts to access the Admin Brand Management module.*

## 12. Database Structure

The Brand Management module uses the `brands` table.

### 12.1 Brands Table Columns

| Column | Description |
|---|---|
| brand_id | Unique identifier for each Brand. |
| brand_name | Name of the Brand. |
| chain_id | References the associated Chain (Company) in the `chains` table. |
| is_active | Indicates whether the Brand is Active or Inactive. |
| created_at | Stores the Brand creation timestamp. |
| updated_at | Stores the latest update timestamp. |

Each Brand belongs to one Chain, while one Chain can have multiple Brands.

Group and Company information is retrieved through the existing relationships:

**Group → Chain (Company) → Brand**

### Screenshot 19 – Brand Table Structure

![Brand Table Structure](../Screenshots/brand-table-structure.png)

*Displays the structure of the brands table in MySQL Workbench.*

### Screenshot 20 – Brand Table Records

![Brand Table Records](../Screenshots/brand-table-records.png)

*Displays the Brand records stored in the database.*

## 13. Conclusion

The Brand Management module enables administrators to manage Brands associated with existing Chains. It supports adding, viewing, editing, filtering, activating, and deactivating Brand records. The module also maintains the relationship between Groups, Chains, and Brands and prevents the deactivation of a Chain when associated Brands exist. This helps ensure data consistency and organized brand management within the MIS and Invoicing System.

**End of Assignment 4**