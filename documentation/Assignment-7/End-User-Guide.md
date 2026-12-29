# Assignment 7 – Invoice Management System

## MIS and Invoicing System — End-User Guide

## 1. Introduction and Purpose

The Invoice Management module is part of the MIS and Invoicing System. It enables administrators to generate, view, search, download, update email addresses for, and delete invoices created from active estimates.

Each invoice links directly to its associated **Estimate** and **Chain (Company)**, retrieves the Chain's **GSTN** dynamically without hardcoding GST rates, supports partial and full payments with preserved payment history, generates a downloadable PDF invoice using OpenPDF, and sends the PDF via the existing Brevo transactional email integration.

### Main Features

- Admin-only Invoice Management dashboard at `/admin/invoices`.
- **Generate Invoice** button integrated directly into the **Manage Estimate** table.
- Automatic unique invoice number generation (`invoice_no`).
- Automatic retrieval of Estimate, Chain, Brand, Zone, Service, Pricing, Delivery, and GSTN details.
- Partial and full payment support with automatic outstanding balance calculation (`Balance = Amount Payable − Amount Paid`).
- Independent payment history stored in `invoice_payments` so deleting an invoice never deletes payments, estimates, or chains.
- Duplicate invoice prevention for the same payment.
- Downloadable PDF invoice generated via OpenPDF.
- Automated invoice PDF email delivery via Brevo, with safe failure handling that never creates duplicate invoices.
- Search by Invoice Number, Estimate ID, Chain ID, or Company Name.
- Email-only update page (`/admin/invoices/:id/edit`).
- Delete invoice with confirmation dialog while allowing safe regeneration from preserved payments.

## 2. Accessing Invoice Management

1. Log in to the MIS and Invoicing System with an **ADMIN** account.
2. Open **Manage Invoices** from the Admin Sidebar (or click **Generate Invoice** on any active estimate in **Manage Estimate**).

**Application Routes:**

- Invoice Dashboard: `/admin/invoices`
- Create Invoice: `/admin/invoices/create/:estimatedId`
- Update Invoice Email: `/admin/invoices/:id/edit`

*Screenshot pending – capture from the running application.*

## 3. Manage Invoices Dashboard

The dashboard displays:

- **Total Invoices** and **Matching Results** summary cards.
- **Search Invoices** input (matches Invoice No., Estimate ID, Chain ID, or Company Name).
- **Generate from Estimate** button linking to **Manage Estimate**.
- Invoice table columns: `Sr. No.`, `Invoice No.`, `Estimate ID`, `Chain ID`, `Company Name`, `Service Details`, `Total Qty`, `Price Per Qty`, `Total`, `PDF`, `Edit`, `Delete`.

*Screenshot pending – capture from the running application.*

## 4. Generating an Invoice from an Estimate

1. Open **Manage Estimate** (`/admin/estimates`).
2. Locate an **ACTIVE** estimate and click **Generate Invoice**.
3. The **Create Invoice** page loads automatically with:
   - Auto-generated **Invoice No.**
   - Read-only Estimate ID, Chain ID, Company Name, Chain GSTN, Service Provided, Quantity, Cost per Quantity, Amount Payable (Rs.), Amount Paid (Rs.), Balance (Rs.), Delivery Date, and Other Delivery Details.
4. Under **Payment Details**, choose either:
   - **Record new partial / full payment** and enter the amount received (must be `> 0` and `≤` remaining balance), or
   - **Use existing uninvoiced payment** (useful when a payment was recorded earlier or when regenerating after deleting an invoice).
5. Enter a valid recipient **Email ID**.
6. Click **Generate Invoice**.

### Email Failure Handling

The invoice record is committed to the database before calling the Brevo email API. If Brevo is not configured or temporarily unavailable, the invoice is still saved once (preventing duplicates), and a warning banner informs the administrator. You can later download the PDF or resend the email from the **Update Invoice** page.

*Screenshot pending – capture from the running application.*

## 5. PDF Invoice Generation

Click **PDF** on any invoice row (or **Download PDF** on the Update Invoice page) to download `invoice-<invoiceNo>.pdf`. The PDF includes:

- Invoice Number, Estimate ID, and Payment Date
- Bill To details (Company Name, Group, Chain ID, GSTN from the Chain record, Email ID)
- Service & Delivery Details (Brand, Zone, Service Date, Delivery Details)
- Line item table (`Service Details`, `Qty`, `Cost per Qty`, `Amount Payable`)
- Totals summary (`Amount Payable`, `Amount Paid`, `Balance Due`)
- Payment History table showing all partial/full payments recorded against the estimate

*Note: GSTN is pulled directly from the associated `chains` record. No hardcoded GST tax rate is added beyond the estimate amount.*

*Screenshot pending – capture from the running application.*

## 6. Updating an Invoice

1. On **Manage Invoices**, click **Edit** on the desired invoice.
2. All invoice details remain read-only except **Email ID**.
3. Enter the updated email address and click **Update Email**.
4. Optionally click **Send Invoice Email** to deliver the PDF to the updated address.

If service, quantity, price, or delivery details must change, update the associated estimate and follow the invoice regeneration workflow.

*Screenshot pending – capture from the running application.*

## 7. Deleting an Invoice

1. On **Manage Invoices**, click **Delete** on an invoice row.
2. Review the confirmation popup.
3. Click **Confirm Delete**.

Only the row in `invoices` is removed. The associated **Estimate**, **Chain**, and **Payment History** (`invoice_payments`) remain intact so the invoice can be regenerated safely from **Manage Estimate** when needed.

*Screenshot pending – capture from the running application.*

## 8. Validation and Error Handling

| Scenario | Expected Behavior |
| --- | --- |
| No payment provided or selected | Rejected (`400 Bad Request`). |
| Payment `<= 0` or exceeding remaining balance | Rejected (`400 Bad Request`). |
| Estimate already fully paid | New payment rejected (`400 Bad Request`). |
| Inactive or missing estimate | Rejected (`400` / `404`). |
| Duplicate invoice for the same payment | Rejected (`409 Conflict`). |
| Invalid Email ID | Rejected (`400 Bad Request`). |
| Brevo email failure | Invoice remains saved once; warning displayed (`emailSent: false`). |
| Unauthorized / Sales Person request | Rejected (`401` / `403`). |

*Screenshot pending – capture from the running application.*

## 9. Role-Based Access

| Role | Access |
| --- | --- |
| `ADMIN` | Full access to Invoice Management pages and APIs. |
| `SALES_PERSON` | Denied (`403 Forbidden`); sidebar option is not exposed. |
| Unauthenticated | Redirected to login; backend returns `401 Unauthorized`. |

## 10. Database Structure

### `invoices` Table

| Column | Data Type | Notes |
| --- | --- | --- |
| `id` | `INT` | Primary Key, Auto Increment |
| `invoice_no` | `INT` | UNIQUE, NOT NULL |
| `estimated_id` | `INT` | NOT NULL, FK → `estimates(estimated_id)` |
| `chain_id` | `INT` | NOT NULL, FK → `chains(chain_id)` |
| `service_details` | `VARCHAR(50)` | NOT NULL |
| `qty` | `INT` | NOT NULL |
| `cost_per_qty` | `DECIMAL(12,2)` | NOT NULL |
| `amount_payable` | `DECIMAL(12,2)` | NOT NULL |
| `balance` | `DECIMAL(12,2)` | NOT NULL |
| `date_of_payment` | `DATETIME(6)` | NOT NULL |
| `date_of_service` | `DATE` | NOT NULL |
| `delivery_details` | `VARCHAR(100)` | Nullable |
| `email_id` | `VARCHAR(255)` | NOT NULL |

*Amount Paid is always calculated dynamically as `amount_payable - balance`. No `payment_id`, `amount_paid`, `gst_details`, `pdf_path`, `email_status`, or extra timestamp columns are stored on `invoices`.*

### `invoice_payments` Table

| Column | Data Type | Notes |
| --- | --- | --- |
| `payment_id` | `INT` | Primary Key, Auto Increment |
| `estimated_id` | `INT` | NOT NULL, FK → `estimates(estimated_id)` |
| `amount_paid` | `DECIMAL(12,2)` | NOT NULL |
| `balance_after` | `DECIMAL(12,2)` | NOT NULL |
| `payment_date` | `DATETIME(6)` | NOT NULL |

Migration script: `mis-backend/src/main/resources/db/migrations/invoice_management_schema.sql`

## 11. Conclusion

The Invoice Management module completes the end-to-end **Group → Chain → Brand → Zone → Estimate → Invoice** workflow in the MIS and Invoicing System with accurate partial/full payment tracking, Chain GSTN lookup, PDF generation, email delivery, and strict Admin-only security.

**End of Assignment 7**
