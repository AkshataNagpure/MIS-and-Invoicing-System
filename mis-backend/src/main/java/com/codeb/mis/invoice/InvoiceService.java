package com.codeb.mis.invoice;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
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
    private final InvoiceNumberSequenceRepository sequenceRepository;
    private final EstimateRepository estimateRepository;
    private final InvoicePdfService pdfService;
    private final EmailDeliveryService emailDeliveryService;
    private final TransactionTemplate transactionTemplate;
    private final TransactionTemplate requiresNewTransactionTemplate;

    public InvoiceService(
            InvoiceRepository invoiceRepository,
            InvoicePaymentRepository paymentRepository,
            InvoiceNumberSequenceRepository sequenceRepository,
            EstimateRepository estimateRepository,
            InvoicePdfService pdfService,
            EmailDeliveryService emailDeliveryService,
            TransactionTemplate transactionTemplate,
            PlatformTransactionManager transactionManager) {
        this.invoiceRepository = invoiceRepository;
        this.paymentRepository = paymentRepository;
        this.sequenceRepository = sequenceRepository;
        this.estimateRepository = estimateRepository;
        this.pdfService = pdfService;
        this.emailDeliveryService = emailDeliveryService;
        this.transactionTemplate = transactionTemplate;
        this.requiresNewTransactionTemplate = new TransactionTemplate(transactionManager);
        this.requiresNewTransactionTemplate.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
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

        BigDecimal totalPaid = calculateTotalPaid(payments);
        BigDecimal amountPayable = estimate.getTotalCost().setScale(2, RoundingMode.HALF_UP);
        BigDecimal currentBalance = amountPayable.subtract(totalPaid).max(BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP);

        List<InvoicePaymentResponse> paymentResponses = payments.stream()
                .map(InvoicePaymentResponse::from)
                .toList();

        List<InvoiceResponse> invoiceResponses = invoices.stream()
                .map(InvoiceResponse::from)
                .toList();

        return new InvoiceEstimateDetailsResponse(
                peekNextInvoiceNo(),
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

    /**
     * Records a newly received partial/full payment, allocates a unique sequential BIGINT
     * invoice number (never reused), creates the invoice, and links the payment to it
     * atomically inside a DB transaction. PDF email delivery runs outside the transaction
     * so email failures never roll back or duplicate the invoice or payment.
     */
    public InvoiceResponse createInvoice(CreateInvoiceRequest request) {
        PersistedInvoiceResult persisted = transactionTemplate.execute(status -> persistNewPaymentInvoice(request));
        if (persisted == null) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not create invoice.");
        }

        EmailDeliveryOutcome emailOutcome = sendInvoiceEmailSafely(persisted.invoice(), persisted.pdfBytes());
        return InvoiceResponse.from(
                persisted.invoice(),
                emailOutcome.sent(),
                emailOutcome.message());
    }

    /**
     * Recovery endpoint for regenerating an invoice for an existing unlinked payment
     * (for example, after an invoice was deleted) without recording a duplicate payment.
     */
    public InvoiceResponse regenerateInvoiceForPayment(
            Integer estimatedId,
            Integer paymentId,
            UpdateInvoiceRequest request) {
        PersistedInvoiceResult persisted = transactionTemplate.execute(
                status -> persistRegeneratedInvoice(estimatedId, paymentId, request.emailId()));
        if (persisted == null) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not regenerate invoice.");
        }

        EmailDeliveryOutcome emailOutcome = sendInvoiceEmailSafely(persisted.invoice(), persisted.pdfBytes());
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

    /**
     * Deletes only the invoice row. Clears {@code invoice_payments.invoice_id} to NULL
     * (matching {@code ON DELETE SET NULL}) so payment history, estimate, and chain records
     * remain intact. The deleted invoice number is never reused.
     */
    @Transactional
    public void deleteInvoice(Integer id) {
        Invoice invoice = findInvoice(id);
        paymentRepository.clearInvoiceReference(invoice.getId());
        invoiceRepository.delete(invoice);
        invoiceRepository.flush();
    }

    @Transactional(readOnly = true)
    public byte[] generateInvoicePdf(Integer id) {
        Invoice invoice = findInvoice(id);
        List<InvoicePayment> historyUpToInvoice = loadPaymentHistoryUpTo(
                invoice.getEstimate().getEstimatedId(),
                invoice.getDateOfPayment());
        return pdfService.generateInvoicePdf(invoice, historyUpToInvoice);
    }

    public InvoiceResponse resendInvoiceEmail(Integer id) {
        PersistedInvoiceResult loaded = transactionTemplate.execute(status -> {
            Invoice invoice = findInvoice(id);
            List<InvoicePayment> historyUpToInvoice = loadPaymentHistoryUpTo(
                    invoice.getEstimate().getEstimatedId(),
                    invoice.getDateOfPayment());
            byte[] pdfBytes = pdfService.generateInvoicePdf(invoice, historyUpToInvoice);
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

    private PersistedInvoiceResult persistNewPaymentInvoice(CreateInvoiceRequest request) {
        // Pessimistically lock estimate row to prevent concurrent overpayments
        estimateRepository.findLockedByEstimatedId(request.estimatedId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Estimate was not found."));
        Estimate estimate = findActiveEstimate(request.estimatedId());
        validateEstimateAmountBounds(estimate);

        InvoicePayment payment = saveNewPayment(estimate, request.amountPaid());
        return saveInvoiceAndLinkPayment(estimate, payment, request.emailId());
    }

    private PersistedInvoiceResult persistRegeneratedInvoice(
            Integer estimatedId,
            Integer paymentId,
            String emailId) {
        estimateRepository.findLockedByEstimatedId(estimatedId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Estimate was not found."));
        Estimate estimate = findActiveEstimate(estimatedId);
        validateEstimateAmountBounds(estimate);

        InvoicePayment payment = paymentRepository
                .findByPaymentIdAndEstimate_EstimatedId(paymentId, estimatedId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Payment record was not found for this estimate."));

        if (payment.getInvoice() != null
                || invoiceRepository.existsByEstimate_EstimatedIdAndDateOfPayment(
                        estimatedId, payment.getPaymentDate())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "An invoice has already been generated for this payment.");
        }

        return saveInvoiceAndLinkPayment(estimate, payment, emailId);
    }

    private PersistedInvoiceResult saveInvoiceAndLinkPayment(
            Estimate estimate,
            InvoicePayment payment,
            String emailId) {
        Long invoiceNo = allocateNextInvoiceNo();
        BigDecimal amountPayable = estimate.getTotalCost().setScale(2, RoundingMode.HALF_UP);
        BigDecimal balance = payment.getBalanceAfter().setScale(2, RoundingMode.HALF_UP);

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
                emailId);

        try {
            Invoice savedInvoice = invoiceRepository.saveAndFlush(invoice);
            payment.linkInvoice(savedInvoice);
            paymentRepository.saveAndFlush(payment);

            List<InvoicePayment> historyUpToInvoice = loadPaymentHistoryUpTo(
                    estimate.getEstimatedId(),
                    savedInvoice.getDateOfPayment());
            byte[] pdfBytes = pdfService.generateInvoicePdf(savedInvoice, historyUpToInvoice);
            return new PersistedInvoiceResult(savedInvoice, pdfBytes);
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

    private Long peekNextInvoiceNo() {
        long maxExisting = defaultZero(invoiceRepository.findMaxInvoiceNo());
        long seqNext = sequenceRepository.findById(InvoiceNumberSequence.INVOICE_SEQUENCE_NAME)
                .map(InvoiceNumberSequence::getNextValue)
                .orElse(1L);
        return Math.max(seqNext, maxExisting + 1L);
    }

    private Long allocateNextInvoiceNo() {
        long maxExisting = defaultZero(invoiceRepository.findMaxInvoiceNo());
        InvoiceNumberSequence sequence = sequenceRepository
                .findLockedBySequenceName(InvoiceNumberSequence.INVOICE_SEQUENCE_NAME)
                .orElseGet(() -> {
                    ensureSequenceRowExists(maxExisting);
                    return sequenceRepository
                            .findLockedBySequenceName(InvoiceNumberSequence.INVOICE_SEQUENCE_NAME)
                            .orElseThrow(() -> new ResponseStatusException(
                                    HttpStatus.INTERNAL_SERVER_ERROR,
                                    "Could not initialize invoice number sequence."));
                });

        long allocated = Math.max(sequence.getNextValue(), maxExisting + 1L);
        sequence.setNextValue(allocated + 1L);
        sequenceRepository.saveAndFlush(sequence);
        return allocated;
    }

    private void ensureSequenceRowExists(long maxExisting) {
        try {
            requiresNewTransactionTemplate.executeWithoutResult(status -> {
                if (!sequenceRepository.existsById(InvoiceNumberSequence.INVOICE_SEQUENCE_NAME)) {
                    sequenceRepository.saveAndFlush(new InvoiceNumberSequence(
                            InvoiceNumberSequence.INVOICE_SEQUENCE_NAME,
                            Math.max(1L, maxExisting + 1L)));
                }
            });
        } catch (DataIntegrityViolationException ignored) {
            // Another concurrent transaction initialized the sequence row first.
        }
    }

    private long defaultZero(Long value) {
        return value == null ? 0L : value;
    }

    private List<InvoicePayment> loadPaymentHistoryUpTo(Integer estimatedId, LocalDateTime cutoff) {
        return paymentRepository
                .findByEstimate_EstimatedIdOrderByPaymentDateAscPaymentIdAsc(estimatedId)
                .stream()
                .filter(payment -> !payment.getPaymentDate().isAfter(cutoff))
                .toList();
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

    private record PersistedInvoiceResult(Invoice invoice, byte[] pdfBytes) {
    }

    private record EmailDeliveryOutcome(boolean sent, String message) {
    }
}
