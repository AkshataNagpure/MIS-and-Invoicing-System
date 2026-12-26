# MIS and Invoicing System (CodeB)
## Live Deployment

- **Frontend Application:** https://mis-and-invoicing-system-lake.vercel.app
- **Backend API:** https://codeb-mis-backend.onrender.com
- **API Base URL:** https://codeb-mis-backend.onrender.com/api
- **Backend Health Check:** https://codeb-mis-backend.onrender.com/api/health

### Application Pages

- Login: https://mis-and-invoicing-system-lake.vercel.app/login
- Registration: https://mis-and-invoicing-system-lake.vercel.app/register
- Email Verification: https://mis-and-invoicing-system-lake.vercel.app/verify-email
- Forgot Password: https://mis-and-invoicing-system-lake.vercel.app/forgot-password
- Reset Password: https://mis-and-invoicing-system-lake.vercel.app/reset-password
- Admin Dashboard: https://mis-and-invoicing-system-lake.vercel.app/admin
- Sales Person Dashboard: https://mis-and-invoicing-system-lake.vercel.app/sales

**Note:** Dashboard pages require authentication. Verification and reset-password pages require valid tokens.
## 1. Cover Page / Project Information

| Item | Information |
| --- | --- |
| Project | MIS and Invoicing System (CodeB) |
| Document | End-User Guide |
| For | Administrators and Sales Persons |
| Version | 1.0 |
| Last updated | December 26, 2026 |

This guide covers the features currently available in the application. Screenshot locations below are placeholders; replace them with genuine screenshots captured from the running application.

---

## Table of Contents

1. [Cover Page / Project Information](#1-cover-page--project-information)
2. [Introduction](#2-introduction)
3. [Purpose of the Application](#3-purpose-of-the-application)
4. [System Requirements](#4-system-requirements)
5. [How to Access the Application](#5-how-to-access-the-application)
6. [User Registration](#6-user-registration)
7. [Email Verification](#7-email-verification)
8. [Resend Verification Email](#8-resend-verification-email)
9. [User Login](#9-user-login)
10. [Forgot Password](#10-forgot-password)
11. [Reset Password](#11-reset-password)
12. [Admin Dashboard](#12-admin-dashboard)
13. [Admin User Management](#13-admin-user-management)
14. [Sales Person Dashboard](#14-sales-person-dashboard)
15. [Role-Based Access Control](#15-role-based-access-control)
16. [Logout](#16-logout)
17. [Session Management / Timeout](#17-session-management--timeout)
18. [Error Messages and Troubleshooting](#18-error-messages-and-troubleshooting)
19. [Security Guidelines](#19-security-guidelines)
20. [Demo Login Credentials](#20-demo-login-credentials)
21. [Support Information](#21-support-information)

---

## 2. Introduction

The MIS and Invoicing System (CodeB) currently provides account registration, email verification, sign-in, password recovery, and role-specific dashboards. It gives Administrators tools to review and manage Sales Person accounts.

The invoicing, customer, and transaction workflows are not currently available. The Sales Person dashboard includes an overview of planned sales areas, but those areas are not working invoicing or customer-management features.

## 3. Purpose of the Application

The application provides a controlled way for authorized users to:

- Create and verify a Sales Person account.
- Sign in and reach the dashboard allowed for their role.
- Recover access if they forget their password.
- Allow Administrators to view Sales Person account totals and activate or deactivate Sales Person accounts.

Public registration does not create Administrator accounts. Administrator access is provisioned separately by an authorized system operator.

## 4. System Requirements

- A current version of Google Chrome, Microsoft Edge, Firefox, or another modern browser.
- An internet connection to open the hosted application.
- A working email inbox that can receive verification and password-reset messages.
- A registered account that is active and, for public registrations, email-verified.

The interface is responsive and can be used on desktop and mobile screen sizes. A system administrator may provide additional organization-specific requirements.

## 5. How to Access the Application

Open the configured production website:

**[Open MIS and Invoicing System](https://mis-and-invoicing-system-lake.vercel.app)**

If this address is unavailable, contact the system administrator for the current application link. Use only a link confirmed by your organization.

The main pages are:

| Page | Purpose |
| --- | --- |
| Login | Sign in to an existing account |
| Registration | Create a Sales Person account |
| Forgot password | Request a password-reset email |
| Email verification | Verify an account or request another verification email |
| Reset password | Set a new password from a valid reset link |
| Admin dashboard | Review Sales Person totals and recent registrations |
| Sales Person dashboard | View your profile and the sales-area overview |

## 6. User Registration

Public registration creates an **ACTIVE Sales Person account**. It does not create an Administrator account.

1. Open the application and select **Create an account**.
2. Enter your full name and email address.
3. Choose a password that:
   - is 8 to 72 characters long;
   - contains uppercase and lowercase letters;
   - contains a number and a symbol; and
   - contains no spaces.
4. Enter the same password in **Confirm password**.
5. Select **Create account**.
6. Wait for the confirmation message and check the inbox for the email address you entered.

**Expected result:** The application confirms the registration and instructs you to verify your email before signing in. If the email address is already registered, the application reports that the account already exists; use Login or Forgot password instead.

![Screenshot placeholder — capture the actual Registration page and insert it at screenshots/register-page.png](screenshots/register-page.png)

## 7. Email Verification

Publicly registered users must verify their email before they can sign in. Verification links normally expire after 24 hours and can be used once.

1. Open the verification email from the MIS and Invoicing System.
2. Select its verification link. It opens the Email Verification page and checks the link automatically.
3. Wait for the success message.
4. Select **Continue to sign in**.

**Expected result:** The page confirms that your email address was verified. You can then sign in.

If the link reports that it is invalid or expired, use the verification page to request another email. Do not forward or share the verification link.

![Screenshot placeholder — capture the actual Email Verification page and insert it at screenshots/email-verification-page.png](screenshots/email-verification-page.png)

## 8. Resend Verification Email

Use this option if the original verification email did not arrive or the link expired.

1. Open the **Email Verification** page from the application.
2. Enter the email address used during registration.
3. Select **Request verification link**.
4. Check your inbox and spam/junk folder for a new message.
5. Open the newest verification email and follow its link.

**Expected result:** The page displays a general confirmation message. For privacy, it does not tell you whether an account exists or whether it is already verified. Only the newest valid link should be used.

The same Email Verification page screenshot above may be used for this section; capture a separate screenshot if the resend form is shown more clearly.

## 9. User Login

1. Open the Login page.
2. Enter your registered email address and password.
3. Select **Sign in**.
4. If the sign-in succeeds, the application opens the dashboard associated with your role:
   - **ADMIN** opens the Admin Dashboard.
   - **SALES_PERSON** opens the Sales Person Dashboard.

**Expected result:** You see your role-specific dashboard. An unverified or inactive account cannot sign in. If your account is unverified, complete email verification; if it is inactive, contact an Administrator.

![Screenshot placeholder — capture the actual Login page and insert it at screenshots/login-page.png](screenshots/login-page.png)

## 10. Forgot Password

1. On the Login page, select **Forgot password?**.
2. Enter the email address associated with your account.
3. Select **Send reset link**.
4. Check your inbox and spam/junk folder.

**Expected result:** The page shows a general confirmation that instructions will be sent if an account exists. This message is the same for registered and unregistered email addresses.

When the email arrives, use its link promptly. A reset link normally expires after 15 minutes and can be used once.

![Screenshot placeholder — capture the actual Forgot Password page and insert it at screenshots/forgot-password-page.png](screenshots/forgot-password-page.png)

## 11. Reset Password

1. Open the password-reset link from the email.
2. Enter a new password that meets the password requirements shown on the page.
3. Enter the same password in **Confirm new password**.
4. Select **Reset password**.
5. After the success message, select **Sign in** and use the new password.

**Expected result:** The new password is saved. The reset link cannot be used again. If it has expired or was already used, return to Forgot password and request a new link.

![Screenshot placeholder — capture the actual Reset Password page and insert it at screenshots/reset-password-page.png](screenshots/reset-password-page.png)

## 12. Admin Dashboard

The Admin Dashboard presents account information for **Sales Person accounts only**:

- **Total users:** all Sales Person accounts, including active and inactive accounts.
- **Active users:** Sales Person accounts currently allowed to sign in.
- **Inactive users:** Sales Person accounts that cannot sign in.
- **Recently registered users:** up to five of the newest Sales Person registrations, with their name, email, and role.
- The dashboard includes a **User management — Sales Persons** table.

Administrator accounts are excluded from these counts, recent registrations, and the Sales Person management table. The dashboard does not display invoicing or transaction reports.

![Screenshot placeholder — capture the actual Admin Dashboard summary and recent registrations, then insert it at screenshots/admin-dashboard.png](screenshots/admin-dashboard.png)

## 13. Admin User Management

The **User management — Sales Persons** table displays each Sales Person's name, email address, account status, email-verification state, and an available status action.

To change a Sales Person's account status:

1. Open the Admin Dashboard and find the **User management — Sales Persons** table.
2. Locate the Sales Person by name or email.
3. Check the current status and verification state.
4. Select **Deactivate** to make an active account inactive, or **Activate** to restore an inactive account.
5. Confirm the updated status shown in the table.

**Expected result:** An inactive Sales Person can no longer sign in. Activating the account restores the ability to sign in, provided the email is verified.

Administrators can change Sales Person account status only. The table does not provide account deletion, role changes, password changes, or management of Administrator accounts. An Administrator cannot deactivate their own account through this feature.

![Screenshot placeholder — capture the actual Admin User Management table and insert it at screenshots/admin-user-management.png](screenshots/admin-user-management.png)

## 14. Sales Person Dashboard

The Sales Person Dashboard currently provides:

- A personalized welcome using the signed-in user's name.
- Profile information: name, email address, role, and account status.
- A **Sales module overview** showing planned sales-management and customer-activity areas.

The overview cards are informational. Customer management, sales transactions, and invoicing workflows are not implemented and cannot be performed from this dashboard.

![Screenshot placeholder — capture the actual Sales Person Dashboard and insert it at screenshots/sales-person-dashboard.png](screenshots/sales-person-dashboard.png)

## 15. Role-Based Access Control

| Role | Current access |
| --- | --- |
| **ADMIN** | Admin Dashboard, Sales Person account totals and recent registrations, Sales Person account activation/deactivation, and the Sales profile/dashboard view |
| **SALES_PERSON** | Sales Person Dashboard and own profile information; no access to Admin-only management features |

The application restricts access both when opening protected pages and when requesting protected information. If you are not signed in, the application asks you to sign in. If your role is not permitted to open a page, it shows **Access denied**. Do not attempt to use another person's account or access.

![Screenshot placeholder — capture the actual Unauthorized Access page and insert it at screenshots/unauthorized-access-page.png](screenshots/unauthorized-access-page.png)

## 16. Logout

1. Select **Logout** in the dashboard header.
2. Confirm that the application returns you to the Login page.

**Expected result:** Your current sign-in is cleared from the browser session. Always log out when using a shared or public device.

## 17. Session Management / Timeout

The application automatically ends a signed-in session after a period without activity or when the sign-in token expires. The normal inactivity limit is **15 minutes**. The token lifetime is **one hour by default**; the system operator may configure a different value.

If you are returned to Login while working, sign in again. Save any work before leaving the application idle. The current system is focused on authentication and dashboards and does not provide invoicing or transaction work that can be saved.

## 18. Error Messages and Troubleshooting

| What you see | What to do |
| --- | --- |
| Email or password is incorrect | Check the email spelling and password. If necessary, request a password reset. |
| Email verification is required | Open the verification email or request a new verification link. |
| Verification link is invalid or expired | Request a new verification email and use the newest link. |
| Passwords do not match | Enter the same password in both password fields. |
| Password does not meet the requirements | Use 8–72 non-space characters, including uppercase and lowercase letters, a number, and a symbol. |
| Account is inactive | Ask an Administrator to activate your Sales Person account. |
| Email address is already registered | Return to Login or use Forgot password. |
| No verification or reset email arrives | Check the email address and spam/junk folder. If it remains missing, contact the system administrator. |
| Email service is temporarily unavailable | Wait and retry. If the problem continues, contact the system administrator. |
| Access denied | Sign in with an account whose role is allowed to use that page, or ask the administrator for help. |
| Session ended unexpectedly | Sign in again. The session may have timed out due to inactivity or token expiration. |
| Page not found or website unavailable | Confirm that you are using the application link supplied by your organization. If the issue continues, contact support. |
| Dashboard information does not load | Refresh the page and sign in again. If it continues, report the issue to the system administrator. |

When reporting a problem, include the page name, the message shown, and the approximate time it happened. Do not send passwords, email links, verification/reset tokens, or other sign-in information.

## 19. Security Guidelines

- Use a unique password that you do not use for another service.
- Do not share your password, verification link, password-reset link, or signed-in device.
- Use only the application link confirmed by your organization.
- Check the destination before entering your password.
- Log out on shared devices.
- Do not open or forward unexpected verification or password-reset messages.
- Contact the system administrator if you receive an account email you did not request.

## 20. Demo Login Credentials

The placeholders below are intentional. Replace them only after the project owner confirms that dedicated demonstration accounts exist and approves sharing their credentials. These accounts are for **demonstration and evaluation only**, not for production work. Do not enter production passwords in this document.

### Admin Demo Account

- **Role:** ADMIN
- **Email:** `[akshatanagpure200@gmail.com]`
- **Password:** `[Akshata@1234]`

### Sales Person Demo Account

- **Role:** SALES_PERSON
- **Email:** `[rameshwarinagpure1204@gmail.com]`
- **Password:** `[Rameshwari@123456789]`

## 21. Support Information

No end-user support email address or phone number is configured in the project documentation. For help, contact your organization's system administrator:

- **Support contact:** `[SYSTEM_ADMINISTRATOR_OR_SUPPORT_CONTACT]`

When contacting support, provide your account email, the page where the issue occurred, the error message, and the approximate time. Never include your password, verification or reset link, token, or any secret information.
