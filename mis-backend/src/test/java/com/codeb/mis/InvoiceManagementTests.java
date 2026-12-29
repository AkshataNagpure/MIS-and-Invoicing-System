package com.codeb.mis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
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
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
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
import com.codeb.mis.invoice.CreateInvoiceRequest;
import com.codeb.mis.invoice.Invoice;
import com.codeb.mis.invoice.InvoiceNumberSequence;
import com.codeb.mis.invoice.InvoiceNumberSequenceRepository;
import com.codeb.mis.invoice.InvoicePayment;
import com.codeb.mis.invoice.InvoicePaymentRepository;
import com.codeb.mis.invoice.InvoiceRepository;
import com.codeb.mis.invoice.InvoiceResponse;
import com.codeb.mis.invoice.InvoiceService;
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
    private InvoiceNumberSequenceRepository sequenceRepository;

    @Autowired
    private InvoiceService invoiceService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @MockBean
    private EmailDeliveryService emailDeliveryService;

    @BeforeEach
    void resetTables() {
        paymentRepository.deleteAllInBatch();
        invoiceRepository.deleteAllInBatch();
        sequenceRepository.deleteAllInBatch();
        estimateRepository.deleteAllInBatch();
        zoneRepository.deleteAllInBatch();
        brandRepository.deleteAllInBatch();
        chainRepository.deleteAllInBatch();
        groupRepository.deleteAllInBatch();
    }

    @Test
    void sequentialNumberingStartsAtOneSupportsPartialCumulativePaymentsAndPdfPreviewAndDownload() throws Exception {
        doNothing().when(emailDeliveryService).sendInvoiceEmail(
                anyString(), anyString(), anyLong(), anyString(), anyString(),
                anyString(), anyString(), anyString(), any(byte[].class), anyString());

        String adminToken = tokenFor("inv-cum-admin@example.com", Role.ADMIN);
        Fixture fixture = createFixture("Hospitality Group", "Acme Hospitality", GSTIN_1, "Banner Print", 8, "1000.00");

        // Preview before any payment: nextInvoiceNo == 1
        mockMvc.perform(get("/api/admin/invoices/estimate/" + fixture.estimate.getEstimatedId())
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nextInvoiceNo").value(1))
                .andExpect(jsonPath("$.gstin").value(GSTIN_1))
                .andExpect(jsonPath("$.amountPayable").value(8000.00))
                .andExpect(jsonPath("$.totalAmountPaid").value(0.00))
                .andExpect(jsonPath("$.currentBalance").value(8000.00));

        // Payment 1: Rs. 2,000 -> Invoice #1, cumulative paid Rs. 2,000, balance Rs. 6,000
        mockMvc.perform(post("/api/admin/invoices")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"estimatedId": %d, "amountPaid": 2000.00, "emailId": "billing@acme.test"}
                        """.formatted(fixture.estimate.getEstimatedId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.invoiceNo").value(1))
                .andExpect(jsonPath("$.gstin").value(GSTIN_1))
                .andExpect(jsonPath("$.amountPayable").value(8000.00))
                .andExpect(jsonPath("$.amountPaid").value(2000.00))
                .andExpect(jsonPath("$.balance").value(6000.00))
                .andExpect(jsonPath("$.emailSent").value(true));

        // Payment 2: Rs. 3,000 -> Invoice #2, cumulative paid Rs. 5,000, balance Rs. 3,000
        mockMvc.perform(post("/api/admin/invoices")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"estimatedId": %d, "amountPaid": 3000.00, "emailId": "billing@acme.test"}
                        """.formatted(fixture.estimate.getEstimatedId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.invoiceNo").value(2))
                .andExpect(jsonPath("$.amountPayable").value(8000.00))
                .andExpect(jsonPath("$.amountPaid").value(5000.00))
                .andExpect(jsonPath("$.balance").value(3000.00));

        // Overpayment rejected
        mockMvc.perform(post("/api/admin/invoices")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"estimatedId": %d, "amountPaid": 3500.00, "emailId": "billing@acme.test"}
                        """.formatted(fixture.estimate.getEstimatedId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Payment amount cannot exceed the remaining balance of Rs. 3000.00."));

        // Payment 3: Rs. 3,000 -> Invoice #3, cumulative paid Rs. 8,000, balance Rs. 0
        mockMvc.perform(post("/api/admin/invoices")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"estimatedId": %d, "amountPaid": 3000.00, "emailId": "accounts@acme.test"}
                        """.formatted(fixture.estimate.getEstimatedId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.invoiceNo").value(3))
                .andExpect(jsonPath("$.amountPayable").value(8000.00))
                .andExpect(jsonPath("$.amountPaid").value(8000.00))
                .andExpect(jsonPath("$.balance").value(0.00));

        // Additional payment after full settlement rejected
        mockMvc.perform(post("/api/admin/invoices")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"estimatedId": %d, "amountPaid": 1.00, "emailId": "accounts@acme.test"}
                        """.formatted(fixture.estimate.getEstimatedId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("This estimate is already fully paid."));

        // Each payment record is linked 1-to-1 with its invoice
        List<InvoicePayment> payments = paymentRepository
                .findByEstimate_EstimatedIdOrderByPaymentDateAscPaymentIdAsc(fixture.estimate.getEstimatedId());
        assertEquals(3, payments.size());
        payments.forEach(payment -> assertNotNull(payment.getInvoice()));

        // PDF download (attachment) & inline preview
        Invoice thirdInvoice = invoiceRepository.findByEstimate_EstimatedIdOrderByInvoiceNoDesc(
                fixture.estimate.getEstimatedId()).get(0);

        byte[] downloaded = mockMvc.perform(get("/api/admin/invoices/" + thirdInvoice.getId() + "/pdf")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string("Content-Disposition",
                        "attachment; filename=\"invoice-3.pdf\""))
                .andReturn().getResponse().getContentAsByteArray();
        assertEquals("%PDF-", new String(downloaded, 0, 5, StandardCharsets.ISO_8859_1));

        mockMvc.perform(get("/api/admin/invoices/" + thirdInvoice.getId() + "/pdf")
                .param("inline", "true")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string("Content-Disposition",
                        "inline; filename=\"invoice-3.pdf\""));

        // Resend email does not duplicate invoice or payment
        mockMvc.perform(post("/api/admin/invoices/" + thirdInvoice.getId() + "/send-email")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.emailSent").value(true));
        assertEquals(3, invoiceRepository.count());
        assertEquals(3, paymentRepository.count());
        verify(emailDeliveryService, times(4)).sendInvoiceEmail(
                anyString(), anyString(), anyLong(), anyString(), anyString(),
                anyString(), anyString(), anyString(), any(byte[].class), anyString());
    }

    @Test
    void supportsInvoiceNumbersBeyondFourDigitsAndNeverReusesDeletedNumbers() throws Exception {
        String adminToken = tokenFor("inv-big-admin@example.com", Role.ADMIN);
        Fixture fixture = createFixture("Big Seq Group", "Scale Corp", GSTIN_1, "Scale Service", 10, "500.00");

        sequenceRepository.saveAndFlush(new InvoiceNumberSequence(
                InvoiceNumberSequence.INVOICE_SEQUENCE_NAME, 9999L));

        mockMvc.perform(post("/api/admin/invoices")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"estimatedId": %d, "amountPaid": 1000.00, "emailId": "a@scale.test"}
                        """.formatted(fixture.estimate.getEstimatedId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.invoiceNo").value(9999));

        // 5-digit invoice number (no 4-digit restriction)
        mockMvc.perform(post("/api/admin/invoices")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"estimatedId": %d, "amountPaid": 1000.00, "emailId": "b@scale.test"}
                        """.formatted(fixture.estimate.getEstimatedId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.invoiceNo").value(10000));

        // Delete invoice #10000 -> next invoice MUST be #10001 (never reuse #10000)
        Invoice inv10000 = invoiceRepository.findAllByOrderByInvoiceNoDesc().get(0);
        assertEquals(10000L, inv10000.getInvoiceNo());

        mockMvc.perform(delete("/api/admin/invoices/" + inv10000.getId())
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());

        // Payment history preserved with invoice_id = NULL
        List<InvoicePayment> payments = paymentRepository
                .findByEstimate_EstimatedIdOrderByPaymentDateAscPaymentIdAsc(fixture.estimate.getEstimatedId());
        assertEquals(2, payments.size());
        InvoicePayment unlinkedPayment = payments.get(1);
        assertNull(unlinkedPayment.getInvoice());

        // Recovery regeneration reuses the unlinked payment and allocates #10001
        mockMvc.perform(post("/api/admin/invoices/estimate/" + fixture.estimate.getEstimatedId()
                + "/payments/" + unlinkedPayment.getPaymentId() + "/regenerate")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"emailId": "regen@scale.test"}
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.invoiceNo").value(10001))
                .andExpect(jsonPath("$.emailId").value("regen@scale.test"));

        // Attempting duplicate regeneration for the SAME payment returns 409 Conflict
        mockMvc.perform(post("/api/admin/invoices/estimate/" + fixture.estimate.getEstimatedId()
                + "/payments/" + unlinkedPayment.getPaymentId() + "/regenerate")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"emailId": "dup@scale.test"}
                        """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("An invoice has already been generated for this payment."));

        assertEquals(2, paymentRepository.count());
    }

    @Test
    void concurrentInvoiceCreationAssignsUniqueSequentialNumbers() throws Exception {
        doNothing().when(emailDeliveryService).sendInvoiceEmail(
                anyString(), anyString(), anyLong(), anyString(), anyString(),
                anyString(), anyString(), anyString(), any(byte[].class), anyString());

        Fixture f1 = createFixture("Conc Group 1", "Conc Co 1", GSTIN_1, "Svc 1", 1, "500.00");
        Fixture f2 = createFixture("Conc Group 2", "Conc Co 2", GSTIN_2, "Svc 2", 1, "500.00");
        Fixture f3 = createFixture("Conc Group 3", "Conc Co 3", "24ABCDE1234F1Z2", "Svc 3", 1, "500.00");

        ExecutorService executor = Executors.newFixedThreadPool(3);
        try {
            List<Callable<InvoiceResponse>> tasks = List.of(
                    () -> invoiceService.createInvoice(new CreateInvoiceRequest(
                            f1.estimate.getEstimatedId(), new BigDecimal("500.00"), "c1@test.com")),
                    () -> invoiceService.createInvoice(new CreateInvoiceRequest(
                            f2.estimate.getEstimatedId(), new BigDecimal("500.00"), "c2@test.com")),
                    () -> invoiceService.createInvoice(new CreateInvoiceRequest(
                            f3.estimate.getEstimatedId(), new BigDecimal("500.00"), "c3@test.com")));

            List<Future<InvoiceResponse>> results = executor.invokeAll(tasks);
            Set<Long> invoiceNos = results.stream()
                    .map(future -> {
                        try {
                            return future.get().invoiceNo();
                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }
                    })
                    .collect(Collectors.toSet());

            assertEquals(3, invoiceNos.size());
            assertTrue(invoiceNos.containsAll(Set.of(1L, 2L, 3L)));
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void validatesMissingZeroNegativePaymentInactiveEstimateAndEmailFailure() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Email delivery is not configured."))
                .when(emailDeliveryService)
                .sendInvoiceEmail(
                        anyString(), anyString(), anyLong(), anyString(), anyString(),
                        anyString(), anyString(), anyString(), any(byte[].class), anyString());

        String adminToken = tokenFor("inv-val-admin@example.com", Role.ADMIN);
        Fixture activeFixture = createFixture("Val Group", "Val Company", GSTIN_1, "Service X", 2, "1000.00");
        Fixture inactiveFixture = createFixture("Inact Group", "Inact Company", GSTIN_2, "Service Y", 1, "500.00");
        inactiveFixture.estimate.deactivate();
        estimateRepository.saveAndFlush(inactiveFixture.estimate);

        // Missing payment amount
        mockMvc.perform(post("/api/admin/invoices")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"estimatedId": %d, "emailId": "client@example.test"}
                        """.formatted(activeFixture.estimate.getEstimatedId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.amountPaid").exists());

        // Zero / negative payment amount
        mockMvc.perform(post("/api/admin/invoices")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"estimatedId": %d, "amountPaid": 0, "emailId": "client@example.test"}
                        """.formatted(activeFixture.estimate.getEstimatedId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.amountPaid").exists());

        mockMvc.perform(post("/api/admin/invoices")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"estimatedId": %d, "amountPaid": -50, "emailId": "client@example.test"}
                        """.formatted(activeFixture.estimate.getEstimatedId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.amountPaid").exists());

        // Inactive estimate rejected
        mockMvc.perform(post("/api/admin/invoices")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"estimatedId": %d, "amountPaid": 500.00, "emailId": "client@example.test"}
                        """.formatted(inactiveFixture.estimate.getEstimatedId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Cannot generate an invoice for an inactive estimate."));

        // Invalid email rejected
        mockMvc.perform(post("/api/admin/invoices")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"estimatedId": %d, "amountPaid": 500.00, "emailId": "not-an-email"}
                        """.formatted(activeFixture.estimate.getEstimatedId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.emailId").exists());

        // Email failure still commits invoice & payment once without duplication
        mockMvc.perform(post("/api/admin/invoices")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"estimatedId": %d, "amountPaid": 1000.00, "emailId": "fail@example.test"}
                        """.formatted(activeFixture.estimate.getEstimatedId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.invoiceNo").value(1))
                .andExpect(jsonPath("$.emailSent").value(false))
                .andExpect(jsonPath("$.emailMessage").exists());

        assertEquals(1, invoiceRepository.count());
        assertEquals(1, paymentRepository.count());
    }

    @Test
    void searchUpdateEmailAndSecurityEnforcementWorkProperly() throws Exception {
        String adminToken = tokenFor("inv-sec-admin@example.com", Role.ADMIN);
        String salesToken = tokenFor("inv-sales@example.com", Role.SALES_PERSON);
        Fixture fixture = createFixture("Search Group", "Horizon Retail", GSTIN_1, "Hoarding Setup", 2, "1500.00");

        mockMvc.perform(post("/api/admin/invoices")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"estimatedId": %d, "amountPaid": 3000.00, "emailId": "old@horizon.test"}
                        """.formatted(fixture.estimate.getEstimatedId())))
                .andExpect(status().isCreated());

        Invoice created = invoiceRepository.findAllByOrderByInvoiceNoDesc().get(0);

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

        // Update only Email ID — no extra invoice or payment created
        mockMvc.perform(put("/api/admin/invoices/" + created.getId())
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"emailId":"new@horizon.test"}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.emailId").value("new@horizon.test"));
        assertEquals(1, invoiceRepository.count());
        assertEquals(1, paymentRepository.count());

        // Unauthenticated -> 401
        mockMvc.perform(get("/api/admin/invoices")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/admin/invoices/summary")).andExpect(status().isUnauthorized());

        // SALES_PERSON -> 403
        mockMvc.perform(get("/api/admin/invoices").header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/invoices/summary").header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/invoices/search").header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/invoices/" + created.getId()).header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/admin/invoices")
                .header("Authorization", "Bearer " + salesToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/api/admin/invoices/" + created.getId())
                .header("Authorization", "Bearer " + salesToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/admin/invoices/" + created.getId())
                .header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/invoices/" + created.getId() + "/pdf")
                .header("Authorization", "Bearer " + salesToken))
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
