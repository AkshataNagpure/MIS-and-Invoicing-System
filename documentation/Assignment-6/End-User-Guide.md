# Assignment 6 – Estimate Management

## MIS and Invoicing System — End-User Guide

## 1. Introduction and Purpose

The Estimate Management module is part of the MIS and Invoicing System. It allows administrators to create, view, update, activate, and deactivate service estimates associated with existing Groups, Chains, Brands, and Zones.

Each estimate contains service details, quantity, cost per unit, estimated amount, and expected delivery information.

The module maintains the relationship between estimates and their corresponding Chain IDs for future Invoice Generation.

The organizational hierarchy followed by this module is:

**Group → Chain → Brand → Zone**

### Main Features

- View all existing estimates and their associated organizational details.
- Create new estimates under existing Groups, Chains, Brands, and Zones.
- Update existing estimate information.
- Automatically calculate the estimated amount using quantity and cost per unit.
- Filter estimates by Group, Brand, and Status.
- Activate and deactivate estimates.
- View total, active, and inactive estimate counts.
- Validate the selected organizational hierarchy.
- Restrict Estimate Management access to administrators.

## 2. Accessing Estimate Management

1. Open the MIS and Invoicing System.
2. Log in using an administrator account.
3. Navigate to **Manage Estimate** from the Admin Sidebar.
4. The Estimate Management dashboard will open.

**Application Route:** `/admin/estimates`

**Local Application URL:** `http://localhost:5173/admin/estimates`

### Screenshot 1 – Estimate Management Dashboard

![Estimate Management Dashboard](../Screenshots/estimate-dashboard.png)

*The dashboard displays the Manage Estimate page with the Admin Sidebar, summary cards, filters, and estimate listing.*

## 3. Estimate Management Dashboard

The Estimate Management dashboard provides an overview of all saved estimates.

Administrators can view estimate information, check its status, apply filters, and perform available actions.

### 3.1 Summary Cards

The dashboard displays three summary cards.

| Summary Card | Description |
|---|---|
| Total Estimates | Displays the total number of estimate records. |
| Active Estimates | Displays the number of active estimates. |
| Inactive Estimates | Displays the number of inactive estimates. |

### Screenshot 2 – Estimate Summary Cards

![Estimate Summary Cards](../Screenshots/estimate-summary-cards.png)

*Displays the Total Estimates, Active Estimates, and Inactive Estimates summary cards.*

### 3.2 Estimate Listing Table

The estimate table displays the saved estimates and their associated information.

| Column | Description |
|---|---|
| Sr. No. | Displays the serial number of the estimate. |
| Group | Displays the associated Group name. |
| Chain ID | Displays the associated Chain ID. |
| Brand | Displays the associated Brand name. |
| Zone | Displays the associated Zone name. |
| Service Details | Displays the service provided. |
| Total Units | Displays the total quantity of units. |
| Price Per Unit | Displays the cost per quantity in INR. |
| Total | Displays the calculated estimated amount in INR. |
| Status | Displays whether the estimate is Active or Inactive. |
| Edit | Allows administrators to update estimate details. |
| Action | Allows administrators to Activate or Deactivate an estimate. |

All monetary values are displayed in Indian Rupees (₹).

### Screenshot 3 – Estimate Listing

![Estimate Listing](../Screenshots/estimate-list.png)

*Displays saved estimates with their Group, Chain ID, Brand, Zone, service details, quantities, amounts, status, and available actions.*

## 4. Creating a New Estimate

Administrators can create estimates for services associated with existing organizational records.

### 4.1 Steps to Create an Estimate

1. Open the Estimate Management dashboard.
2. Click the **Create Estimate** button.
3. The Create Estimate form will open.
4. Select the required Group.
5. Select the associated Chain ID or Company Name.
6. Select the Brand.
7. Select the Zone.
8. Enter the Service Provided.
9. Enter the Total Quantity.
10. Enter the Cost Per Quantity.
11. Verify the automatically calculated Estimated Amount.
12. Select the Expected Delivery Date.
13. Enter Other Delivery Details if required.
14. Click **Create and Save Estimate**.
15. After successful submission, the new estimate appears in the dashboard.

### 4.2 Create Estimate Form Fields

| Field | Description |
|---|---|
| Select Group | Select an existing Group. |
| Select Chain ID or Company Name | Select a Chain associated with the selected Group. |
| Select Brand | Select a Brand associated with the selected Chain. |
| Select Zone | Select a Zone associated with the selected Brand. |
| Service Provided | Enter the service or maintenance details. |
| Total Quantity | Enter the number of units. |
| Cost Per Quantity | Enter the cost for each unit in INR. |
| Estimated Amount in Rs | Displays the automatically calculated total amount. |
| Expected Delivery Date | Select the expected service delivery date. |
| Other Delivery Details | Enter additional delivery instructions or address information. |

### 4.3 Sample Estimate Information

**Example 1: Shaft Maintenance**

| Field | Sample Value |
|---|---|
| Select Group | Persian Darbar |
| Select Chain ID | 2 |
| Select Brand | Panaya |
| Select Zone | Kurla |
| Service Provided | Shaft Maintenance |
| Total Quantity | 2 |
| Cost Per Quantity | 4000 |
| Estimated Amount in Rs | ₹8,000 |
| Expected Delivery Date | 15-01-2027 |
| Other Delivery Details | Service to be delivered to: Panaya Service Centre, Shop No. 12, Kurla West, Mumbai, Maharashtra – 400070. |

*The sample information is for demonstration. The selected Group, Chain, Brand, and Zone must exist in the application.*

### Screenshot 4 – Create Estimate Form

![Create Estimate Form](../Screenshots/create-estimate.png)

*Displays the form used to enter the estimate details.*

### Screenshot 5 – Cascading Dropdowns

![Cascading Dropdowns](../Screenshots/estimate-cascading-dropdowns.png)

*Displays the dependent Group, Chain, Brand, and Zone dropdown selections.*

### Screenshot 6 – Automatic Amount Calculation

![Automatic Amount Calculation](../Screenshots/estimate-amount-calculation.png)

*Displays the automatically calculated estimated amount based on the entered quantity and cost per unit.*

### Screenshot 7 – Create Estimate Validation

![Create Estimate Validation](../Screenshots/create-estimate-validation.png)

*Displays validation messages when required or invalid information is entered.*

### Screenshot 8 – Estimate Creation Success

![Estimate Creation Success](../Screenshots/create-estimate-success.png)

*Displays the success notification after an estimate is created successfully.*

## 5. Cascading Dropdown Functionality

The Create Estimate form uses dependent dropdowns to maintain the correct organizational hierarchy.

The available options depend on the previously selected parent record.

### 5.1 Group Selection

1. Select a Group from the Group dropdown.
2. The Chain dropdown displays Chains associated with that Group.
3. Chains belonging to other Groups are not displayed as valid selections.

### 5.2 Chain Selection

1. Select a Chain from the Chain dropdown.
2. The Brand dropdown displays Brands associated with the selected Chain.
3. Only valid Brands belonging to that Chain can be selected.

### 5.3 Brand Selection

1. Select a Brand from the Brand dropdown.
2. The Zone dropdown displays Zones associated with that Brand.
3. Select the required Zone.

### 5.4 Changing Parent Selections

When a parent selection changes, dependent selections that are no longer valid are cleared.

For example:

- Changing the Group clears the selected Chain, Brand, and Zone.
- Changing the Chain clears the selected Brand and Zone.
- Changing the Brand clears the selected Zone.

This prevents incorrect relationships from being submitted.

The application loads dropdown options from the existing database through backend APIs.

## 6. Automatic Estimated Amount Calculation

The system automatically calculates the estimated amount using the entered quantity and cost per unit.

**Calculation Formula:**

`Estimated Amount = Total Quantity × Cost Per Quantity`

**Example:**

| Field | Value |
|---|---:|
| Total Quantity | 10 |
| Cost Per Quantity | ₹500 |
| Estimated Amount | ₹5,000 |

The estimated amount is displayed automatically when the quantity or cost per unit changes.

The backend also calculates the final amount before saving the estimate to maintain calculation accuracy.

### Screenshot 9 – Estimated Amount Calculation

![Estimated Amount Calculation](../Screenshots/estimate-amount-calculation.png)

*Displays the calculated amount after entering the quantity and cost per unit.*

## 7. Editing an Existing Estimate

Administrators can update the details of an existing estimate.

### 7.1 Steps to Edit an Estimate

1. Open the Estimate Management dashboard.
2. Find the estimate that needs to be updated.
3. Click the **Edit** option for that estimate.
4. The form opens with the existing estimate information.
5. Update the required fields.
6. Verify the selected Group, Chain, Brand, and Zone.
7. Update the quantity or cost per unit if required.
8. Verify the automatically recalculated estimated amount.
9. Update the expected delivery date or other delivery details if required.
10. Click **Update Estimate**.
11. After successful submission, the updated information appears in the estimate table.

The existing Estimate ID and creation timestamp are preserved during an update. The latest modification timestamp is updated.

### Screenshot 10 – Edit Estimate Form

![Edit Estimate Form](../Screenshots/edit-estimate.png)

*Displays the edit form populated with the existing estimate information.*

### Screenshot 11 – Estimate Update Success

![Estimate Update Success](../Screenshots/edit-estimate-success.png)

*Displays the updated estimate information after a successful update.*

## 8. Filtering Estimates

The dashboard provides filters to help administrators find estimates using their associated Groups, Brands, and statuses.

### 8.1 Filter by Group

1. Open the **Filter by Group** section.
2. Select a Group from the dropdown.
3. The estimate table displays records associated with the selected Group.

### Screenshot 12 – Filter by Group

![Filter by Group](../Screenshots/estimate-filter-by-group.png)

*Displays estimates filtered by the selected Group.*

### 8.2 Filter by Brand

1. Open the **Filter by Brand** section.
2. Select a Brand from the dropdown.
3. The estimate table displays records associated with the selected Brand.

### Screenshot 13 – Filter by Brand

![Filter by Brand](../Screenshots/estimate-filter-by-brand.png)

*Displays estimates filtered by the selected Brand.*

### 8.3 Filter by Status

Administrators can filter estimates based on their current status.

Available options:

- All
- Active
- Inactive

Steps:

1. Open the **Filter by Status** section.
2. Select the required status.
3. The estimate table displays records matching the selected status.

### Screenshot 14 – Filter by Status

![Filter by Status](../Screenshots/estimate-filter-by-status.png)

*Displays estimates filtered by their Active or Inactive status.*

### 8.4 Combined Filters

Administrators can apply multiple filters together.

For example:

1. Select a Group.
2. Select a Brand.
3. Select a Status.
4. The table displays estimates matching all selected filters.

Click **Clear Filters** to remove the applied filters and display the complete estimate listing.

### Screenshot 15 – Combined Estimate Filters

![Combined Estimate Filters](../Screenshots/estimate-combined-filters.png)

*Displays the estimate listing filtered using multiple selections.*

## 9. Deactivating an Estimate

Administrators can deactivate an estimate when it is no longer required for active use.

Deactivation is performed as a soft status change. The estimate record remains in the database, and its status changes to Inactive.

### 9.1 Steps to Deactivate an Estimate

1. Open the Estimate Management dashboard.
2. Find the required Active estimate.
3. Click the **Deactivate** action.
4. Review the confirmation popup.
5. Confirm the deactivation.
6. The estimate status changes to Inactive.
7. The dashboard refreshes to display the updated status.

The estimate details and Estimate ID are preserved.

### Screenshot 16 – Deactivate Estimate Confirmation

![Deactivate Estimate Confirmation](../Screenshots/estimate-deactivate-confirmation.png)

*Displays the confirmation popup before deactivating an estimate.*

### Screenshot 17 – Deactivate Estimate Success

![Deactivate Estimate Success](../Screenshots/estimate-deactivate-success.png)

*Displays the estimate with its updated Inactive status.*

## 10. Activating an Inactive Estimate

Administrators can activate an inactive estimate again whenever it is required.

Activation changes the existing estimate status to Active. It does not create a new estimate record.

### 10.1 Steps to Activate an Estimate

1. Open the Estimate Management dashboard.
2. Select **Inactive** from the Status filter if required.
3. Find the estimate that needs to be activated.
4. Click the **Activate** action.
5. Review the confirmation popup.
6. Confirm the activation.
7. The estimate status changes to Active.
8. The dashboard refreshes to display the updated status.

### Screenshot 18 – Activate Estimate Confirmation

![Activate Estimate Confirmation](../Screenshots/estimate-activate-confirmation.png)

*Displays the confirmation popup before activating an estimate.*

### Screenshot 19 – Activate Estimate Success

![Activate Estimate Success](../Screenshots/estimate-activate-success.png)

*Displays the estimate with its updated Active status.*

## 11. Validation and Error Handling

The Estimate Management module validates information before creating or updating estimate records.

| Validation | Expected Behavior |
|---|---|
| Required fields are empty | Displays validation messages and prevents submission. |
| Invalid Group selection | Rejects the invalid Group relationship. |
| Chain does not belong to the selected Group | Rejects the invalid relationship. |
| Brand does not belong to the selected Chain | Rejects the invalid relationship. |
| Zone does not belong to the selected Brand | Rejects the invalid relationship. |
| Quantity is zero or negative | Prevents submission. |
| Cost is invalid or negative | Prevents submission. |
| Invalid delivery date | Rejects the invalid date. |
| Duplicate estimate | Displays an appropriate duplicate estimate error. |
| Invalid Estimate ID | Displays an appropriate error response. |
| Unauthorized user | Prevents access to Estimate Management. |
| Repeated activation or deactivation | Displays an appropriate error response. |

The backend validates the selected organizational relationships and calculates the final amount independently of the frontend.

Duplicate estimates are checked against both Active and Inactive records.

### Screenshot 20 – Estimate Validation Messages

![Estimate Validation Messages](../Screenshots/estimate-validation-messages.png)

*Displays validation or error messages for invalid estimate information.*

## 12. Role-Based Access and Database Structure

### 12.1 Role-Based Access

Estimate Management is available only to users with the ADMIN role.

| User Role | Access |
|---|---|
| ADMIN | Can access and manage Estimates. |
| SALES_PERSON | Cannot access Estimate Management. |

The Manage Estimate option is hidden from the Sales Person sidebar.

The application uses its existing authentication, JWT, and Spring Security configuration to protect the Estimate Management page and backend APIs.

### Screenshot 21 – Unauthorized Access

![Unauthorized Access](../Screenshots/unauthorized-access.png)

*Displays the access-denied response or redirect when a Sales Person attempts to access the Admin Estimate Management module.*

### 12.2 Database Structure

The Estimate Management module uses the `estimates` table.

### Estimates Table Columns

| Column | Description |
|---|---|
| estimated_id | Unique identifier for each estimate. |
| chain_id | References the associated Chain in the `chains` table. |
| group_name | Stores the associated Group name. |
| brand_name | Stores the associated Brand name. |
| zone_name | Stores the associated Zone name. |
| service | Stores the service description. |
| qty | Stores the total quantity. |
| cost_per_unit | Stores the cost per unit. |
| total_cost | Stores the calculated estimated amount. |
| delivery_date | Stores the expected delivery date. |
| delivery_details | Stores additional delivery instructions or address information. |
| is_active | Indicates whether the estimate is Active or Inactive. |
| created_at | Stores the estimate creation timestamp. |
| updated_at | Stores the latest modification timestamp. |

Each estimate is associated with a Chain through `chain_id`. The Group, Brand, and Zone details are validated against the existing organizational hierarchy when an estimate is created or updated.

**Organizational Hierarchy:**

**Group → Chain → Brand → Zone → Estimate**

### 12.3 Estimate Status Management

The `is_active` field maintains the current estimate status.

| is_active Value | Status |
|---|---|
| TRUE | Active |
| FALSE | Inactive |

Deactivation does not permanently delete an estimate. Administrators can activate the same record again.

The application does not provide permanent deletion through the Estimate Management interface.

### Screenshot 22 – Estimates Table Structure

![Estimates Table Structure](../Screenshots/estimate-table-structure.png)

*Displays the structure of the estimates table in MySQL Workbench.*

### Screenshot 23 – Estimates Table Records

![Estimates Table Records](../Screenshots/estimate-table-records.png)

*Displays the estimate records stored in the database, including their status and calculated amounts.*

## 13. Conclusion

The Estimate Management module enables administrators to create, view, update, activate, and deactivate service estimates associated with existing Groups, Chains, Brands, and Zones.

It provides cascading dropdowns, automatic amount calculations, filtering, input validation, and role-based access control.

The module maintains estimate records through soft activation and deactivation, allowing inactive estimates to be activated again without creating duplicate records.

By maintaining the correct Chain ID and organizational relationships, the module supports organized estimate management and provides a reference for future Invoice Generation within the MIS and Invoicing System.

**End of Assignment 6**