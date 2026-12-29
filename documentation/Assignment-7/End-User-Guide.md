

# Assignment 7 – Invoice Management

## MIS and Invoicing System — End-User Guide

### Generate Invoice Button

The **Generate Invoice** button is available in Manage Estimates dashboard. Administrators can use this button to start the invoice generation process.

The administrator can select the required estimate and proceed to the Create Invoice page using this option.

### Screenshot – Generate Invoice Button

![Generate Invoice Button](../Screenshots/generate-invoice-button.png)

*Displays the Generate Invoice button on the Manage Estimates dashboard.*


## 1. Introduction and Purpose

The Invoice Management module is part of the MIS and Invoicing System. It allows administrators to generate, view, update, search, and delete invoices against existing estimates.

Invoices are generated when a partial or full payment is received against an estimate. The system automatically retrieves GSTIN details from the associated Chain and generates an invoice in PDF format.

The module maintains payment records and tracks the amount paid and remaining balance for each estimate.

### Main Features

- View all generated invoices.
- Generate invoices against existing estimates.
- Automatically generate unique sequential invoice numbers starting from 1.
- Record partial and full payments.
- Automatically calculate cumulative amount paid and remaining balance.
- View payment history for estimates.
- Display a message when an estimate is fully paid.
- Retrieve GSTIN details from the associated Chain.
- Preview and download invoice PDFs.
- Send generated invoices to the recipient's email address.
- Search invoices by Invoice Number, Estimate ID, Chain ID, and Company Name.
- Update the invoice email address.
- Delete invoices while preserving payment records.
- Restrict Invoice Management access to administrators.

## 2. Accessing Invoice Management

1. Open the MIS and Invoicing System.
2. Log in using an administrator account.
3. Navigate to **Manage Invoices** from the Admin Sidebar.
4. The Invoice Management dashboard will open.

**Application Route:** `/admin/invoices`

**Local Application URL:** `http://localhost:5173/admin/invoices`

### Screenshot 1 – Invoice Management Dashboard

![Invoice Management Dashboard](../Screenshots/invoice-management-access.png)

*Displays the Invoice Management page accessible through the Admin Sidebar.*

## 3. Invoice Management Dashboard

The Invoice Management dashboard provides an overview of all generated invoices.

Administrators can view invoice information, search for invoices, preview and download PDFs, update email addresses, and delete invoices.

### 3.1 Summary Cards

The dashboard displays the total number of generated invoices.

### 3.2 Invoice Search

Administrators can search for invoices using the following details:

- Invoice Number
- Estimate ID
- Chain ID
- Company Name

Enter the required invoice information in the search field. The dashboard displays matching invoice records.

Administrators can use these search options to find a particular invoice without manually checking the entire invoice listing.

### 3.3 Invoice Listing Table

The invoice table displays the saved invoice records.

| Column | Description |
|---|---|
| Sr. No. | Displays the serial number. |
| Invoice No. | Displays the unique invoice number. |
| Estimate ID | Displays the associated Estimate ID. |
| Chain ID | Displays the associated Chain ID. |
| Company Name | Displays the associated company name. |
| Service Details | Displays the service included in the invoice. |
| Total Qty | Displays the total service quantity. |
| Price Per Qty | Displays the cost per unit. |
| Total | Displays the total invoice amount. |
| Actions | Provides options to view, download, edit, and delete invoices. |

All monetary values are displayed in Indian Rupees (₹).

### 3.4 Viewing and Downloading Invoices

Administrators can use the available invoice actions:

- **View PDF:** Opens the generated invoice PDF for preview.
- **Download PDF:** Downloads the invoice PDF to the computer.
- **Edit:** Opens the Update Invoice page.
- **Delete:** Opens the invoice deletion confirmation.

The View PDF option allows administrators to check invoice details before downloading or sharing the document.

### Screenshot 2 – Invoice Dashboard

![Invoice Dashboard](../Screenshots/invoice-dashboard.png)

*Displays the invoice listing, search option, and available invoice actions.*

### Screenshot 3 – Invoice Search

![Invoice Search](../Screenshots/invoice-search.png)

*Displays the search functionality using Invoice Number, Estimate ID, Chain ID, or Company Name.*

### Screenshot 4 – View Invoice PDF Option

![View Invoice PDF Option](../Screenshots/invoice-view-pdf-option.png)

*Displays the View PDF option available for a generated invoice.*

## 4. Invoice Numbering

Invoice numbers are generated automatically by the system.

### Invoice Numbering Rules

- Invoice numbering starts from **1**.
- Each newly generated invoice receives the next sequential number.
- Invoice numbers are unique.
- There is no four-digit limit.
- Deleted invoice numbers are not reused.
- The system maintains the sequence even when multiple administrators generate invoices.

**Example:**

| Generated Invoice | Invoice Number |
|---|---:|
| First Invoice | 1 |
| Second Invoice | 2 |
| Third Invoice | 3 |
| Fourth Invoice | 4 |
| 1000th Invoice | 1000 |
| 1001st Invoice | 1001 |

## 5. Generating an Invoice from an Estimate

Administrators can generate invoices against existing estimates.

### 5.1 Steps to Generate an Invoice

1. Open the **Manage Estimates** dashboard.
2. Find the estimate for which an invoice needs to be generated.
3. Click the **Generate Invoice** button.
4. The Create Invoice page will open with the selected estimate details.
5. Verify the displayed estimate and Chain information.
6. Enter the newly received payment amount.
7. Enter the recipient's Email ID.
8. Verify the amount paid and remaining balance.
9. Click **Generate Invoice**.
10. After successful submission, the invoice is generated and saved.
11. The generated invoice PDF can be previewed and downloaded.

### 5.2 Create Invoice Form Fields

| Field | Description |
|---|---|
| Invoice No | Displays the automatically generated invoice number. |
| Estimate ID | Displays the selected Estimate ID. |
| Chain ID | Displays the associated Chain ID. |
| Company Name | Displays the associated company name. |
| GSTIN | Displays the GSTIN retrieved from the associated Chain. |
| Service Provided | Displays the service included in the estimate. |
| Quantity | Displays the estimated quantity. |
| Cost Per Quantity | Displays the cost per unit. |
| Amount Payable | Displays the total estimated amount. |
| New Payment Amount | Enter the newly received payment amount. |
| Amount Paid (Cumulative) | Displays the total amount received so far. |
| Balance | Displays the remaining amount to be paid. |
| Delivery Date | Displays the expected delivery date. |
| Other Delivery Details | Displays additional delivery instructions or address information. |
| Email ID | Enter the recipient's email address. |

Estimate-related information is automatically fetched from the selected estimate. These details are displayed as read-only fields.

### 5.3 Sample Invoice Information

**Example: First Payment**

| Field | Sample Value |
|---|---|
| Estimate ID | 1 |
| Chain ID | 2 |
| Company Name | Panaya |
| Service Provided | Shaft Maintenance |
| Quantity | 2 |
| Cost Per Quantity | ₹4,000 |
| Amount Payable | ₹8,000 |
| New Payment Amount | ₹2,000 |
| Amount Paid (Cumulative) | ₹2,000 |
| Balance | ₹6,000 |

**Example: Subsequent Payment**

If another payment of ₹3,000 is received:

| Field | Sample Value |
|---|---:|
| Amount Payable | ₹8,000 |
| Previous Amount Paid | ₹2,000 |
| New Payment Amount | ₹3,000 |
| Amount Paid (Cumulative) | ₹5,000 |
| Balance | ₹3,000 |

Each newly received payment generates a separate invoice.

### Screenshot 5 – Create Invoice Form

![Create Invoice Form](../Screenshots/create-invoice-from-estimate.png)

*Displays the Create Invoice page with the selected estimate details and payment entry field.*

## 6. Payment Calculation and Tracking

The system automatically calculates the cumulative amount paid and remaining balance whenever a new payment is recorded.

**Calculation Formulas:**

`Amount Paid (Cumulative) = Previous Amount Paid + New Payment Amount`

`Balance = Amount Payable - Amount Paid (Cumulative)`

**Example:**

Consider an estimate with an amount payable of ₹8,000.

| Payment | New Payment Amount | Cumulative Amount Paid | Remaining Balance |
|---|---:|---:|---:|
| First Payment | ₹2,000 | ₹2,000 | ₹6,000 |
| Second Payment | ₹3,000 | ₹5,000 | ₹3,000 |
| Third Payment | ₹3,000 | ₹8,000 | ₹0 |

### 6.1 Payment History

The Create Invoice page displays the payment history of the selected estimate.

Administrators can view previously recorded payments, including:

- Payment ID
- Payment Amount
- Remaining Balance After Payment
- Payment Date

This helps administrators check previous payments before recording a new payment.

### 6.2 Fully Paid Estimate

When the total amount payable has been received, the estimate is considered fully paid.

When an administrator opens the Generate Invoice option for a fully paid estimate:

- The previously recorded payment history is displayed.
- The cumulative amount paid equals the total amount payable.
- The remaining balance is ₹0.
- The system prevents additional payments.

The following message is displayed:

**"This estimate is already fully paid. No additional payments can be recorded."**

No new payment or invoice can be generated through the normal payment entry process for that fully paid estimate.

### Screenshot 6 – Payment History

![Payment History](../Screenshots/invoice-payment-history.png)

*Displays previously recorded payments for the selected estimate, including payment amounts and remaining balances.*

### Screenshot 7 – Fully Paid Estimate Message

![Fully Paid Estimate](../Screenshots/invoice-fully-paid-message.png)

*Displays the payment history and message shown when an estimate is already fully paid.*

## 7. Invoice PDF Generation and Download

After an invoice is generated successfully, the system creates an invoice PDF.

Administrators can:

1. Preview the generated invoice.
2. Download the invoice PDF.
3. Return to the Manage Invoices dashboard.

The PDF contains the following information:

- Invoice Number and Invoice Date.
- Estimate ID and Chain ID.
- Company Name and GSTIN.
- Group, Brand, and Zone details.
- Service details and quantity.
- Cost per quantity and amount payable.
- Cumulative amount paid.
- Outstanding balance.
- Recipient Email ID.
- Relevant payment history.

The payment history displayed in an invoice PDF includes payments recorded up to the payment associated with that invoice.

### Screenshot 8 – Invoice PDF Preview

![Invoice PDF Preview](../Screenshots/invoice-pdf-preview.png)

*Displays the generated invoice PDF with invoice, company, GSTIN, service, and payment details.*

## 8. Email Delivery

The system sends the generated invoice PDF to the recipient's email address entered during invoice creation.

### Email Delivery Features

- The invoice PDF is sent as an email attachment.
- The recipient email address is taken from the invoice form.
- Administrators can update the email address from the Update Invoice page.
- If email delivery fails, the invoice and payment records remain saved.
- Email delivery can be retried without generating a duplicate invoice or payment.

### Screenshot 9 – Invoice Email Delivery

![Invoice Email Delivery](../Screenshots/invoice-email-delivery.png)

*Displays the received invoice email with the invoice PDF attached.*

## 9. Updating an Existing Invoice

Administrators can update the email address associated with an existing invoice.

### 9.1 Steps to Update an Invoice

1. Open the Invoice Management dashboard.
2. Find the invoice that needs to be updated.
3. Click the **Edit** option.
4. The Update Invoice page will open with the existing invoice details.
5. Update the Email ID if required.
6. Click the **Update Invoice** button.
7. After successful submission, the updated email address is saved.

Other invoice details are displayed as read-only fields.

### Screenshot 10 – Update Invoice

![Update Invoice](../Screenshots/update-invoice-email.png)

*Displays the Update Invoice page with the existing invoice details and editable Email ID field.*

## 10. Deleting an Invoice

Administrators can delete an invoice when it is no longer required.

### 10.1 Steps to Delete an Invoice

1. Open the Invoice Management dashboard.
2. Find the invoice that needs to be deleted.
3. Click the **Delete** option.
4. Review the confirmation popup.
5. Confirm the deletion.
6. The selected invoice is deleted from the invoice listing.

**Important:**

- Deleting an invoice does not delete its associated estimate.
- The payment record is preserved in payment history (`invoice_id` is set to `NULL`).
- The deleted invoice number is not reused.

### Screenshot 11 – Delete Invoice Confirmation

![Delete Invoice Confirmation](../Screenshots/delete-invoice-confirmation.png)

*Displays the confirmation popup before deleting an invoice.*

## 11. Validation and Error Handling

The Invoice Management module validates invoice and payment information before processing a request.

| Validation | Expected Behavior |
|---|---|
| Invalid Estimate ID | Displays an appropriate error message. |
| Payment amount is empty or zero | Prevents invoice generation. |
| Negative payment amount | Prevents invoice generation. |
| Payment exceeds remaining balance | Rejects the payment. |
| Estimate is fully paid | Displays the fully paid message and prevents additional payments. |
| Duplicate invoice number | Prevents duplicate invoice numbers. |
| Invalid email address | Displays an appropriate validation error. |
| Invoice does not exist | Displays an appropriate error response. |
| Unauthorized user | Prevents access to Invoice Management. |

If email delivery fails after invoice generation, the invoice and payment information remain saved.

### Screenshot 12 – Invoice Validation Messages

![Invoice Validation Messages](../Screenshots/invoice-validation-errors.png)

*Displays validation or error messages for invalid invoice or payment information.*

## 12. Role-Based Access and Database Structure

### 12.1 Role-Based Access

Invoice Management is available only to users with the ADMIN role.

| User Role | Access |
|---|---|
| ADMIN | Can access and manage invoices. |
| SALES_PERSON | Cannot access Invoice Management. |

The application uses its existing authentication, JWT, and Spring Security configuration to protect the Invoice Management page and backend APIs.

### 12.2 Database Structure

The Invoice Management module uses the following database tables.

**1. `invoices` Table**

Purpose: Stores the main invoice details generated against estimates.

| Column | Description |
|---|---|
| id | Unique identifier for each invoice. |
| invoice_no | Unique sequential invoice number. |
| estimated_id | References the associated estimate. |
| chain_id | References the associated Chain. |
| service_details | Stores the service description. |
| qty | Stores the service quantity. |
| cost_per_qty | Stores the cost per unit. |
| amount_payable | Stores the total payable amount. |
| balance | Stores the remaining balance. |
| date_of_payment | Stores the payment date associated with the invoice. |
| date_of_service | Stores the service delivery date. |
| delivery_details | Stores additional delivery information. |
| email_id | Stores the recipient's email address. |

**2. `invoice_payments` Table**

Purpose: Stores individual payment records separately from invoices. It helps maintain payment history even when an invoice is deleted.

| Column | Description |
|---|---|
| payment_id | Unique identifier for each payment. |
| estimated_id | References the associated estimate. |
| invoice_id | References the associated invoice; can be NULL when the invoice is deleted. |
| amount_paid | Stores the newly received payment amount. |
| balance_after | Stores the remaining balance after the payment. |
| payment_date | Stores the payment date. |

**3. `invoice_number_sequence` Table**

Purpose: Maintains the next invoice number to ensure sequential and unique invoice numbering, including when multiple administrators generate invoices.

| Column | Description |
|---|---|
| sequence_name | Identifies the invoice number sequence. |
| next_value | Stores the next invoice number to be generated. |

### 12.3 Payment and Invoice Relationship

- Each invoice is associated with an existing estimate.
- Each newly recorded payment is stored as a separate payment record.
- A payment is linked to its generated invoice.
- If an invoice is deleted, its payment record is preserved in payment history (`invoice_id` set to `NULL`).

## 13. Conclusion

The Invoice Management module allows administrators to generate, view, search, update, and delete invoices against existing estimates.

It supports partial and full payments, automatic invoice numbering, GSTIN retrieval, PDF generation, email delivery, and payment tracking.

By maintaining invoice and payment records separately, the module ensures that payment information is preserved even when an invoice is deleted.

**End of Assignment 7**

