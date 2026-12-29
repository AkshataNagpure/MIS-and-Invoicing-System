package com.codeb.mis.invoice;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

import com.codeb.mis.auth.email.EmailDeliveryService;
import com.codeb.mis.estimate.Estimate;
import com.codeb.mis.estimate.EstimateRepository;

@Service
public class InvoiceService {

    private static final Logger logger = LoggerFactory.getLogger(InvoiceService.class);
    private static final BigDecimal MAX_DECIMAL_12_2 = new BigDecimal("9999999999.99");

    private final InvoiceRepository invoiceRepository;
    private final InvoicePaymentRepository paymentRepository;
    private final EstimateRepository estimateRepository;
    private final InvoicePdfService pdfService;
    private final EmailDeliveryService emailDeliveryService;
    private final TransactionTemplate transactionTemplate;

    public InvoiceService(
            InvoiceRepository invoiceRepository,
            InvoicePaymentRepository paymentRepository,
            EstimateRepository estimateRepository,
            InvoicePdfService pdfService,
            EmailDeliveryService emailDeliveryService,
            TransactionTemplate transactionTemplate) {
        this.invoiceRepository = invoiceRepository;
        this.paymentRepository = paymentRepository;
        this.estimateRepository = estimateRepository;
        this.pdfService = pdfService;
        this.emailDeliveryService = emailDeliveryService;
        this.transactionTemplate = transactionTemplate;
    }

    @Transactional(readOnly = true)
    public List<InvoiceResponse> listInvoices() {
        return invoiceRepository.findAllByOrderByInvoiceNoDesc().stream()
                .map(InvoiceResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<InvoiceResponse> searchInvoices(String query) {
        String trimmed = query == null ? "" : query.trim();
        if (trimmed.isEmpty()) {
            return listInvoices();
        }
        return invoiceRepository.search(trimmed).stream()
                .map(InvoiceResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public InvoiceSummaryResponse getSummary() {
        return new InvoiceSummaryResponse(invoiceRepository.count());
    }

    @Transactional(readOnly = true)
    public InvoiceResponse getInvoice(Integer id) {
        return InvoiceResponse.from(findInvoice(id));
    }

    @Transactional(readOnly = true)
    public InvoiceEstimateDetailsResponse getEstimateDetailsForInvoice(Integer estimatedId) {
        Estimate estimate = findEstimate(estimatedId);
        List<InvoicePayment> payments = paymentRepository
                .findByEstimate_EstimatedIdOrderByPaymentDateAscPaymentIdAsc(estimatedId);
        List<Invoice> invoices = invoiceRepository
                .findByEstimate_EstimatedIdOrderByInvoiceNoDesc(estimatedId);

        Set<LocalDateTime> invoicedDates = invoices.stream()
                .map(Invoice::getDateOfPayment)
                .collect(Collectors.toSet());

        BigDecimal totalPaid = calculateTotalPaid(payments);
        BigDecimal amountPayable = estimate.getTotalCost().setScale(2, RoundingMode.HALF_UP);
        BigDecimal currentBalance = amountPayable.subtract(totalPaid).max(BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP);

        List<InvoicePaymentResponse> paymentResponses = payments.stream()
                .map(payment -> InvoicePaymentResponse.from(
                        payment,
                        invoicedDates.contains(payment.getPaymentDate())))
                .toList();

        List<InvoiceResponse> invoiceResponses = invoices.stream()
                .map(InvoiceResponse::from)
                .toList();

        return new InvoiceEstimateDetailsResponse(
                generateNextInvoiceNo(),
                estimate.getEstimatedId(),
                estimate.isActive(),
                estimate.getChain().getChainId(),
                estimate.getChain().getCompanyName(),
                estimate.getGroupName(),
                estimate.getBrandName(),
                estimate.getZoneName(),
                estimate.getChain().getGstnNo(),
                estimate.getService(),
                estimate.getQty(),
                estimate.getCostPerUnit(),
                amountPayable,
                totalPaid,
                currentBalance,
                estimate.getDeliveryDate(),
                estimate.getDeliveryDetails(),
                paymentResponses,
                invoiceResponses);
    }

    @Transactional
    public InvoicePaymentResponse recordPayment(Integer estimatedId, RecordPaymentRequest request) {
        Estimate estimate = findActiveEstimate(estimatedId);
        validateEstimateAmountBounds(estimate);
        InvoicePayment saved = saveNewPayment(estimate, request.amountPaid());
        return InvoicePaymentResponse.from(saved, false);
    }

    /**
     * Persists the invoice inside a DB transaction first, then attempts PDF generation
     * and Brevo email delivery outside the transaction so email failures never create
     * duplicate invoices or roll back a valid recorded payment/invoice.
     */
    public InvoiceResponse createInvoice(CreateInvoiceRequest request) {
        PersistedInvoiceResult persisted = transactionTemplate.execute(status -> persistInvoice(request));
        if (persisted == null) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not create invoice.");
        }

        EmailDeliveryOutcome emailOutcome = sendInvoiceEmailSafely(
                persisted.invoice(),
                persisted.pdfBytes());

        return InvoiceResponse.from(
                persisted.invoice(),
                emailOutcome.sent(),
                emailOutcome.message());
    }

    @Transactional
    public InvoiceResponse updateInvoiceEmail(Integer id, UpdateInvoiceRequest request) {
        Invoice invoice = findInvoice(id);
        invoice.updateEmailId(request.emailId());
        return InvoiceResponse.from(invoiceRepository.saveAndFlush(invoice));
    }

    @Transactional
    public void deleteInvoice(Integer id) {
        Invoice invoice = findInvoice(id);
        invoiceRepository.delete(invoice);
        invoiceRepository.flush();
    }

    @Transactional(readOnly = true)
    public byte[] generateInvoicePdf(Integer id) {
        Invoice invoice = findInvoice(id);
        List<InvoicePayment> history = paymentRepository
                .findByEstimate_EstimatedIdOrderByPaymentDateAscPaymentIdAsc(
                        invoice.getEstimate().getEstimatedId());
        return pdfService.generateInvoicePdf(invoice, history);
    }

    public InvoiceResponse resendInvoiceEmail(Integer id) {
        PersistedInvoiceResult loaded = transactionTemplate.execute(status -> {
            Invoice invoice = findInvoice(id);
            List<InvoicePayment> history = paymentRepository
                    .findByEstimate_EstimatedIdOrderByPaymentDateAscPaymentIdAsc(
                            invoice.getEstimate().getEstimatedId());
            byte[] pdfBytes = pdfService.generateInvoicePdf(invoice, history);
            return new PersistedInvoiceResult(invoice, pdfBytes);
        });
        if (loaded == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Invoice was not found.");
        }
        EmailDeliveryOutcome emailOutcome = sendInvoiceEmailSafely(loaded.invoice(), loaded.pdfBytes());
        return InvoiceResponse.from(
                loaded.invoice(),
                emailOutcome.sent(),
                emailOutcome.message());
    }

    private PersistedInvoiceResult persistInvoice(CreateInvoiceRequest request) {
        Estimate estimate = findActiveEstimate(request.estimatedId());
        validateEstimateAmountBounds(estimate);

        boolean hasPaymentId = request.paymentId() != null;
        boolean hasAmountPaid = request.amountPaid() != null;
        if (!hasPaymentId && !hasAmountPaid) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A valid partial or full payment is required before generating an invoice.");
        }
        if (hasPaymentId && hasAmountPaid) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Choose either an existing payment or enter a new payment amount, not both.");
        }

        InvoicePayment payment;
        if (hasPaymentId) {
            payment = paymentRepository
                    .findByPaymentIdAndEstimate_EstimatedId(request.paymentId(), estimate.getEstimatedId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST, "Selected payment was not found for this estimate."));
            if (invoiceRepository.existsByEstimate_EstimatedIdAndDateOfPayment(
                    estimate.getEstimatedId(), payment.getPaymentDate())) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "An invoice has already been generated for this payment.");
            }
        } else {
            payment = saveNewPayment(estimate, request.amountPaid());
        }

        List<InvoicePayment> history = paymentRepository
                .findByEstimate_EstimatedIdOrderByPaymentDateAscPaymentIdAsc(estimate.getEstimatedId());

        BigDecimal amountPayable = estimate.getTotalCost().setScale(2, RoundingMode.HALF_UP);
        BigDecimal balance = payment.getBalanceAfter().setScale(2, RoundingMode.HALF_UP);
        Integer invoiceNo = generateNextInvoiceNo();

        Invoice invoice = new Invoice(
                invoiceNo,
                estimate,
                estimate.getChain(),
                estimate.getService(),
                estimate.getQty(),
                estimate.getCostPerUnit(),
                amountPayable,
                balance,
                payment.getPaymentDate(),
                estimate.getDeliveryDate(),
                estimate.getDeliveryDetails(),
                request.emailId());

        try {
            Invoice saved = invoiceRepository.saveAndFlush(invoice);
            byte[] pdfBytes = pdfService.generateInvoicePdf(saved, history);
            return new PersistedInvoiceResult(saved, pdfBytes);
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Could not create invoice because a duplicate invoice number or payment invoice already exists.");
        }
    }

    private InvoicePayment saveNewPayment(Estimate estimate, BigDecimal rawAmount) {
        if (rawAmount == null || rawAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Payment amount must be greater than zero.");
        }
        BigDecimal amountPaid = rawAmount.setScale(2, RoundingMode.HALF_UP);
        BigDecimal amountPayable = estimate.getTotalCost().setScale(2, RoundingMode.HALF_UP);

        List<InvoicePayment> existingPayments = paymentRepository
                .findByEstimate_EstimatedIdOrderByPaymentDateAscPaymentIdAsc(estimate.getEstimatedId());
        BigDecimal totalAlreadyPaid = calculateTotalPaid(existingPayments);
        BigDecimal remainingBalance = amountPayable.subtract(totalAlreadyPaid)
                .setScale(2, RoundingMode.HALF_UP);

        if (remainingBalance.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "This estimate is already fully paid.");
        }
        if (amountPaid.compareTo(remainingBalance) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Payment amount cannot exceed the remaining balance of Rs. " + remainingBalance.toPlainString() + ".");
        }

        BigDecimal balanceAfter = remainingBalance.subtract(amountPaid)
                .setScale(2, RoundingMode.HALF_UP);

        LocalDateTime paymentDate = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        if (!existingPayments.isEmpty()) {
            LocalDateTime lastPaymentDate = existingPayments.get(existingPayments.size() - 1).getPaymentDate();
            if (!paymentDate.isAfter(lastPaymentDate)) {
                paymentDate = lastPaymentDate.plusNanos(1000);
            }
        }

        return paymentRepository.saveAndFlush(new InvoicePayment(
                estimate,
                amountPaid,
                balanceAfter,
                paymentDate));
    }

    private EmailDeliveryOutcome sendInvoiceEmailSafely(Invoice invoice, byte[] pdfBytes) {
        try {
            String filename = "invoice-" + invoice.getInvoiceNo() + ".pdf";
            emailDeliveryService.sendInvoiceEmail(
                    invoice.getEmailId(),
                    invoice.getChain().getCompanyName(),
                    invoice.getInvoiceNo(),
                    invoice.getChain().getCompanyName(),
                    invoice.getServiceDetails(),
                    InvoicePdfService.formatMoney(invoice.getAmountPayable()),
                    InvoicePdfService.formatMoney(invoice.calculateAmountPaid()),
                    InvoicePdfService.formatMoney(invoice.getBalance()),
                    pdfBytes,
                    filename);
            return new EmailDeliveryOutcome(
                    true,
                    "Invoice email sent successfully to " + invoice.getEmailId() + ".");
        } catch (ResponseStatusException exception) {
            logger.warn("Invoice #{} created, but email delivery failed: {}",
                    invoice.getInvoiceNo(), exception.getReason());
            return new EmailDeliveryOutcome(
                    false,
                    "Invoice #" + invoice.getInvoiceNo() + " was saved, but email delivery failed: "
                            + (exception.getReason() == null ? "Email service unavailable." : exception.getReason()));
        } catch (Exception exception) {
            logger.warn("Invoice #{} created, but unexpected email error occurred ({})",
                    invoice.getInvoiceNo(), exception.getClass().getSimpleName());
            return new EmailDeliveryOutcome(
                    false,
                    "Invoice #" + invoice.getInvoiceNo() + " was saved, but email delivery could not be completed.");
        }
    }

    private Estimate findEstimate(Integer estimatedId) {
        return estimateRepository.findWithChainAndGroupByEstimatedId(estimatedId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Estimate was not found."));
    }

    private Estimate findActiveEstimate(Integer estimatedId) {
        Estimate estimate = findEstimate(estimatedId);
        if (!estimate.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Cannot generate an invoice for an inactive estimate.");
        }
        return estimate;
    }

    private Invoice findInvoice(Integer id) {
        return invoiceRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Invoice was not found."));
    }

    private void validateEstimateAmountBounds(Estimate estimate) {
        if (estimate.getTotalCost() == null
                || estimate.getTotalCost().compareTo(BigDecimal.ZERO) <= 0
                || estimate.getTotalCost().compareTo(MAX_DECIMAL_12_2) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Estimate total amount is outside the supported invoice range.");
        }
    }

    private BigDecimal calculateTotalPaid(List<InvoicePayment> payments) {
        return payments.stream()
                .map(InvoicePayment::getAmountPaid)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private Integer generateNextInvoiceNo() {
        Integer max = invoiceRepository.findMaxInvoiceNo();
        return (max == null ? 1000 : max) + 1;
    }

    private record PersistedInvoiceResult(Invoice invoice, byte[] pdfBytes) {
    }

    private record EmailDeliveryOutcome(boolean sent, String message) {
    }
}
