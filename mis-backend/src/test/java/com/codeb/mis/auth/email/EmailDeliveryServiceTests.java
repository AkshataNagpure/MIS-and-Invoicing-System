package com.codeb.mis.auth.email;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

class EmailDeliveryServiceTests {

    private static final String BREVO_ENDPOINT = "https://api.brevo.com/v3/smtp/email";
    private static final String TEST_API_KEY = "test-api-key-not-a-real-secret";

    private MockRestServiceServer mockServer;
    private EmailDeliveryService emailDeliveryService;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        mockServer = MockRestServiceServer.bindTo(builder).build();
        emailDeliveryService = new EmailDeliveryService(
                builder.build(),
                TEST_API_KEY,
                "sender@example.test",
                "MIS Test Sender");
    }

    @AfterEach
    void verifyMockServer() {
        mockServer.verify();
    }

    @Test
    void sendsPasswordResetEmailToBrevoWithRequiredPayload() {
        mockServer.expect(requestTo(BREVO_ENDPOINT))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("api-key", TEST_API_KEY))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("""
                        {
                          "sender": {
                            "name": "MIS Test Sender",
                            "email": "sender@example.test"
                          },
                          "to": [{
                            "email": "alex@example.test",
                            "name": "Alex Morgan"
                          }],
                          "subject": "Reset your MIS and Invoicing System password"
                        }
                        """))
                .andExpect(jsonPath("$.htmlContent", org.hamcrest.Matchers.containsString(
                        "<a href=\"https://frontend.example.test/reset-password?token=sample-token\">")))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        emailDeliveryService.sendPasswordResetLink(
                "alex@example.test",
                "Alex Morgan",
                "https://frontend.example.test/reset-password?token=sample-token");
    }

    @Test
    void sendsVerificationEmailToBrevoWithHtmlContentAndEscapedName() {
        mockServer.expect(requestTo(BREVO_ENDPOINT))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("api-key", TEST_API_KEY))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("""
                        {
                          "sender": {
                            "name": "MIS Test Sender",
                            "email": "sender@example.test"
                          },
                          "to": [{
                            "email": "alex@example.test",
                            "name": "Alex <Morgan>"
                          }],
                          "subject": "Verify your MIS and Invoicing System email address"
                        }
                        """))
                .andExpect(jsonPath("$.htmlContent", org.hamcrest.Matchers.containsString(
                        "Hello Alex &lt;Morgan&gt;")))
                .andExpect(jsonPath("$.htmlContent", org.hamcrest.Matchers.containsString(
                        "<a href=\"https://frontend.example.test/verify-email?token=sample-token\">")))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        emailDeliveryService.sendEmailVerificationLink(
                "alex@example.test",
                "Alex <Morgan>",
                "https://frontend.example.test/verify-email?token=sample-token");
    }

    @Test
    void translatesBrevoErrorResponseToServiceUnavailable() {
        mockServer.expect(requestTo(BREVO_ENDPOINT))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("api-key", TEST_API_KEY))
                .andRespond(withStatus(HttpStatus.UNAUTHORIZED));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> emailDeliveryService.sendEmailVerificationLink(
                        "alex@example.test",
                        "Alex",
                        "https://frontend.example.test/verify-email?token=private-token"));

        org.junit.jupiter.api.Assertions.assertEquals(
                HttpStatus.SERVICE_UNAVAILABLE, exception.getStatusCode());
        org.junit.jupiter.api.Assertions.assertFalse(exception.getReason().contains(TEST_API_KEY));
        org.junit.jupiter.api.Assertions.assertFalse(exception.getReason().contains("private-token"));
    }

    @Test
    void missingBrevoConfigurationReturnsServiceUnavailableWithoutMakingRequest() {
        EmailDeliveryService serviceWithoutConfiguration = new EmailDeliveryService(
                RestClient.builder().build(),
                "",
                "",
                "");

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> serviceWithoutConfiguration.sendPasswordResetLink(
                        "alex@example.test",
                        "Alex",
                        "https://frontend.example.test/reset-password?token=private-token"));

        org.junit.jupiter.api.Assertions.assertEquals(
                HttpStatus.SERVICE_UNAVAILABLE, exception.getStatusCode());
        org.junit.jupiter.api.Assertions.assertFalse(exception.getReason().contains("private-token"));
    }

    @Test
    void sendsInvoiceEmailWithBase64PdfAttachmentToBrevo() {
        mockServer.expect(requestTo(BREVO_ENDPOINT))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("api-key", TEST_API_KEY))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.subject").value("Invoice #1001 – MIS and Invoicing System"))
                .andExpect(jsonPath("$.attachment[0].name").value("invoice-1001.pdf"))
                .andExpect(jsonPath("$.attachment[0].content").value("JVBERi0="))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        emailDeliveryService.sendInvoiceEmail(
                "client@example.test",
                "Acme Hospitality",
                1001,
                "Acme Hospitality",
                "Catering",
                "Rs. 5000.00",
                "Rs. 2000.00",
                "Rs. 3000.00",
                "%PDF-".getBytes(java.nio.charset.StandardCharsets.ISO_8859_1),
                "invoice-1001.pdf");
    }
}
