package com.codeb.mis;

import java.time.Instant;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Date;
import java.util.HexFormat;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.springframework.http.MediaType;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.codeb.mis.user.Role;
import com.codeb.mis.user.User;
import com.codeb.mis.user.UserRepository;
import com.codeb.mis.user.UserStatus;
import com.codeb.mis.auth.JwtService;
import com.codeb.mis.auth.passwordreset.PasswordResetToken;
import com.codeb.mis.auth.passwordreset.PasswordResetTokenRepository;
import com.codeb.mis.auth.verification.EmailVerificationToken;
import com.codeb.mis.auth.verification.EmailVerificationTokenRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@AutoConfigureMockMvc
@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:mis_test;MODE=MySQL;DB_CLOSE_DELAY=-1",
		"spring.datasource.driver-class-name=org.h2.Driver",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"app.jwt.secret=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=",
		"app.frontend-url=http://localhost:5173"
})
@Transactional
class MisBackendApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private JwtService jwtService;

	@Autowired
	private PasswordResetTokenRepository passwordResetTokenRepository;

	@Autowired
	private EmailVerificationTokenRepository emailVerificationTokenRepository;

	@MockBean
	private com.codeb.mis.auth.email.EmailDeliveryService emailDeliveryService;

	@Test
	void healthEndpointReportsBackendDatabaseAndUserCount() throws Exception {
		mockMvc.perform(get("/api/health"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.backendStatus").value("UP"))
				.andExpect(jsonPath("$.databaseStatus").value("UP"))
				.andExpect(jsonPath("$.totalUserCount").value(0));
	}

	@Test
	void healthEndpointIncludesPersistedUsersInCount() throws Exception {
		userRepository.saveAndFlush(new User(
				"Test User", "test@example.com", "test-hash", Role.SALES_PERSON, UserStatus.ACTIVE));

		mockMvc.perform(get("/api/health"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalUserCount").value(1));
	}

	@Test
	void nonHealthRoutesRemainDeniedUntilAuthenticationIsImplemented() throws Exception {
		mockMvc.perform(get("/api/private"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void corsAllowsConfiguredVercelOriginAndRequiredPreflightHeaders() throws Exception {
		mockMvc.perform(options("/api/auth/login")
				.header("Origin", "https://mis-and-invoicing-system-lake.vercel.app")
				.header("Access-Control-Request-Method", "POST")
				.header("Access-Control-Request-Headers", "authorization,content-type"))
				.andExpect(status().isOk())
				.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
						.header().string(
								"Access-Control-Allow-Origin",
								"https://mis-and-invoicing-system-lake.vercel.app"))
				.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
						.header().string("Access-Control-Allow-Credentials", org.hamcrest.Matchers.nullValue()))
				.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
						.header().string(
								"Access-Control-Allow-Methods",
								org.hamcrest.Matchers.containsString("PATCH")));
	}

	@Test
	void corsRejectsOtherOrigins() throws Exception {
		mockMvc.perform(options("/api/auth/login")
				.header("Origin", "https://unapproved.example.com")
				.header("Access-Control-Request-Method", "POST"))
				.andExpect(status().isForbidden())
				.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
						.header().doesNotExist("Access-Control-Allow-Origin"));
	}

	@Test
	void registrationCreatesSalesPersonAndStoresOnlyBcryptHash() throws Exception {
		mockMvc.perform(post("/api/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "fullName": "Registration User",
						  "email": "Registration.User@example.com",
						  "password": "StrongPass1!",
						  "confirmPassword": "StrongPass1!",
						  "role": "ADMIN"
						}
						"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.email").value("registration.user@example.com"))
				.andExpect(jsonPath("$.role").value("SALES_PERSON"))
				.andExpect(jsonPath("$.status").value("ACTIVE"))
				.andExpect(jsonPath("$.emailVerified").value(false))
				.andExpect(jsonPath("$.passwordHash").doesNotExist());

		User savedUser = userRepository.findByEmailIgnoreCase("registration.user@example.com").orElseThrow();
		org.junit.jupiter.api.Assertions.assertTrue(passwordEncoder.matches("StrongPass1!", savedUser.getPasswordHash()));
		org.junit.jupiter.api.Assertions.assertNotEquals("StrongPass1!", savedUser.getPasswordHash());
		org.junit.jupiter.api.Assertions.assertFalse(savedUser.isEmailVerified());
		org.junit.jupiter.api.Assertions.assertEquals(1, emailVerificationTokenRepository.count());
	}

	@Test
	void registrationRejectsDuplicateEmailWithoutCaseSensitivity() throws Exception {
		userRepository.saveAndFlush(new User(
				"Existing User", "existing@example.com", "already-hashed", Role.SALES_PERSON, UserStatus.ACTIVE));

		mockMvc.perform(post("/api/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "fullName": "Duplicate User",
						  "email": "EXISTING@example.com",
						  "password": "StrongPass1!",
						  "confirmPassword": "StrongPass1!"
						}
						"""))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.message").value("An account with this email already exists."));
	}

	@Test
	void registrationRejectsWeakPasswordAndMissingFields() throws Exception {
		mockMvc.perform(post("/api/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "fullName": "",
						  "email": "not-an-email",
						  "password": "weak",
						  "confirmPassword": "weak"
						}
						"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.fieldErrors.fullName").exists())
				.andExpect(jsonPath("$.fieldErrors.email").exists())
				.andExpect(jsonPath("$.fieldErrors.password").exists());
	}

	@Test
	void registrationRejectsDifferentPasswordConfirmation() throws Exception {
		mockMvc.perform(post("/api/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "fullName": "Mismatch User",
						  "email": "mismatch@example.com",
						  "password": "StrongPass1!",
						  "confirmPassword": "DifferentPass1!"
						}
						"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Passwords do not match."));
	}

	@Test
	void unverifiedUserCannotLoginAndEmailVerificationAllowsLogin() throws Exception {
		User unverifiedUser = userRepository.saveAndFlush(new User(
				"Unverified User",
				"unverified@example.com",
				passwordEncoder.encode("StrongPass1!"),
				Role.SALES_PERSON,
				UserStatus.ACTIVE));
		unverifiedUser.markEmailUnverified();
		userRepository.saveAndFlush(unverifiedUser);

		mockMvc.perform(post("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"email":"unverified@example.com","password":"StrongPass1!"}
						"""))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value(
						"Email verification is required before login."));

		String rawToken = "known-email-verification-token";
		String tokenHash = HexFormat.of().formatHex(
				MessageDigest.getInstance("SHA-256")
						.digest(rawToken.getBytes(StandardCharsets.UTF_8)));
		emailVerificationTokenRepository.saveAndFlush(new EmailVerificationToken(
				unverifiedUser, tokenHash, Instant.now().plusSeconds(86400)));

		mockMvc.perform(post("/api/auth/verify-email")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"token":"known-email-verification-token"}
						"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.message").value("Email address verified successfully."));

		User verifiedUser = userRepository.findByEmailIgnoreCase("unverified@example.com").orElseThrow();
		org.junit.jupiter.api.Assertions.assertTrue(verifiedUser.isEmailVerified());

		mockMvc.perform(post("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"email":"unverified@example.com","password":"StrongPass1!"}
						"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.token").isNotEmpty());

		mockMvc.perform(post("/api/auth/verify-email")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"token":"known-email-verification-token"}
						"""))
				.andExpect(status().isBadRequest());
	}

	@Test
	void verificationRejectsExpiredTokenAndResendDoesNotRevealAccounts() throws Exception {
		User user = userRepository.saveAndFlush(new User(
				"Expired Verification User",
				"expired-verification@example.com",
				passwordEncoder.encode("StrongPass1!"),
				Role.SALES_PERSON,
				UserStatus.ACTIVE));
		user.markEmailUnverified();
		userRepository.saveAndFlush(user);

		String rawToken = "expired-verification-token";
		String tokenHash = HexFormat.of().formatHex(
				MessageDigest.getInstance("SHA-256")
						.digest(rawToken.getBytes(StandardCharsets.UTF_8)));
		emailVerificationTokenRepository.saveAndFlush(new EmailVerificationToken(
				user, tokenHash, Instant.now().minusSeconds(1)));

		mockMvc.perform(post("/api/auth/verify-email")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"token":"expired-verification-token"}
						"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value(
						"Verification token is invalid or expired."));

		mockMvc.perform(post("/api/auth/resend-verification")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"email":"unknown-verification@example.com"}
						"""))
				.andExpect(status().isAccepted())
				.andExpect(jsonPath("$.message").value(
						"If an unverified account exists for that email, verification instructions will be sent."));
	}

	@Test
	void adminDashboardAndUserManagementRequireAdminAndSalesProfileRequiresSalesRole() throws Exception {
		userRepository.saveAndFlush(new User(
				"Active User",
				"active@example.com",
				passwordEncoder.encode("StrongPass1!"),
				Role.SALES_PERSON,
				UserStatus.ACTIVE));
		User inactive = userRepository.saveAndFlush(new User(
				"Inactive User",
				"inactive-dashboard@example.com",
				passwordEncoder.encode("StrongPass1!"),
				Role.SALES_PERSON,
				UserStatus.ACTIVE));
		inactive.updateStatus(UserStatus.INACTIVE);
		userRepository.saveAndFlush(inactive);

		String adminToken = tokenFor("admin-dashboard@example.com", Role.ADMIN);
		String salesToken = tokenFor("active@example.com", Role.SALES_PERSON);

		mockMvc.perform(get("/api/admin/dashboard")
				.header("Authorization", "Bearer " + salesToken))
				.andExpect(status().isForbidden());

		mockMvc.perform(get("/api/admin/dashboard")
				.header("Authorization", "Bearer " + adminToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalUsers").value(2))
				.andExpect(jsonPath("$.activeUsers").value(1))
				.andExpect(jsonPath("$.inactiveUsers").value(1))
				.andExpect(jsonPath("$.recentUsers").isArray());

		mockMvc.perform(get("/api/admin/users")
				.header("Authorization", "Bearer " + adminToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray())
				.andExpect(jsonPath("$.length()").value(2))
				.andExpect(jsonPath("$[?(@.role == 'ADMIN')]").isEmpty());

		User dashboardAdmin = userRepository.findByEmailIgnoreCase("admin-dashboard@example.com").orElseThrow();
		mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch(
						"/api/admin/users/" + dashboardAdmin.getUserId() + "/status")
				.header("Authorization", "Bearer " + adminToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"status":"INACTIVE"}
						"""))
				.andExpect(status().isBadRequest());

		mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch(
						"/api/admin/users/" + inactive.getUserId() + "/status")
				.header("Authorization", "Bearer " + adminToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"status":"ACTIVE"}
						"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("ACTIVE"));

		mockMvc.perform(get("/api/sales/profile")
				.header("Authorization", "Bearer " + adminToken))
				.andExpect(status().isOk());

		mockMvc.perform(get("/api/sales/profile")
				.header("Authorization", "Bearer " + salesToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value("active@example.com"));
	}

	@Test
	void loginReturnsJwtAndSafeUserInformation() throws Exception {
		userRepository.saveAndFlush(new User(
				"Login User",
				"login@example.com",
				passwordEncoder.encode("StrongPass1!"),
				Role.SALES_PERSON,
				UserStatus.ACTIVE));

		mockMvc.perform(post("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "email": "LOGIN@example.com",
						  "password": "StrongPass1!"
						}
						"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.token").isNotEmpty())
				.andExpect(jsonPath("$.tokenType").value("Bearer"))
				.andExpect(jsonPath("$.user.email").value("login@example.com"))
				.andExpect(jsonPath("$.user.role").value("SALES_PERSON"))
				.andExpect(jsonPath("$.passwordHash").doesNotExist());
	}

	@Test
	void loginRejectsIncorrectCredentials() throws Exception {
		userRepository.saveAndFlush(new User(
				"Login User",
				"login@example.com",
				passwordEncoder.encode("StrongPass1!"),
				Role.SALES_PERSON,
				UserStatus.ACTIVE));

		mockMvc.perform(post("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "email": "login@example.com",
						  "password": "WrongPass1!"
						}
						"""))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").value("Invalid email or password."));
	}

	@Test
	void loginRejectsInactiveAccounts() throws Exception {
		userRepository.saveAndFlush(new User(
				"Inactive User",
				"inactive@example.com",
				passwordEncoder.encode("StrongPass1!"),
				Role.SALES_PERSON,
				UserStatus.INACTIVE));

		mockMvc.perform(post("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "email": "inactive@example.com",
						  "password": "StrongPass1!"
						}
						"""))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("This account is inactive."));
	}

	@Test
	void protectedAdminEndpointRejectsMissingToken() throws Exception {
		mockMvc.perform(get("/api/admin/users"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").value(
						"Authentication is required or the bearer token is invalid or expired."));
	}

	@Test
	void salesPersonTokenCannotAccessAdminEndpoint() throws Exception {
		String token = tokenFor("sales@example.com", Role.SALES_PERSON);

		mockMvc.perform(get("/api/admin/users")
				.header("Authorization", "Bearer " + token))
				.andExpect(status().isForbidden());
	}

	@Test
	void adminTokenPassesAdminAuthorizationAndSalesTokenPassesSalesAuthorization() throws Exception {
		String adminToken = tokenFor("admin@example.com", Role.ADMIN);
		String salesToken = tokenFor("sales@example.com", Role.SALES_PERSON);

		mockMvc.perform(get("/api/admin/users")
				.header("Authorization", "bearer " + adminToken))
				.andExpect(status().isOk());
		mockMvc.perform(get("/api/sales/profile")
				.header("Authorization", "Bearer " + salesToken))
				.andExpect(status().isOk());
		mockMvc.perform(get("/api/sales/profile")
				.header("Authorization", "Bearer " + adminToken))
				.andExpect(status().isOk());
	}

	@Test
	void malformedBearerTokenIsRejectedForProtectedEndpoint() throws Exception {
		mockMvc.perform(get("/api/admin/users")
				.header("Authorization", "Bearer not-a-valid-token"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void expiredBearerTokenIsRejectedForProtectedEndpoint() throws Exception {
		String key = "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=";
		String expiredToken = Jwts.builder()
				.subject("admin@example.com")
				.issuedAt(Date.from(Instant.now().minusSeconds(3600)))
				.expiration(Date.from(Instant.now().minusSeconds(1800)))
				.signWith(Keys.hmacShaKeyFor(Base64.getDecoder().decode(key)), Jwts.SIG.HS256)
				.compact();

		mockMvc.perform(get("/api/admin/users")
				.header("Authorization", "Bearer " + expiredToken))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void forgotPasswordDoesNotRevealUnknownEmail() throws Exception {
		mockMvc.perform(post("/api/auth/forgot-password")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"email":"unknown@example.com"}
						"""))
				.andExpect(status().isAccepted())
				.andExpect(jsonPath("$.message").value(
						"If an account exists for that email, password reset instructions will be sent."));

		org.junit.jupiter.api.Assertions.assertTrue(passwordResetTokenRepository.findAll().isEmpty());
	}

	@Test
	void forgotPasswordGeneratesAnExpiringHashedResetTokenForKnownEmail() throws Exception {
		userRepository.saveAndFlush(new User(
				"Reset User",
				"reset@example.com",
				passwordEncoder.encode("OldPass123!"),
				Role.SALES_PERSON,
				UserStatus.ACTIVE));

		mockMvc.perform(post("/api/auth/forgot-password")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"email":"RESET@example.com"}
						"""))
				.andExpect(status().isAccepted());

		org.junit.jupiter.api.Assertions.assertEquals(1, passwordResetTokenRepository.count());
		com.codeb.mis.auth.passwordreset.PasswordResetToken token =
				passwordResetTokenRepository.findAll().get(0);
		org.junit.jupiter.api.Assertions.assertEquals(64, token.getTokenHash().length());
		org.junit.jupiter.api.Assertions.assertTrue(token.isValidAt(Instant.now()));
		org.junit.jupiter.api.Assertions.assertTrue(token.getExpiresAt().isAfter(Instant.now()));
	}

	@Test
	void resetPasswordUsesExpiringSingleUseTokenAndStoresNewBcryptHash() throws Exception {
		User resetUser = userRepository.saveAndFlush(new User(
				"Reset User",
				"reset@example.com",
				passwordEncoder.encode("OldPass123!"),
				Role.SALES_PERSON,
				UserStatus.ACTIVE));
		String rawToken = "known-test-reset-token";
		String tokenHash = HexFormat.of().formatHex(
				MessageDigest.getInstance("SHA-256").digest(rawToken.getBytes(StandardCharsets.UTF_8)));
		passwordResetTokenRepository.saveAndFlush(new PasswordResetToken(
				resetUser, tokenHash, Instant.now().plusSeconds(900)));

		mockMvc.perform(post("/api/auth/reset-password")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "token": "%s",
						  "password": "NewStrong1!",
						  "confirmPassword": "NewStrong1!"
						}
						""".formatted(rawToken)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.message").value("Password has been reset successfully."));

		User updatedUser = userRepository.findByEmailIgnoreCase("reset@example.com").orElseThrow();
		org.junit.jupiter.api.Assertions.assertTrue(passwordEncoder.matches(
				"NewStrong1!", updatedUser.getPasswordHash()));
		org.junit.jupiter.api.Assertions.assertFalse(passwordEncoder.matches(
				"OldPass123!", updatedUser.getPasswordHash()));
		org.junit.jupiter.api.Assertions.assertTrue(passwordResetTokenRepository.findAll().get(0).getUsedAt() != null);

		mockMvc.perform(post("/api/auth/reset-password")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "token": "%s",
						  "password": "AnotherStrong1!",
						  "confirmPassword": "AnotherStrong1!"
						}
						""".formatted(rawToken)))
				.andExpect(status().isBadRequest());
	}

	@Test
	void resetPasswordRejectsExpiredToken() throws Exception {
		User user = userRepository.saveAndFlush(new User(
				"Expired Reset User",
				"expired-reset@example.com",
				passwordEncoder.encode("OldPass123!"),
				Role.SALES_PERSON,
				UserStatus.ACTIVE));
		String rawToken = "expired-reset-token";
		String tokenHash = HexFormat.of().formatHex(
				MessageDigest.getInstance("SHA-256").digest(rawToken.getBytes(StandardCharsets.UTF_8)));
		passwordResetTokenRepository.saveAndFlush(new PasswordResetToken(
				user, tokenHash, Instant.now().minusSeconds(1)));

		mockMvc.perform(post("/api/auth/reset-password")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "token": "expired-reset-token",
						  "password": "NewStrong1!",
						  "confirmPassword": "NewStrong1!"
						}
						"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Reset token is invalid or expired."));
	}

	@Test
	void groupManagementSupportsAdminCrudAndRejectsSalesPerson() throws Exception {
		String adminToken = tokenFor("group-admin@example.com", Role.ADMIN);
		String salesToken = tokenFor("group-sales@example.com", Role.SALES_PERSON);

		mockMvc.perform(get("/api/groups")
				.header("Authorization", "Bearer " + salesToken))
				.andExpect(status().isForbidden());

		mockMvc.perform(post("/api/groups")
				.header("Authorization", "Bearer " + adminToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"groupName":"  Persian Darbar  "}
						"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.groupName").value("Persian Darbar"))
				.andExpect(jsonPath("$.active").value(true));

		mockMvc.perform(post("/api/groups")
				.header("Authorization", "Bearer " + adminToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"groupName":"persian darbar"}
						"""))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.message").value(
						"Group name already exists. Please enter a different group name."));

		mockMvc.perform(post("/api/groups")
				.header("Authorization", "Bearer " + adminToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"groupName":"   "}
						"""))
				.andExpect(status().isBadRequest());

		mockMvc.perform(get("/api/groups")
				.header("Authorization", "Bearer " + adminToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1));

		mockMvc.perform(put("/api/groups/1")
				.header("Authorization", "Bearer " + adminToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"groupName":"Mumbai Darbar"}
						"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.groupName").value("Mumbai Darbar"));

		mockMvc.perform(patch("/api/groups/1/deactivate")
				.header("Authorization", "Bearer " + adminToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.active").value(false));

		mockMvc.perform(patch("/api/groups/1/deactivate")
				.header("Authorization", "Bearer " + adminToken))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("This group is already inactive."));

		mockMvc.perform(get("/api/groups/999")
				.header("Authorization", "Bearer " + adminToken))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("Group was not found."));
	}

	private String tokenFor(String email, Role role) {
		User user = userRepository.findByEmailIgnoreCase(email)
				.orElseGet(() -> userRepository.saveAndFlush(new User(
						role.name(),
						email,
						passwordEncoder.encode("StrongPass1!"),
						role,
						UserStatus.ACTIVE)));
		return jwtService.generateToken(user);
	}
}
