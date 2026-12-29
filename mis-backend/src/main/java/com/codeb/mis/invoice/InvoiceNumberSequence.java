package com.codeb.mis.invoice;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Concurrency-safe sequence table for invoice numbers.
 * {@code next_value} starts at 1, increments sequentially without a four-digit limit,
 * and is never decremented when invoices are deleted.
 */
@Entity
@Table(name = "invoice_number_sequence")
public class InvoiceNumberSequence {

    public static final String INVOICE_SEQUENCE_NAME = "INVOICE_NO";

    @Id
    @Column(name = "sequence_name", length = 50, nullable = false)
    private String sequenceName;

    @Column(name = "next_value", nullable = false)
    private Long nextValue;

    protected InvoiceNumberSequence() {
    }

    public InvoiceNumberSequence(String sequenceName, Long nextValue) {
        this.sequenceName = sequenceName;
        this.nextValue = nextValue;
    }

    public String getSequenceName() {
        return sequenceName;
    }

    public Long getNextValue() {
        return nextValue;
    }

    public void setNextValue(Long nextValue) {
        this.nextValue = nextValue;
    }
}
