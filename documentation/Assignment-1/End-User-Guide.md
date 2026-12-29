# Assignment 1 – Login and Registration

# MIS and Invoicing System — End-User Guide

## Live Deployment

- **Frontend Application:** https://mis-and-invoicing-system-lake.vercel.app
- **Backend API:** https://codeb-mis-backend.onrender.com
- **API Base URL:** https://codeb-mis-backend.onrender.com/api
- **Backend Health Check:** https://codeb-mis-backend.onrender.com/api/health

### Application Pages

| Page | Live URL |
|---|---|
| Login | https://mis-and-invoicing-system-lake.vercel.app/login |
| Registration | https://mis-and-invoicing-system-lake.vercel.app/register |
| Email Verification | https://mis-and-invoicing-system-lake.vercel.app/verify-email |
| Forgot Password | https://mis-and-invoicing-system-lake.vercel.app/forgot-password |
| Reset Password | https://mis-and-invoicing-system-lake.vercel.app/reset-password |
| Admin Dashboard | https://mis-and-invoicing-system-lake.vercel.app/admin/dashboard |
| Sales Person Dashboard | https://mis-and-invoicing-system-lake.vercel.app/sales/dashboard |

**Note:** Dashboard pages require authentication. Email verification and password-reset pages require valid tokens.

## 1. Project Information

| Item | Information |
|---|---|
| Project | MIS and Invoicing System |
| Document | End-User Guide |
| Assignment | Assignment 1 – Login and Registration |
| For | Administrators and Sales Persons |

## 2. Introduction and Purpose

The Authentication Module is part of the MIS and Invoicing System. It provides account registration, email verification, login, password recovery, and role-specific dashboards.

The module allows Sales Persons to create accounts and securely access the application after verifying their email addresses. Administrators can review Sales Person account information and activate or deactivate their accounts.

The invoicing, customer, and transaction workflows are not currently available. The Sales Person dashboard includes an overview of planned sales areas, but those areas are not working invoicing or customer-management features.

**Assignment 2 implementation status:** The Group Management module described in the Assignment 2 requirements is not currently implemented in this project. There is no Groups page, `groups` table, Group API, or Chain entity. Therefore, this guide does not provide live Group Management instructions or claim that Group Management is available.

### Main Features

- Register a new Sales Person account.
- Verify an email address using an email verification link.
- Sign in using registered credentials.
- Redirect users to dashboards according to their roles.
- Request a password-reset link.
- Reset a password using a valid reset link.
- Allow Administrators to view Sales Person account totals and recent registrations.
- Activate and deactivate Sales Person accounts.
- Restrict administrative features using role-based access control.
- Provide logout and session management.

## 3. Purpose of the Application

The application provides a controlled way for authorized users to:

- Create and verify a Sales Person account.
- Sign in and access the dashboard permitted for their role.
- Recover access if they forget their password.
- Allow Administrators to view Sales Person account information.
- Allow Administrators to activate or deactivate Sales Person accounts.

Public registration does not create Administrator accounts. Administrator access is provisioned separately by an authorized system operator.

## 4. System Requirements

The following requirements are recommended for accessing the application:

- A current version of Google Chrome, Microsoft Edge, Firefox, or another modern browser.
- An active internet connection.
- A working email inbox that can receive verification and password-reset messages.
- A registered account that is active and, for public registrations, email-verified.

The interface is responsive and can be used on desktop and mobile screen sizes. A system administrator may provide additional organization-specific requirements.

## 5. Accessing the Application

Open the configured production website:

**[Open MIS and Invoicing System](https://mis-and-invoicing-system-lake.vercel.app)**

If this address is unavailable, contact the system administrator for the current application link. Use only a link confirmed by your organization.

The main application pages are:

| Page | Purpose |
|---|---|
| Login | Sign in to an existing account. |
| Registration | Create a Sales Person account. |
| Email Verification | Verify an account or request another verification email. |
| Forgot Password | Request a password-reset email. |
| Reset Password | Set a new password using a valid reset link. |
| Admin Dashboard | Review Sales Person totals and recent registrations. |
| Sales Person Dashboard | View profile information and the sales-area overview. |

## 6. User Registration

Public registration creates an **ACTIVE Sales Person account**. It does not create an Administrator account.

### 6.1 Steps to Register

1. Open the application.
2. Select **Create an account**.
3. Enter your full name and email address.
4. Choose a password that meets the following requirements:
   - Contains 8 to 72 characters.
   - Contains uppercase and lowercase letters.
   - Contains at least one number and one symbol.
   - Does not contain spaces.
5. Enter the same password in **Confirm Password**.
6. Select **Create Account**.
7. Wait for the confirmation message.
8. Check the inbox of the email address you entered.

**Expected Result:** The application confirms the registration and instructs you to verify your email before signing in.

If the email address is already registered, the application reports that the account already exists. Use Login or Forgot Password instead.

### Screenshot 1 – Registration Page

![Registration Page](../Screenshots/registration.png)

*Displays the registration form used to create a new Sales Person account.*

## 7. Email Verification

Publicly registered users must verify their email addresses before they can sign in.

Verification links normally expire after 24 hours and can be used once.

### 7.1 Steps to Verify Email

1. Open the verification email received from the MIS and Invoicing System.
2. Select the verification link.
3. The link opens the Email Verification page.
4. The application automatically checks the verification link.
5. Wait for the success message.
6. Select **Continue to Sign In**.

**Expected Result:** The application confirms that your email address has been verified. You can now sign in using your registered credentials.

If the link is invalid or expired, use the Email Verification page to request another verification email.

Do not forward or share the verification link.

### Screenshot 2 – Email Verification Page

![Email Verification Page](../Screenshots/email-verification.png)

*Displays the email verification result after opening a valid verification link.*

## 8. Resend Verification Email

Users can request another verification email if the original email does not arrive or the verification link expires.

### 8.1 Steps to Resend Verification Email

1. Open the **Email Verification** page.
2. Enter the email address used during registration.
3. Select **Request Verification Link**.
4. Check your inbox and spam/junk folder.
5. Open the newest verification email.
6. Follow the verification link.

**Expected Result:** The page displays a general confirmation message. For privacy, it does not reveal whether an account exists or whether it is already verified.

Only the newest valid verification link should be used.

## 9. User Login

Registered users can sign in after completing email verification.

### 9.1 Steps to Login

1. Open the Login page.
2. Enter your registered email address.
3. Enter your password.
4. Select **Sign In**.
5. After successful authentication, the application redirects you to the dashboard associated with your role.

The application provides the following role-based redirects:

- **ADMIN:** Opens the Admin Dashboard.
- **SALES_PERSON:** Opens the Sales Person Dashboard.

**Expected Result:** You see the dashboard permitted for your account.

An unverified or inactive account cannot sign in. If your account is unverified, complete email verification. If it is inactive, contact an Administrator.

### Screenshot 3 – Login Page

![Login Page](../Screenshots/login.png)

*Displays the login form used by registered users to access the application.*

## 10. Forgot Password

Users who forget their passwords can request a password-reset link using their registered email address.

### 10.1 Steps to Request a Password Reset

1. Open the Login page.
2. Select **Forgot Password?**.
3. Enter the email address associated with your account.
4. Select **Send Reset Link**.
5. Check your inbox and spam/junk folder.

**Expected Result:** The page displays a general confirmation message indicating that instructions will be sent if an account exists.

The same message is displayed for registered and unregistered email addresses to protect account privacy.

A password-reset link normally expires after 15 minutes and can be used once.

### Screenshot 4 – Forgot Password Page

![Forgot Password Page](../Screenshots/forgot-password.png)

*Displays the form used to request a password-reset link.*

## 11. Reset Password

Users can set a new password using a valid password-reset link received through email.

### 11.1 Steps to Reset Password

1. Open the password-reset link received through email.
2. The application opens the Reset Password page.
3. Enter a new password that meets the requirements displayed on the page.
4. Enter the same password in **Confirm New Password**.
5. Select **Reset Password**.
6. Wait for the success message.
7. Select **Sign In** and log in using the new password.

**Expected Result:** The new password is saved successfully. The password-reset link cannot be used again.

If the link has expired or has already been used, return to Forgot Password and request a new link.

### Screenshot 5 – Reset Password Page

![Reset Password Page](../Screenshots/reset-password.png)

*Displays the form used to set a new password using a valid reset link.*

## 12. Admin Dashboard

The Admin Dashboard provides an overview of Sales Person account information.

It displays the following information:

| Dashboard Information | Description |
|---|---|
| Total Users | Displays all Sales Person accounts, including active and inactive accounts. |
| Active Users | Displays Sales Person accounts currently allowed to sign in. |
| Inactive Users | Displays Sales Person accounts that cannot sign in. |
| Recently Registered Users | Displays up to five of the newest Sales Person registrations, including their name, email, and role. |
| User Management | Displays the Sales Person account management table. |

Administrator accounts are excluded from these counts, recent registrations, and the Sales Person management table.

The dashboard does not display invoicing or transaction reports.

### Screenshot 6 – Admin Dashboard

![Admin Dashboard](../Screenshots/admin-dashboard.png)

*Displays the Admin Dashboard with Sales Person account summary information and recent registrations.*

## 13. Admin User Management

The **User Management – Sales Persons** table allows Administrators to view and manage Sales Person account statuses.

### 13.1 User Management Table

The table displays the following information:

| Information | Description |
|---|---|
| Name | Displays the Sales Person's name. |
| Email | Displays the registered email address. |
| Account Status | Displays whether the account is Active or Inactive. |
| Email Verification | Displays the email-verification state. |
| Action | Allows Administrators to Activate or Deactivate an account. |

### 13.2 Steps to Activate or Deactivate a Sales Person Account

1. Open the Admin Dashboard.
2. Find the **User Management – Sales Persons** table.
3. Locate the Sales Person by name or email.
4. Check the current account status and email-verification state.
5. Select **Deactivate** to make an active account inactive.
6. Select **Activate** to restore an inactive account.
7. Confirm the updated status displayed in the table.

**Expected Result:** An inactive Sales Person cannot sign in. Activating the account restores the ability to sign in, provided the email address is verified.

Administrators can change Sales Person account statuses only. The table does not provide account deletion, role changes, password changes, or management of Administrator accounts.

An Administrator cannot deactivate their own account through this feature.

**Manage Groups Status:** A Manage Groups option is not currently available in the Admin Dashboard. Group CRUD, soft deletion, and Chain relationship validation are pending Assignment 2 implementation.

### Screenshot 7 – Admin User Management

![Admin User Management](../Screenshots/user-management.png)

*Displays the User Management table used by Administrators to view and manage Sales Person accounts.*

## 14. Sales Person Dashboard

The Sales Person Dashboard provides account-specific information to the signed-in user.

The dashboard currently provides:

- A personalized welcome message using the signed-in user's name.
- Profile information, including name and email address.
- The assigned role.
- Account status.
- A **Sales Module Overview** showing planned sales-management and customer-activity areas.

The overview cards are informational. Customer management, sales transactions, and invoicing workflows are not implemented and cannot be performed from this dashboard.

### Screenshot 8 – Sales Person Dashboard

![Sales Person Dashboard](../Screenshots/sales-dashboard.png)

*Displays the Sales Person Dashboard with profile information and the sales-module overview.*

## 15. Role-Based Access Control

The application restricts access according to the user's assigned role.

| Role | Access |
|---|---|
| ADMIN | Admin Dashboard, Sales Person account totals and recent registrations, Sales Person account activation/deactivation, and the Sales profile/dashboard view. |
| SALES_PERSON | Sales Person Dashboard and own profile information. No access to Admin-only management features. |

The application protects both the pages and the corresponding backend resources.

- If a user is not signed in, the application asks them to sign in.
- If the user's role is not permitted to open a page, the application displays an **Access Denied** response.

Users must not attempt to use another person's account or access.

### Screenshot 9 – Unauthorized Access

![Unauthorized Access](../Screenshots/unauthorized-access.png)

*Displays the access-denied response when a Sales Person attempts to access an Admin-only feature.*

## 16. Logout

Users can securely end their current sign-in session using the Logout option.

### 16.1 Steps to Logout

1. Open the dashboard.
2. Select **Logout** in the dashboard header.
3. Confirm that the application returns you to the Login page.

**Expected Result:** Your current sign-in is cleared from the browser session.

Always log out when using a shared or public device.

## 17. Session Management and Timeout

The application automatically ends a signed-in session after a period without activity or when the sign-in token expires.

The normal inactivity limit is **15 minutes**. The token lifetime is **one hour by default**; the system operator may configure a different value.

If you are returned to Login while working, sign in again.

Save any work before leaving the application idle. The current system is focused on authentication and dashboards and does not provide invoicing or transaction work that can be saved.

## 18. Validation and Error Handling

The application validates user input and account status during registration, login, email verification, and password recovery.

| Validation or Error | Expected Behavior |
|---|---|
| Email or password is incorrect | Displays an authentication error. Check the email spelling and password. |
| Email verification is required | Prevents login until email verification is completed. |
| Verification link is invalid or expired | Requests a new verification email. |
| Passwords do not match | Displays a validation message. |
| Password does not meet requirements | Rejects the password and displays the requirements. |
| Account is inactive | Prevents the user from signing in. |
| Email address is already registered | Displays an account-already-exists message. |
| No verification or reset email arrives | Advises checking the email address and spam/junk folder. |
| Email service is temporarily unavailable | Advises retrying later or contacting the system administrator. |
| Access denied | Prevents access to features not permitted for the user's role. |
| Session ended unexpectedly | Requires the user to sign in again. |
| Page not found or website unavailable | Advises checking the application URL or contacting support. |
| Dashboard information does not load | Advises refreshing the page and signing in again. |
| Manage Groups is unavailable | Group Management has not yet been added to the application. |

When reporting a problem, include the page name, the message displayed, and the approximate time it occurred.

Do not send passwords, email links, verification tokens, or password-reset tokens when reporting an issue.

## 19. Security Guidelines

Users should follow these security practices when accessing the MIS and Invoicing System:

- Use a unique password that is not used for another service.
- Do not share passwords with other users.
- Do not share verification links or password-reset links.
- Use only the application link confirmed by your organization.
- Check the website address before entering login credentials.
- Log out when using shared or public devices.
- Do not open or forward unexpected verification or password-reset messages.
- Contact the system administrator if you receive an account email you did not request.

## 20. Demo Login Credentials

Demo credentials should be shared only with authorized testers through a private communication channel.

| Account | Email | Password |
|---|---|---|
| Administrator | [Admin demo email] | [Share privately] |
| Sales Person | [Sales Person demo email] | [Share privately] |

Do not commit actual passwords to a public GitHub repository or include them in publicly accessible documentation. Change demo passwords if they have already been exposed.

## 21. Conclusion

The Authentication Module provides a secure and structured way to access the MIS and Invoicing System. It supports user registration, email verification, login, password recovery, and role-based access control.

Administrators can also view Sales Person account information and manage account activation and deactivation.

These features help protect user accounts and ensure that users can access only the functionalities permitted by their assigned roles.

**End of Assignment 1**