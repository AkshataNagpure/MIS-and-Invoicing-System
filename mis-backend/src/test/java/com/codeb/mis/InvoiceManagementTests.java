package com.codeb.mis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.codeb.mis.auth.JwtService;
import com.codeb.mis.auth.email.EmailDeliveryService;
import com.codeb.mis.brand.Brand;
import com.codeb.mis.brand.BrandRepository;
import com.codeb.mis.chain.CustomerChain;
import com.codeb.mis.chain.CustomerChainRepository;
import com.codeb.mis.estimate.Estimate;
import com.codeb.mis.estimate.EstimateRepository;
import com.codeb.mis.group.CustomerGroup;
import com.codeb.mis.group.CustomerGroupRepository;
import com.codeb.mis.invoice.Invoice;
import com.codeb.mis.invoice.InvoicePayment;
import com.codeb.mis.invoice.InvoicePaymentRepository;
import com.codeb.mis.invoice.InvoiceRepository;
import com.codeb.mis.user.Role;
import com.codeb.mis.user.User;
import com.codeb.mis.user.UserRepository;
import com.codeb.mis.user.UserStatus;
import com.codeb.mis.zone.Zone;
import com.codeb.mis.zone.ZoneRepository;

@AutoConfigureMockMvc
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:invoice_mgmt_test;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "app.jwt.secret=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=",
        "app.frontend-url=http://localhost:5173"
})
@Transactional
class InvoiceManagementTests {

    private static final String GSTIN_1 = "27AABCU9603R1ZM";
    private static final String GSTIN_2 = "29ABCDE1234F1Z5";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CustomerGroupRepository groupRepository;

    @Autowired
    private CustomerChainRepository chainRepository;

    @Autowired
    private BrandRepository brandRepository;

    @Autowired
    private ZoneRepository zoneRepository;

    @Autowired
    private EstimateRepository estimateRepository;

    @Autowired
    private InvoicePaymentRepository paymentRepository;

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @MockBean
    private EmailDeliveryService emailDeliveryService;

    @Test
    void partialAndFullPaymentsGenerateUniqueInvoicesCalculateBalanceAndDownloadPdf() throws Exception {
        doNothing().when(emailDeliveryService).sendInvoiceEmail(
                anyString(), anyString(), anyInt(), anyString(), anyString(),
                anyString(), anyString(), anyString(), any(byte[].class), anyString());

        String adminToken = tokenFor("inv-create-admin@example.com", Role.ADMIN);
        Fixture fixture = createFixture("Hospitality Group", "Acme Hospitality", GSTIN_1, "Banner Print", 10, "500.00");

        // Preview before any payment
        mockMvc.perform(get("/api/admin/invoices/estimate/" + fixture.estimate.getEstimatedId())
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nextInvoiceNo").value(1001))
                .andExpect(jsonPath("$.gstnNo").value(GSTIN_1))
                .andExpect(jsonPath("$.amountPayable").value(5000.00))
                .andExpect(jsonPath("$.totalAmountPaid").value(0.00))
                .andExpect(jsonPath("$.currentBalance").value(5000.00))
                .andExpect(jsonPath("$.payments.length()").value(0));

        // Partial payment of Rs. 2000 -> Invoice #1001, Balance Rs. 3000
        mockMvc.perform(post("/api/admin/invoices")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "estimatedId": %d,
                          "amountPaid": 2000.00,
                          "emailId": "billing@acme.test"
                        }
                        """.formatted(fixture.estimate.getEstimatedId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.invoiceNo").value(1001))
                .andExpect(jsonPath("$.estimatedId").value(fixture.estimate.getEstimatedId()))
                .andExpect(jsonPath("$.chainId").value(fixture.chain.getChainId()))
                .andExpect(jsonPath("$.gstnNo").value(GSTIN_1))
                .andExpect(jsonPath("$.amountPayable").value(5000.00))
                .andExpect(jsonPath("$.amountPaid").value(2000.00))
                .andExpect(jsonPath("$.balance").value(3000.00))
                .andExpect(jsonPath("$.emailId").value("billing@acme.test"))
                .andExpect(jsonPath("$.emailSent").value(true));

        verify(emailDeliveryService).sendInvoiceEmail(
                anyString(), anyString(), anyInt(), anyString(), anyString(),
                anyString(), anyString(), anyString(), any(byte[].class), anyString());

        // Overpayment rejected
        mockMvc.perform(post("/api/admin/invoices")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "estimatedId": %d,
                          "amountPaid": 3500.00,
                          "emailId": "billing@acme.test"
                        }
                        """.formatted(fixture.estimate.getEstimatedId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Payment amount cannot exceed the remaining balance of Rs. 3000.00."));

        // Remaining payment of Rs. 3000 -> Invoice #1002, Balance Rs. 0
        mockMvc.perform(post("/api/admin/invoices")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "estimatedId": %d,
                          "amountPaid": 3000.00,
                          "emailId": "accounts@acme.test"
                        }
                        """.formatted(fixture.estimate.getEstimatedId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.invoiceNo").value(1002))
                .andExpect(jsonPath("$.amountPayable").value(5000.00))
                .andExpect(jsonPath("$.amountPaid").value(5000.00))
                .andExpect(jsonPath("$.balance").value(0.00));

        // Additional payment on already fully paid estimate rejected
        mockMvc.perform(post("/api/admin/invoices")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "estimatedId": %d,
                          "amountPaid": 100.00,
                          "emailId": "accounts@acme.test"
                        }
                        """.formatted(fixture.estimate.getEstimatedId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("This estimate is already fully paid."));

        // Summary count == 2
        mockMvc.perform(get("/api/admin/invoices/summary")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalInvoices").value(2));

        // Payment history has 2 distinct records preserved
        assertEquals(2, paymentRepository
                .findByEstimate_EstimatedIdOrderByPaymentDateAscPaymentIdAsc(fixture.estimate.getEstimatedId())
                .size());

        // Download PDF returns valid PDF header bytes
        Invoice firstInvoice = invoiceRepository.findByEstimate_EstimatedIdOrderByInvoiceNoDesc(
                fixture.estimate.getEstimatedId()).get(0);
        byte[] pdfBytes = mockMvc.perform(get("/api/admin/invoices/" + firstInvoice.getId() + "/pdf")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string("Content-Disposition",
                        "attachment; filename=\"invoice-" + firstInvoice.getInvoiceNo() + ".pdf\""))
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        String pdfHeader = new String(pdfBytes, 0, Math.min(pdfBytes.length, 5), StandardCharsets.ISO_8859_1);
        assertEquals("%PDF-", pdfHeader);
        assertTrue(pdfBytes.length > 500);
    }

    @Test
    void rejectsNoPaymentInactiveEstimateAndDuplicatePaymentInvoice() throws Exception {
        String adminToken = tokenFor("inv-val-admin@example.com", Role.ADMIN);
        Fixture activeFixture = createFixture("Val Group", "Val Company", GSTIN_1, "Service X", 2, "1000.00");
        Fixture inactiveFixture = createFixture("Inact Group", "Inact Company", GSTIN_2, "Service Y", 1, "500.00");
        inactiveFixture.estimate.deactivate();
        estimateRepository.saveAndFlush(inactiveFixture.estimate);

        // Neither paymentId nor amountPaid provided
        mockMvc.perform(post("/api/admin/invoices")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "estimatedId": %d,
                          "emailId": "client@example.test"
                        }
                        """.formatted(activeFixture.estimate.getEstimatedId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "A valid partial or full payment is required before generating an invoice."));

        // Inactive estimate rejected
        mockMvc.perform(post("/api/admin/invoices")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "estimatedId": %d,
                          "amountPaid": 500.00,
                          "emailId": "client@example.test"
                        }
                        """.formatted(inactiveFixture.estimate.getEstimatedId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Cannot generate an invoice for an inactive estimate."));

        // Record payment via dedicated endpoint
        mockMvc.perform(post("/api/admin/invoices/estimate/" + activeFixture.estimate.getEstimatedId() + "/payments")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"amountPaid": 750.00}
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.amountPaid").value(750.00))
                .andExpect(jsonPath("$.balanceAfter").value(1250.00));

        InvoicePayment recordedPayment = paymentRepository
                .findByEstimate_EstimatedIdOrderByPaymentDateAscPaymentIdAsc(activeFixture.estimate.getEstimatedId())
                .get(0);

        // First invoice for recordedPayment succeeds
        mockMvc.perform(post("/api/admin/invoices")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "estimatedId": %d,
                          "paymentId": %d,
                          "emailId": "client@example.test"
                        }
                        """.formatted(activeFixture.estimate.getEstimatedId(), recordedPayment.getPaymentId())))
                .andExpect(status().isCreated());

        // Duplicate invoice for SAME payment rejected with 409
        mockMvc.perform(post("/api/admin/invoices")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "estimatedId": %d,
                          "paymentId": %d,
                          "emailId": "client@example.test"
                        }
                        """.formatted(activeFixture.estimate.getEstimatedId(), recordedPayment.getPaymentId())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("An invoice has already been generated for this payment."));

        // Invalid email rejected
        mockMvc.perform(post("/api/admin/invoices")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "estimatedId": %d,
                          "amountPaid": 100.00,
                          "emailId": "not-an-email"
                        }
                        """.formatted(activeFixture.estimate.getEstimatedId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.emailId").exists());
    }

    @Test
    void emailFailureDoesNotFailOrDuplicateInvoice() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Email delivery is not configured."))
                .when(emailDeliveryService)
                .sendInvoiceEmail(
                        anyString(), anyString(), anyInt(), anyString(), anyString(),
                        anyString(), anyString(), anyString(), any(byte[].class), anyString());

        String adminToken = tokenFor("inv-email-admin@example.com", Role.ADMIN);
        Fixture fixture = createFixture("Mail Group", "Mail Company", GSTIN_1, "Print Service", 5, "200.00");

        mockMvc.perform(post("/api/admin/invoices")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "estimatedId": %d,
                          "amountPaid": 1000.00,
                          "emailId": "fail@example.test"
                        }
                        """.formatted(fixture.estimate.getEstimatedId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.invoiceNo").isNumber())
                .andExpect(jsonPath("$.emailSent").value(false))
                .andExpect(jsonPath("$.emailMessage").exists());

        assertEquals(1, invoiceRepository.count());
    }

    @Test
    void searchUpdateEmailAndDeletePreserveEstimateChainAndPaymentsAndAllowRegeneration() throws Exception {
        String adminToken = tokenFor("inv-crud-admin@example.com", Role.ADMIN);
        Fixture fixture = createFixture("Search Group", "Horizon Retail", GSTIN_1, "Hoarding Setup", 2, "1500.00");

        mockMvc.perform(post("/api/admin/invoices")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "estimatedId": %d,
                          "amountPaid": 3000.00,
                          "emailId": "old@horizon.test"
                        }
                        """.formatted(fixture.estimate.getEstimatedId())))
                .andExpect(status().isCreated());

        Invoice created = invoiceRepository.findAllByOrderByInvoiceNoDesc().get(0);

        // Search by company name, invoice no, estimate id, chain id
        mockMvc.perform(get("/api/admin/invoices/search")
                .param("query", "horizon")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
        mockMvc.perform(get("/api/admin/invoices/search")
                .param("query", String.valueOf(created.getInvoiceNo()))
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
        mockMvc.perform(get("/api/admin/invoices/search")
                .param("query", String.valueOf(fixture.estimate.getEstimatedId()))
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
        mockMvc.perform(get("/api/admin/invoices/search")
                .param("query", String.valueOf(fixture.chain.getChainId()))
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        // Update only Email ID
        mockMvc.perform(put("/api/admin/invoices/" + created.getId())
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"emailId":"new@horizon.test"}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.emailId").value("new@horizon.test"))
                .andExpect(jsonPath("$.invoiceNo").value(created.getInvoiceNo()))
                .andExpect(jsonPath("$.amountPayable").value(3000.00));

        // Delete invoice -> estimate, chain, and payment history remain intact
        mockMvc.perform(delete("/api/admin/invoices/" + created.getId())
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());

        assertEquals(0, invoiceRepository.count());
        assertTrue(estimateRepository.existsById(fixture.estimate.getEstimatedId()));
        assertTrue(chainRepository.existsById(fixture.chain.getChainId()));
        InvoicePayment preservedPayment = paymentRepository
                .findByEstimate_EstimatedIdOrderByPaymentDateAscPaymentIdAsc(fixture.estimate.getEstimatedId())
                .get(0);

        // Regenerate invoice from preserved payment
        mockMvc.perform(post("/api/admin/invoices")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "estimatedId": %d,
                          "paymentId": %d,
                          "emailId": "regen@horizon.test"
                        }
                        """.formatted(fixture.estimate.getEstimatedId(), preservedPayment.getPaymentId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.emailId").value("regen@horizon.test"))
                .andExpect(jsonPath("$.balance").value(0.00));
    }

    @Test
    void invoiceEndpointsRequireAdminRole() throws Exception {
        String salesToken = tokenFor("inv-sales@example.com", Role.SALES_PERSON);

        mockMvc.perform(get("/api/admin/invoices")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/admin/invoices/summary")).andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/admin/invoices").header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/invoices/summary").header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/invoices/search").header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/invoices/1").header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/admin/invoices")
                .header("Authorization", "Bearer " + salesToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/api/admin/invoices/1")
                .header("Authorization", "Bearer " + salesToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/admin/invoices/1").header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/invoices/1/pdf").header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());
    }

    private Fixture createFixture(
            String groupName, String companyName, String gstin,
            String service, int qty, String costPerUnit) {
        CustomerGroup group = groupRepository.saveAndFlush(new CustomerGroup(groupName));
        CustomerChain chain = chainRepository.saveAndFlush(new CustomerChain(companyName, gstin, group));
        Brand brand = brandRepository.saveAndFlush(new Brand(companyName + " Brand", chain));
        Zone zone = zoneRepository.saveAndFlush(new Zone("Main Zone", brand));
        Estimate estimate = estimateRepository.saveAndFlush(new Estimate(
                chain,
                group.getGroupName(),
                brand.getBrandName(),
                zone.getZoneName(),
                service,
                qty,
                new BigDecimal(costPerUnit),
                LocalDate.of(2027, 4, 15),
                "Standard delivery"));
        return new Fixture(chain, estimate);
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

    private record Fixture(CustomerChain chain, Estimate estimate) {
    }
}
