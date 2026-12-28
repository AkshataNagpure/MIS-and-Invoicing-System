# Assignment 2 – Group Management

## MIS and Invoicing System — End-User Guide

## Live Deployment

- **Frontend Application:** https://mis-and-invoicing-system-lake.vercel.app
- **Group Management Page:** https://mis-and-invoicing-system-lake.vercel.app/admin/groups
- **Backend API:** https://codeb-mis-backend.onrender.com
- **API Base URL:** https://codeb-mis-backend.onrender.com/api
- **Backend Health Check:** https://codeb-mis-backend.onrender.com/api/health

## 1. Introduction and Purpose

The Group Management module is part of the MIS and Invoicing System. It allows Administrators to create, view, update, activate, and deactivate customer groups.

The module helps administrators organize customer groups, maintain their records, and manage their active status.

It also checks whether a group is associated with a Chain before allowing deactivation.

### Main Features

- Add new customer groups.
- View all groups, including active and inactive groups.
- Edit existing group names.
- Activate inactive groups.
- Deactivate active groups using soft deletion.
- Prevent duplicate group names.
- Display total and active group counts.
- Check Chain relationships before deactivation.
- Restrict Group Management access to Administrators.

## 2. Accessing the Application

Open the application using the following link:

**Live Application:**

[https://mis-and-invoicing-system-lake.vercel.app](https://mis-and-invoicing-system-lake.vercel.app)

**Group Management Page:**

https://mis-and-invoicing-system-lake.vercel.app/admin/groups

Log in using an Administrator account to access the Admin Dashboard.

![Login Page](../Screenshots/login.png)

After successful login, the Administrator is redirected to the Admin Dashboard.

![Admin Dashboard](../Screenshots/admin-dashboard.png)

## 3. Admin Dashboard Navigation

The Admin Dashboard provides access to the administrative features of the system.

### Steps to Open Group Management

1. Log in using an Administrator account.
2. Open the Admin Dashboard.
3. Locate the **Manage Groups** option.
4. Click **Manage Groups**.

The application opens the Group Management Dashboard.

![Manage Groups Access](../Screenshots/admin-group-access.png)

## 4. Group Management Dashboard

The Group Management Dashboard provides an overview of all customer groups.

### Dashboard Information

- **Total Groups:** Total number of groups available in the system.
- **Active Groups:** Number of groups currently active.
- **Group ID:** Unique identifier assigned to each group.
- **Group Name:** Name of the customer group.
- **Status:** Current status of the group, Active or Inactive.
- **Actions:** Available actions for managing groups.

Both active and inactive groups are displayed so administrators can view existing records.

![Group Management Dashboard](../Screenshots/group-dashboard.png)

### Available Actions

The Actions column provides the following operations:

- **Edit:** Update an existing group's name.
- **Deactivate:** Change an active group's status to inactive.
- **Activate:** Change an inactive group's status to active.

The available action depends on the current status of the group.

## 5. Add Group Functionality

Administrators can create a new customer group using the Add Group option.

### Steps to Add a Group

1. Open the Group Management Dashboard.
2. Click the **Add Group** button.
3. Enter the group name.
4. Click the Save button.
5. After successful creation, the application returns to the Group Management Dashboard.

The system automatically generates a unique Group ID for the new group.

A newly created group is assigned Active status.

![Add Group Form](../Screenshots/add-group.png)

### Validation

The group name is mandatory.

The system validates the entered name and prevents:

- Empty group names.
- Duplicate group names.
- Group names containing only blank spaces.

Group names are checked without considering uppercase or lowercase differences.

For example, if a group named `Retail` already exists, creating another group named `RETAIL` is not allowed.

![Add Group Validation](../Screenshots/add-group-validation.png)

## 6. View Groups

The Group Management Dashboard displays all available groups.

Administrators can view:

- Group ID.
- Group Name.
- Group Status.
- Available actions.

Both active and inactive records remain visible in the group list.

The dashboard also displays the total number of groups and the number of active groups.

![Group List](../Screenshots/group-list.png)

![Group Status List](../Screenshots/group-status-list.png)

## 7. Update Group Name

Administrators can update the name of an existing group.

### Steps to Update a Group

1. Open the Group Management Dashboard.
2. Locate the group that needs to be updated.
3. Click the **Edit** action.
4. The existing group name appears in the form.
5. Enter the updated group name.
6. Click the Update or Save button.
7. After successful updating, the application returns to the Group Management Dashboard.

The Group ID remains unchanged when a group name is updated.

![Edit Group Form](../Screenshots/edit-group.png)

### Update Validation

The system checks that:

- The group name is not empty.
- The updated name is not already used by another group.
- The existing group record is updated instead of creating a new record.

![Edit Group Validation](../Screenshots/edit-group-validation.png)

## 8. Deactivate Group

Administrators can deactivate groups that are no longer required.

Deactivation is performed using a soft-delete approach. The group record is not permanently removed from the database. Its status is changed to Inactive.

### Steps to Deactivate a Group

1. Open the Group Management Dashboard.
2. Locate the active group.
3. Click the **Deactivate** action.
4. Review the confirmation message.
5. Confirm the deactivation.
6. After successful deactivation, the application returns to the Group Management Dashboard.
7. The group's status is displayed as Inactive.

![Deactivate Confirmation](../Screenshots/deactivate-confirmation.png)

![Deactivate Success](../Screenshots/deactivate-success.png)

### Chain Relationship Check

Before deactivating a group, the backend checks whether the group is associated with any Chain ID.

- If the group is not associated with a Chain ID, deactivation is allowed.
- If the group is associated with a Chain ID, deactivation is blocked to maintain the existing relationship.

The group status is changed only when the deactivation check is successful.

### Important Note

Deactivation does not permanently delete the group or its database record. The group remains available in the dashboard with Inactive status.

## 9. Activate Group

Administrators can activate groups that were previously deactivated.

### Steps to Activate a Group

1. Open the Group Management Dashboard.
2. Locate the inactive group.
3. Click the **Activate** action.
4. Review the confirmation message.
5. Confirm the activation.
6. After successful activation, the application returns to the Group Management Dashboard.
7. The group's status is displayed as Active.

Activation updates the existing group record instead of creating a new record. The Group ID and original creation timestamp remain unchanged.

![Activate Confirmation](../Screenshots/activate-confirmation.png)

![Activate Success](../Screenshots/activate-success.png)

## 10. Validation and Error Handling

The Group Management module includes validation and error handling to maintain accurate records.

| Situation | Expected Behaviour |
|---|---|
| Empty group name | Displays a validation message |
| Duplicate group name | Prevents group creation or update |
| Group name containing only spaces | Displays a validation message |
| Invalid group details | Displays an appropriate error |
| Group not found | Displays an appropriate error |
| Deactivation of a Chain-linked group | Prevents deactivation |
| Successful group creation | Displays a success message |
| Successful group update | Displays a success message |
| Successful activation | Displays a success message |
| Successful deactivation | Displays a success message |

The dashboard also provides loading, empty, and error states when retrieving group information.

## 11. Security and Access Restrictions

Group Management is restricted to users with the `ADMIN` role.

- Administrators can access and manage groups.
- Sales Persons cannot access administrative Group Management features.
- Backend authorization protects the Group Management APIs.
- Unauthorized requests are rejected by the system.

This ensures that only authorized Administrators can modify group information.

![Unauthorized Access](../Screenshots/sales-person-group-access-denied.png)

## 12. Database Overview

Group Management uses MySQL to store and maintain customer group records.

The `customer_groups` table stores the group information.

### Database Table: `customer_groups`

| Field | Datatype | Description |
|---|---|---|
| `group_id` | INT (Primary Key, Auto Increment) | Unique identifier for each group |
| `group_name` | VARCHAR(255) | Unique name of the customer group |
| `is_active` | BIT(1) | Indicates whether the group is active or inactive |
| `created_at` | DATETIME(6) | Date and time when the group was created |
| `updated_at` | DATETIME(6) | Date and time when the group was last updated |

### Database Operations

- A new group is stored with `is_active = true`.
- Updating a group changes its existing record.
- Deactivation updates `is_active` to `false`.
- Activation updates `is_active` to `true`.
- Existing records are retained instead of being permanently deleted.
- The Group ID and creation timestamp remain unchanged during activation, deactivation, and name updates.
- Group names must be unique.

## 13. Application Deployment

The application is deployed using the following services:

| Component | Deployment |
|---|---|
| Frontend | Vercel |
| Backend | Render |
| Database | MySQL |

### Application Links

- **Frontend:** [https://mis-and-invoicing-system-lake.vercel.app](https://mis-and-invoicing-system-lake.vercel.app)
- **Group Management:** https://mis-and-invoicing-system-lake.vercel.app/admin/groups
- **Backend:** [https://codeb-mis-backend.onrender.com](https://codeb-mis-backend.onrender.com)
- **Backend Health Check:** [https://codeb-mis-backend.onrender.com/api/health](https://codeb-mis-backend.onrender.com/api/health)
- **GitHub Repository:** [https://github.com/AkshataNagpure/MIS-and-Invoicing-System](https://github.com/AkshataNagpure/MIS-and-Invoicing-System)

## 14. Troubleshooting

### Unable to Access Group Management

- Make sure you are logged in.
- Verify that you are using an Administrator account.
- Check whether your account is active.
- Contact the system administrator if access is still unavailable.

### Unable to Add a Group

- Make sure the group name is entered.
- Check whether the group name already exists.
- Try entering a different group name.

### Unable to Update a Group

- Make sure the group name is valid.
- Check whether another group already uses the updated name.
- Try again after correcting the validation error.

### Unable to Deactivate a Group

- Confirm that the selected group is currently active.
- Check whether the group is associated with a Chain ID.
- A group linked to a Chain cannot be deactivated.

### Unable to Activate a Group

- Confirm that the selected group is currently inactive.
- Refresh the dashboard and try again.
- Check whether the backend service is available.

### Dashboard Data Not Loading

- Check your internet connection.
- Refresh the application.
- Ensure that the backend service is available.
- Try again after the backend becomes available.

## 15. Current Implementation Scope

The Group Management module includes the following functionality:

- Create customer groups.
- View all customer groups.
- Update group names.
- Activate inactive groups.
- Deactivate active groups using soft deletion.
- Display active and inactive group records.
- Display total and active group counts.
- Validate mandatory and duplicate group names.
- Check Chain relationships before deactivation.
- Restrict access to Administrators.

The Chain relationship is used for the deactivation dependency check. Chain Management functionality is documented separately in Assignment 3.

## 16. Related Documentation

For more information about the application, refer to:

- [Project README](../../README.md)
- [Assignment 1 – End User Guide](../Assignment-1/End-User-Guide.md)
- [Assignment 3 – End User Guide](../Assignment-3/End-User-Guide.md)

**End of Assignment 2 – Group Management**