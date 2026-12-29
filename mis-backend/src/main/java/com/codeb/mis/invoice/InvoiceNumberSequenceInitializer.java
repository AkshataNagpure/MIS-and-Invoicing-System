package com.codeb.mis.invoice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Ensures the {@code INVOICE_NO} row exists in {@code invoice_number_sequence}
 * at application startup, preserving any existing invoice numbers.
 */
@Component
public class InvoiceNumberSequenceInitializer implements ApplicationRunner {

    private static final Logger logger = LoggerFactory.getLogger(InvoiceNumberSequenceInitializer.class);

    private final InvoiceNumberSequenceRepository sequenceRepository;
    private final InvoiceRepository invoiceRepository;

    public InvoiceNumberSequenceInitializer(
            InvoiceNumberSequenceRepository sequenceRepository,
            InvoiceRepository invoiceRepository) {
        this.sequenceRepository = sequenceRepository;
        this.invoiceRepository = invoiceRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (sequenceRepository.existsById(InvoiceNumberSequence.INVOICE_SEQUENCE_NAME)) {
            return;
        }
        Long maxExisting = invoiceRepository.findMaxInvoiceNo();
        long initialNextValue = (maxExisting == null ? 0L : maxExisting) + 1L;
        sequenceRepository.saveAndFlush(
                new InvoiceNumberSequence(InvoiceNumberSequence.INVOICE_SEQUENCE_NAME, initialNextValue));
        logger.info("Initialized invoice_number_sequence with next_value={}", initialNextValue);
    }
}
