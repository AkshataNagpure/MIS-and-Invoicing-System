# MIS and Invoicing System End-User Guide

## 1. Introduction

The MIS and Invoicing System is used for secure, role-based access to organizational information and future invoicing features.

The authentication module allows users to:

- register as Sales Persons
- verify their email address
- sign in securely
- reset forgotten passwords
- use role-specific dashboards
- sign out manually or automatically

This guide covers current authentication and dashboard functionality. Invoicing modules are outside this implementation.

## 2. System requirements

- a current Google Chrome, Microsoft Edge, or Firefox browser
- internet access to the deployed application
- a working email address for registration verification
- access to an administrator for account activation or support

For local use, the operator may also need Java 21, MySQL, Node.js, and the project environment variables.

## 3. Opening the application

Open the application URL supplied by the administrator. Common local pages are:

| Page | Local URL |
| --- | --- |
| Login | `http://localhost:5173/login` |
| Registration | `http://localhost:5173/register` |
| Forgot password | `http://localhost:5173/forgot-password` |
| Email verification | `http://localhost:5173/verify-email` |
| Admin dashboard | `http://localhost:5173/admin/dashboard` |
| Sales dashboard | `http://localhost:5173/sales/dashboard` |

Screenshot placeholder:

![MIS and Invoicing System login page](screenshots/login-placeholder.png)

## 4. Registration

1. Open the **Create an account** link.
2. Enter your full name.
3. Enter a valid email address.
4. Enter a password that:
   - is 8–72 characters
   - contains an uppercase letter
   - contains a lowercase letter
   - contains a number
   - contains a symbol
5. Enter the same password in **Confirm password**.
6. Select **Create account**.

Public registration creates a `SALES_PERSON` account. The account begins unverified and cannot sign in until email verification succeeds.

Screenshot placeholder:

![Registration form](screenshots/register-placeholder.png)

## 5. Email verification

After registration:

1. Open the verification email if SMTP delivery is configured.
2. Open the link to `/verify-email?token=<token>`.
3. Wait for the confirmation message.
4. Select **Continue to sign in**.

Verification links expire and are single-use. If no email arrives:

- check the spam or junk folder
- confirm the email address was entered correctly
- ask the administrator to confirm SMTP configuration
- open `/verify-email` and use **Request verification link** to resend

In local development, the administrator may also use the development verification link printed by the backend, but development links must not be enabled in production.

Screenshot placeholder:

![Email verification page](screenshots/verify-email-placeholder.png)

## 6. Login

1. Open the Login page.
2. Enter the registered email address.
3. Enter the password.
4. Select **Sign in**.

An administrator is directed to the Admin Dashboard. A Sales Person is directed to the Sales Dashboard.

You cannot sign in if:

- the email or password is incorrect
- the account is inactive
- the email address is not verified

Screenshot placeholder:

![Login form](screenshots/login-form-placeholder.png)

## 7. Forgot password

1. Open **Forgot password?** from the Login page.
2. Enter the account email.
3. Select **Send reset link**.

The response does not confirm whether the email belongs to a registered account.

When SMTP is configured, the registered user receives a reset link by email. Open it before it expires.

Development environments may instead print a reset link in backend logs. This mode must not be enabled in production.

Screenshot placeholder:

![Forgot password form](screenshots/forgot-password-placeholder.png)

## 8. Reset password

1. Open the reset link.
2. Enter a new strong password.
3. Enter the password again.
4. Select **Reset password**.
5. Sign in with the new password.

The link expires after 15 minutes by default and cannot be reused. If it is invalid or expired, request another reset link.

Screenshot placeholder:

![Reset password form](screenshots/reset-password-placeholder.png)

## 9. Admin dashboard

Administrators can:

- view total Sales Person accounts
- view active Sales Person accounts
- view inactive Sales Person accounts
- view recent Sales Person registrations
- view the Sales Person user-management table
- activate or deactivate Sales Person accounts

Administrator accounts are not displayed in Sales Person User Management. Administrator accounts cannot be modified through this table.

You cannot deactivate your own account.

Screenshot placeholder:

![Admin dashboard](screenshots/admin-dashboard-placeholder.png)

## 10. User activation and deactivation

In **User management — Sales Persons**:

1. Locate the Sales Person.
2. Select **Deactivate** to make the account inactive.
3. Select **Activate** to restore access.

An inactive account cannot sign in. Dashboard data does not include the administrator account in user totals.

## 11. Sales Person dashboard

Sales Persons can view:

- a personalized welcome
- full name
- email address
- role
- account status
- the future sales module overview

Sales Persons cannot manage other users or open Admin Dashboard controls.

Screenshot placeholder:

![Sales dashboard](screenshots/sales-dashboard-placeholder.png)

## 12. Role-based access

| Account | Available access |
| --- | --- |
| `ADMIN` | Admin dashboard, user management, and sales API/profile access |
| `SALES_PERSON` | Sales dashboard and authorized sales APIs |

Opening an unauthorized page displays an Access Denied page. Backend APIs independently enforce the same role restrictions.

## 13. Logout

Select **Logout** in the dashboard header.

Logout clears the current browser JWT and returns to the Login page.

Automatic logout also occurs after:

- JWT expiration
- inactivity for the configured timeout, normally 15 minutes

## 14. Session and security behavior

The MIS and Invoicing System provides:

- BCrypt password hashing
- signed, expiring JWT authentication
- database-loaded user roles
- protected React routes
- backend role authorization
- email verification
- random, expiring, single-use reset and verification tokens
- hashed token storage
- inactive-account rejection
- generic account-recovery responses
- no password or password-hash response values
- no reset or verification token values in normal API responses

Do not share login passwords, verification links, reset links, or JWTs.

## 15. Troubleshooting

| Problem | Resolution |
| --- | --- |
| The Login page cannot connect | Confirm the backend is running on port 8080 |
| HTTP 503 | Check MySQL, JWT, or SMTP configuration |
| Invalid credentials | Recheck email and password |
| Email verification required | Complete verification or resend a link |
| Account inactive | Ask an administrator to activate it |
| Verification email missing | Check spam, sender configuration, SMTP credentials, and server logs |
| Reset email missing | Check spam and SMTP settings |
| Reset link expired | Request another password reset |
| Reset link already used | Request a fresh link |
| Access denied | Your role does not permit that page or operation |
| Dashboard cannot load | Confirm login and `/api/health` |
| Session ended unexpectedly | Sign in again; inactivity or JWT expiry may have ended it |

Health check:

```powershell
Invoke-RestMethod http://localhost:8080/api/health
```

## 16. Support information

For account support, contact the system administrator. Provide:

- the email address associated with the account
- the page where the issue occurred
- the error message
- the approximate time

Do not send passwords, JWTs, reset tokens, verification tokens, or database credentials.

## 17. Conclusion

The MIS and Invoicing System authentication module provides secure registration, login, email verification, password recovery, role-based dashboards, account status management, and protected session behavior. Future project phases can add invoicing, customer, and sales transaction modules.
