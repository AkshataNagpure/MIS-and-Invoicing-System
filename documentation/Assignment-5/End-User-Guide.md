# Assignment 5 – Zone Management

## MIS and Invoicing System — End-User Guide

## 1. Introduction and Purpose

The Zone Management module is part of the MIS and Invoicing System. It allows administrators to create, view, update, activate, and deactivate Zones (Subzones) associated with existing Brands.

A Brand can have multiple Zones (Subzones). Each Zone is associated with one Brand, and each Brand belongs to an existing Chain (Company), which belongs to a Group.

The module helps administrators organize operational locations under each Brand and maintain relationships between Groups, Chains, Brands, and Zones. For example, a Brand may have multiple Subzones representing different operational locations, such as Marol and Kurla.

### Main Features

- View all Zones and their associated Groups, Chains, and Brands.
- Add new Zones under existing Brands.
- Edit Zone names and change their associated Brands.
- Filter Zones using the available Group, Chain, and Brand filters.
- Automatically display Brands belonging to the selected parent records.
- Activate and deactivate Zones.
- Prevent deactivation of a Brand if it has associated Zones.
- View Zone information and its associated hierarchy.
- Restrict Zone Management access to administrators.

## 2. Accessing Zone Management

1. Open the MIS and Invoicing System.
2. Log in using an administrator account.
3. Navigate to **Manage SubZones** from the Admin Sidebar.
4. The Zone Management dashboard will open.

**Application Route:** `/admin/zones`

**Local Application URL:** `http://localhost:5173/admin/zones`

**Live Application:** `https://mis-and-invoicing-system-lake.vercel.app`

### Screenshot 1 – Zone Management Dashboard

![Zone Management Dashboard](../Screenshots/zone-dashboard.png)

*The dashboard displays the Zone Management page with the Admin Sidebar, summary cards, filters, and Zone list.*

## 3. Zone Management Dashboard

The dashboard provides an overview of existing Zones and their associated Groups, Chains, and Brands.

### 3.1 Summary Cards

The dashboard displays summary information about the Zone records.

| Summary Card | Description |
|---|---|
| Total Groups | Displays the total number of Groups. |
| Total Chains | Displays the number of Chains. |
| Total Brands | Displays the number of Brands. |
| Total Zones | Displays the number of Zones. |

### Screenshot 2 – Zone Summary Cards

![Zone Summary Cards](../Screenshots/zone-summary-cards.png)

*Displays the Zone summary cards on the dashboard.*

### 3.2 Zone List

The Zone table displays the following information:

| Column | Description |
|---|---|
| Sr. No. | Displays the serial number of the record. |
| Group | Displays the Group associated with the Chain. |
| Company | Displays the associated Chain (Company) name. |
| Brand | Displays the Brand associated with the Zone. |
| Zone | Displays the Zone (Subzone) name. |
| Status | Displays whether the Zone is Active or Inactive. |
| Edit | Allows administrators to update Zone information. |
| Action | Allows administrators to Activate or Deactivate a Zone. |

Group, Company, and Brand names are displayed through their existing relationships. They are not stored as duplicate columns in the Zones table.

### Screenshot 3 – Zone List

![Zone List](../Screenshots/zone-list.png)

*Displays the list of Zones with their Group, Company, Brand, Zone Name, Status, and available actions.*

## 4. Adding a New Zone

Administrators can add a new Zone under an existing Brand.

### 4.1 Steps to Add a Zone

1. Open the Zone Management dashboard.
2. Click the **Add Zone** option.
3. Enter the Zone Name in the text field.
4. Select the associated Brand from the Brand dropdown.
5. Click **Save**.
6. After successful submission, the new Zone appears in the Zone list.

### 4.2 Add Zone Form Fields

| Field | Description |
|---|---|
| Zone Name | Enter the name of the Zone (Subzone). |
| Select Brand | Select the existing Brand associated with the Zone. |

**Example:**

| Field | Sample Value |
|---|---|
| Zone Name | Marol |
| Select Brand | Persian Biryani |

*The example values should be used only if the corresponding Brand exists in the application.*

### Screenshot 4 – Add Zone Form

![Add Zone Form](../Screenshots/add-zone.png)

*Displays the form used to enter a Zone Name and select an existing Brand.*

### Screenshot 5 – Add Zone Validation

![Add Zone Validation](../Screenshots/add-zone-validation.png)

*Displays validation messages when required information is missing or invalid.*

### Screenshot 6 – Add Zone Success

![Add Zone Success](../Screenshots/add-zone-success.png)

*Displays the success message after a Zone is added successfully.*

## 5. Editing an Existing Zone

Administrators can update the name of an existing Zone or change its associated Brand.

### 5.1 Steps to Edit a Zone

1. Find the Zone in the Zone list.
2. Click the **Edit** option for that Zone.
3. Update the Zone Name if required.
4. Select another Brand if required.
5. Click **Update** or the corresponding save option.
6. The updated information appears in the Zone list.

The existing Zone ID and creation timestamp are preserved when updating a record.

### Screenshot 7 – Edit Zone Form

![Edit Zone Form](../Screenshots/edit-zone.png)

*Displays the edit form with the existing Zone information.*

### Screenshot 8 – Edit Zone Success

![Edit Zone Success](../Screenshots/edit-zone-success.png)

*Displays the updated Zone information after a successful edit.*

## 6. Filtering Zones

The dashboard provides filters to help administrators find Zones using their associated hierarchy. Administrators can filter records using a Group, a Company, a Brand, or a combination of the available filters.

### 6.1 Filter by Group

1. Open the **Filter by Group** section.
2. Select a Group from the dropdown.
3. The dependent filters display records belonging to the selected Group.
4. The Zone table displays records matching the selected Group.

### Screenshot 9 – Filter by Group

![Filter by Group](../Screenshots/zone-filter-by-group.png)

*Displays Zones filtered by the selected Group.*

### 6.2 Filter by Chain (Company)

1. Select a Chain (Company) from the Company dropdown.
2. The dependent Brand filter displays Brands belonging to the selected Company.
3. The Zone table displays Zones associated with the selected Company.

### Screenshot 10 – Filter by Chain

![Filter by Chain](../Screenshots/zone-filter-by-chain.png)

*Displays Zones belonging to the selected Chain (Company).*

### 6.3 Filter by Brand

1. Select a Brand from the Brand dropdown.
2. The Zone table displays only Zones associated with that Brand.

### Screenshot 11 – Filter by Brand

![Filter by Brand](../Screenshots/zone-filter-by-brand.png)

*Displays Zones belonging to the selected Brand.*

### 6.4 Combined Filters

Administrators can use multiple filters together to narrow down the Zone list.

1. Select a Group.
2. Select a Company belonging to that Group.
3. Select a Brand belonging to that Company.
4. The Zone table displays only records matching the selected filters.

When a parent filter changes, dependent selections that no longer belong to the selected parent should be cleared. Clearing a parent filter makes the corresponding available options selectable again.

### Screenshot 12 – Combined Zone Filters

![Combined Zone Filters](../Screenshots/zone-combined-filters.png)

*Displays the Zone list filtered using multiple hierarchy selections.*

## 7. Deactivating a Zone

Administrators can deactivate a Zone when it is no longer required.

Deactivation is performed as a soft delete. The Zone record remains in the database, and its status changes to Inactive.

### 7.1 Steps to Deactivate a Zone

1. Find the required active Zone in the Zone list.
2. Click the **Deactivate** option.
3. Review the confirmation message.
4. Confirm the action.
5. The Zone status changes to Inactive.

### Screenshot 13 – Deactivate Zone Confirmation

![Deactivate Zone Confirmation](../Screenshots/zone-deactivate-confirmation.png)

*Displays the confirmation dialog before deactivating a Zone.*

### Screenshot 14 – Deactivate Zone Success

![Deactivate Zone Success](../Screenshots/zone-deactivate-success.png)

*Displays the inactive status after successful deactivation.*

## 8. Activating an Inactive Zone

Administrators can activate an inactive Zone again.

### 8.1 Steps to Activate a Zone

1. Find an inactive Zone in the Zone list.
2. Click the **Activate** option.
3. Review and confirm the action if prompted.
4. The Zone status changes to Active.

### Screenshot 15 – Activate Zone Confirmation

![Activate Zone Confirmation](../Screenshots/zone-activate-confirmation.png)

*Displays the confirmation dialog before activating a Zone.*

### Screenshot 16 – Activate Zone Success

![Activate Zone Success](../Screenshots/zone-activate-success.png)

*Displays the active status after successful activation.*

## 9. Brand Deactivation Protection

The system prevents administrators from deactivating a Brand that has one or more associated Zones.

This protection maintains the relationship between Brands and Zones and prevents a Brand from being deactivated while dependent Zone records exist.

### 9.1 Steps to Verify

1. Open **Manage Brands**.
2. Find a Brand that has associated Zones.
3. Click the Deactivate option.
4. The system checks whether the Brand is associated with any Zones.
5. If associated Zones exist, the deactivation request is blocked and an error message is displayed.

### Screenshot 17 – Brand Deactivation Blocked

![Brand Deactivation Blocked](../Screenshots/zone-brand-deactivation-blocked.png)

*Displays the error message when attempting to deactivate a Brand that has associated Zones.*

## 10. Validation and Error Handling

The Zone Management module validates user input before saving or updating records.

| Validation | Expected Behavior |
|---|---|
| Zone Name is empty | Displays a required-field validation message. |
| Zone Name exceeds the permitted length | Rejects the invalid input. |
| Brand is not selected | Prevents saving the Zone. |
| Duplicate Zone under the same Brand | Displays a duplicate Zone validation message. |
| Invalid Zone ID | Displays an appropriate error response. |
| Unauthorized user | Prevents access to the Zone Management module. |

Zone names are checked within the same Brand. The same Zone name may be used under a different Brand, provided the database and application validation rules permit it.

### Screenshot 18 – Zone Validation Messages

![Zone Validation Messages](../Screenshots/zone-validation-messages.png)

*Displays validation messages for duplicate or otherwise invalid Zone information.*

## 11. Role-Based Access

Zone Management is available only to users with the ADMIN role.

| User Role | Access |
|---|---|
| ADMIN | Can access and manage Zones. |
| SALES_PERSON | Cannot access Zone Management. |

The application uses its existing authentication and authorization mechanism to protect Zone Management APIs and pages.

### Screenshot 19 – Unauthorized Access

![Unauthorized Access](../Screenshots/unauthorized-access.png)

*Displays the access-denied response or redirect when a Sales Person attempts to access the Admin Zone Management module.*

## 12. Database Structure

The Zone Management module uses the `zones` table.

### 12.1 Zones Table Columns

| Column | Description |
|---|---|
| zone_id | Unique identifier for each Zone. |
| zone_name | Name of the Zone (Subzone). |
| brand_id | References the associated Brand in the `brands` table. |
| is_active | Indicates whether the Zone is Active or Inactive. |
| created_at | Stores the Zone creation timestamp. |
| updated_at | Stores the latest update timestamp. |

Each Zone belongs to one Brand, while one Brand can have multiple Zones.

Group and Company information is retrieved through the existing relationships:

**Group → Chain (Company) → Brand → Zone (Subzone)**

### Screenshot 20 – Zone Table Structure

![Zone Table Structure](../Screenshots/zone-table-structure.png)

*Displays the structure of the zones table in MySQL Workbench.*

### Screenshot 21 – Zone Table Records

![Zone Table Records](../Screenshots/zone-table-records.png)

*Displays the Zone records stored in the database.*

## 13. Conclusion

The Zone Management module enables administrators to manage Zones (Subzones) associated with existing Brands. It supports adding, viewing, editing, filtering, activating, and deactivating Zone records. The module also maintains the relationship between Groups, Chains, Brands, and Zones and prevents the deactivation of a Brand when associated Zones exist. This helps ensure data consistency and organized operational management at the Zone level within the MIS and Invoicing System.

**End of Assignment 5**