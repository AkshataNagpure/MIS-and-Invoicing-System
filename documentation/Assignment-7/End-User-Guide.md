# Assignment 7 – Invoice Management System

## MIS and Invoicing System — End-User Guide

## 1. Introduction and Purpose

The Invoice Management module is part of the MIS and Invoicing System. It enables administrators to generate, view, search, preview, download, update recipient email addresses for, and delete invoices generated from active estimates.

Each invoice links directly to its associated **Estimate** and **Chain (Company)**, retrieves the Chain's **GSTIN** dynamically without hardcoding GSTIN values or tax rates, records partial and full payments sequentially, generates a downloadable PDF invoice using OpenPDF, and sends the PDF through the existing Brevo transactional email integration.

### Main Features

- Admin-only Invoice Management dashboard at `/admin/invoices`.
- **Generate Invoice** button integrated into the **Manage Estimate** table.
- Concurrency-safe sequential invoice numbering starting from `1` (`1, 2, 3, ..., 1000, 1001, ...`) with **no four-digit limit**, stored as `BIGINT`, and **never reused** after deletion.
- Automatic loading of Group, Chain, Brand, Zone, Company Name, Chain GSTIN, service, pricing, delivery date, and delivery details.
- Single **New Payment Amount** input supporting multiple partial payments and full payments.
- Automatic cumulative **Amount Paid** (`Amount Payable − Balance`) and remaining **Balance** calculations using `BigDecimal`.
- Separate payment history stored in `invoice_payments` with nullable `invoice_id` (`ON DELETE SET NULL`) so deleting an invoice preserves payment history, estimates, and chains.
- Dynamic PDF generation, inline browser preview, and file download using OpenPDF.
- Automated invoice PDF email delivery via Brevo with safe failure handling and email resend without creating duplicate invoices or payments.
- Search by Invoice Number, Estimate ID, Chain ID, or Company Name.
- Email-only update page (`/admin/invoices/:id/edit`).
- Delete invoice with confirmation dialog.

## 2. Accessing Invoice Management

1. Log in to the MIS and Invoicing System with an **ADMIN** account.
2. Open **Manage Invoices** from the Admin Sidebar, or click **Generate Invoice** on any active estimate in **Manage Estimate**.

**Application Routes:**

- Manage Invoices Dashboard: `/admin/invoices`
- Create Invoice: `/admin/invoices/create/:estimatedId`
- Update Invoice Email: `/admin/invoices/:id/edit`

*Screenshot pending – capture from the running application.*

## 3. Manage Invoices Dashboard

The dashboard displays:

- **Total Invoices** and **Matching Results** summary cards.
- **Search Invoices** input (matches Invoice Number, Estimate ID, Chain ID, or Company Name).
- **Generate from Estimate** button navigating to **Manage Estimate**.
- Invoice table columns: `Sr. No.`, `Invoice No.`, `Estimate ID`, `Chain ID`, `Company Name`, `Service Details`, `Total Qty`, `Price Per Qty`, `Total`, `PDF` (**View** preview and **PDF** download), `Edit`, `Delete`.

*Screenshot pending – capture from the running application.*

## 4. Invoice Numbering Rules

- Automatically generated on the **backend** using the concurrency-safe `invoice_number_sequence` table (`PESSIMISTIC_WRITE` lock).
- Starts from `1` and increments sequentially for every new invoice (`1, 2, 3, ..., 999, 1000, 1001, ..., 10000, ...`).
- Stored as `BIGINT` with **no four-digit restriction** and **no zero padding** (e.g., `1`, not `0001`).
- Never decremented or reused when an invoice is deleted.
- Existing invoice numbers are preserved when initializing the sequence (`COALESCE(MAX(invoice_no), 0) + 1`).

## 5. Generating an Invoice from an Estimate

1. Open **Manage Estimate** (`/admin/estimates`).
2. Select an active estimate and click **Generate Invoice**.
3. The system navigates directly to `/admin/invoices/create/:estimatedId` and loads the selected estimate's details:
   - Preview of next sequential **Invoice No** (read-only)
   - Group, Brand, and Zone metadata
   - **Estimate ID**, **Chain ID**, **Company Name**, and **Chain GSTIN** (read-only)
   - **Service Provided**, **Quantity**, **Cost per Quantity**, and **Amount Payable** (read-only)
   - **Amount Paid (Cumulative)** and **Balance** (auto-calculated in real time)
   - **Delivery Date** and **Other Delivery Details** (read-only)
4. Enter the newly received payment in **New Payment Amount (Rs.)** (must be `> 0` and `≤` remaining balance).
5. Enter the recipient **Email ID**.
6. Click **Generate Invoice**.
7. The backend locks the estimate row, validates the payment and remaining balance, allocates the next unique `invoice_no`, saves the new payment record, saves the invoice, links the payment to the invoice (`invoice_payments.invoice_id`), generates the PDF, and attempts to send it via Brevo.
8. After creation, a summary banner provides **Preview PDF**, **Download PDF**, and **Go to Manage Invoices** actions.

### Partial and Full Payment Calculation Example

For an estimate with **Amount Payable = ₹8,000.00**:

| Payment | New Payment Amount | Cumulative Amount Paid | Remaining Balance |
| --- | ---: | ---: | ---: |
| First | ₹2,000.00 | ₹2,000.00 | ₹6,000.00 |
| Second | ₹3,000.00 | ₹5,000.00 | ₹3,000.00 |
| Third | ₹3,000.00 | ₹8,000.00 | ₹0.00 |

- Every new payment is saved as a separate row in `invoice_payments`.
- **Amount Paid** on each invoice represents the cumulative amount paid up to that payment (`Amount Payable − Balance`).
- Once the remaining balance reaches `₹0.00`, no additional payments are accepted for that estimate.

*Screenshot pending – capture from the running application.*

## 6. PDF Generation, Preview, and Download

Invoices are generated dynamically using OpenPDF (`application/pdf`). No `pdf_path` column is stored in the database.

Each PDF includes:

- Invoice Number, Invoice Date, Estimate ID, and Payment Date
- Bill To details: Company/Chain Name, Group Name, Chain ID, **GSTIN** (from the associated Chain record), and Recipient Email
- Service & Delivery Details: Brand Name, Zone Name, Delivery Date, and Delivery Details
- Line item table: Service Details, Quantity, Cost per Quantity, and Amount Payable
- Totals summary: Amount Payable, Amount Paid (Cumulative), and Outstanding Balance
- **Payment History (Up to This Payment)** showing recorded payment transactions up to that invoice's payment date

You can **Preview** (`?inline=true`) or **Download** (`attachment`) the PDF immediately after creation, from **Manage Invoices**, or from **Update Invoice** without creating duplicate invoices or payments.

*Note: GSTIN is retrieved dynamically from the associated `chains` table. No hardcoded GSTIN or tax rate is applied beyond the estimate amount.*

*Screenshot pending – capture from the running application.*

## 7. Email Delivery and Failure Handling

- Reuses the existing **Brevo** transactional email integration with the generated invoice PDF attached.
- Invoice and payment records are committed **before** calling Brevo.
- If Brevo is unconfigured or unavailable, the invoice and payment remain saved once (no duplicates), and a warning message is displayed.
- Administrators can resend the invoice PDF from **Update Invoice** using **Send Invoice Email**; resending never creates another invoice or payment record.

*Screenshot pending – capture from the running application.*

## 8. Updating an Invoice

1. Open **Manage Invoices** and click **Edit** on an invoice row.
2. All invoice details remain read-only except **Email ID**.
3. Update the recipient email address and click **Update Email**.
4. Optionally click **Preview PDF**, **Download PDF**, or **Send Invoice Email**.

Updating the email address never creates a duplicate payment or invoice. If invoice amounts or service details need changes, update the associated estimate and follow the invoice regeneration process.

*Screenshot pending – capture from the running application.*

## 9. Deleting an Invoice and Payment Preservation

1. Open **Manage Invoices** and click **Delete** on an invoice row.
2. Review the confirmation dialog and click **Confirm Delete**.
3. Only the row in `invoices` is removed.
4. The associated **Estimate**, **Chain**, and **Payment History** (`invoice_payments`) remain intact, and the deleted invoice's payment record has its `invoice_id` set to `NULL` (`ON DELETE SET NULL`).
5. The deleted `invoice_no` is **never reused**.

### Payment Recovery API (Backend)

If an administrator must regenerate an invoice for a previously saved payment whose invoice was deleted, the backend provides a separate recovery endpoint:

`POST /api/admin/invoices/estimate/{estimatedId}/payments/{paymentId}/regenerate`

It accepts `{"emailId": "..."}`, reuses the existing unlinked payment record (without creating a duplicate payment), allocates the next unused sequential `invoice_no`, and rejects the request with `409 Conflict` if the payment is already linked to an invoice.

*Screenshot pending – capture from the running application.*

## 10. Validation and Error Handling

| Scenario | Expected Behavior |
| --- | --- |
| Payment amount missing | `400 Bad Request` |
| Payment amount zero or negative | `400 Bad Request` |
| Payment exceeds remaining balance | `400 Bad Request` |
| Estimate already fully paid | `400 Bad Request` |
| Inactive or missing estimate | `400` / `404` |
| Duplicate invoice for the same payment | `409 Conflict` |
| Duplicate invoice number | Rejected by DB unique constraint |
| Invalid Email ID | `400 Bad Request` |
| Brevo email failure | Invoice and payment remain saved; warning displayed |
| Concurrent payments | Locked via `PESSIMISTIC_WRITE` on estimate row to prevent overpayment |
| Concurrent invoice creation | Unique sequential numbers via `PESSIMISTIC_WRITE` on sequence table |
| Invoice number exceeds four digits | Allowed (`BIGINT`) |
| `SALES_PERSON` access | `403 Forbidden` |
| Unauthenticated access | `401 Unauthorized` |

*Screenshot pending – capture from the running application.*

## 11. Role-Based Access

| Role | Access |
| --- | --- |
| `ADMIN` | Full access to Invoice Management pages and APIs. |
| `SALES_PERSON` | Denied (`403 Forbidden`); sidebar option is hidden. |
| Unauthenticated | Redirected to login; backend returns `401 Unauthorized`. |

## 12. Database Structure

### `invoices` Table

| Column | Data Type | Notes |
| --- | --- | --- |
| `id` | `INT` | Primary Key, Auto Increment |
| `invoice_no` | `BIGINT` | UNIQUE, NOT NULL (sequential from `1`, never reused) |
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

### `invoice_payments` Table

| Column | Data Type | Notes |
| --- | --- | --- |
| `payment_id` | `INT` | Primary Key, Auto Increment |
| `estimated_id` | `INT` | NOT NULL, FK → `estimates(estimated_id)` |
| `invoice_id` | `INT NULL` | Nullable UNIQUE FK → `invoices(id) ON DELETE SET NULL` |
| `amount_paid` | `DECIMAL(12,2)` | NOT NULL |
| `balance_after` | `DECIMAL(12,2)` | NOT NULL |
| `payment_date` | `DATETIME(6)` | NOT NULL |

### `invoice_number_sequence` Table

| Column | Data Type | Notes |
| --- | --- | --- |
| `sequence_name` | `VARCHAR(50)` | Primary Key (`INVOICE_NO`) |
| `next_value` | `BIGINT` | NOT NULL (initialized from `COALESCE(MAX(invoice_no), 0) + 1`) |

Migration script: `mis-backend/src/main/resources/db/migrations/invoice_management_schema.sql`

## 13. Conclusion

The Invoice Management module delivers a secure, concurrency-safe end-to-end **Group → Chain → Brand → Zone → Estimate → Invoice** workflow in the MIS and Invoicing System with sequential `BIGINT` invoice numbering, cumulative partial/full payment tracking, Chain GSTIN retrieval, dynamic PDF preview/download, and resilient Brevo email delivery.

**End of Assignment 7**
