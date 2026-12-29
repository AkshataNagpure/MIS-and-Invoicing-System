package com.codeb.mis.invoice;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import com.codeb.mis.estimate.Estimate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

/**
 * Persistence entity mapped to {@code invoice_payments}.
 * Stores partial and full payment history per estimate and links each payment
 * to at most one {@link Invoice} via nullable {@code invoice_id} ({@code ON DELETE SET NULL}).
 */
@Entity
@Table(
        name = "invoice_payments",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_invoice_payments_invoice_id", columnNames = "invoice_id")
        },
        indexes = {
                @Index(name = "idx_invoice_payments_estimated_id", columnList = "estimated_id"),
                @Index(name = "idx_invoice_payments_payment_date", columnList = "payment_date")
        })
public class InvoicePayment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "payment_id")
    private Integer paymentId;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "estimated_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_invoice_payments_estimated_id"))
    private Estimate estimate;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "invoice_id",
            nullable = true,
            foreignKey = @ForeignKey(name = "fk_invoice_payments_invoice_id"))
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private Invoice invoice;

    @NotNull
    @DecimalMin(value = "0.01")
    @Column(name = "amount_paid", nullable = false, precision = 12, scale = 2)
    private BigDecimal amountPaid;

    @NotNull
    @DecimalMin(value = "0.00")
    @Column(name = "balance_after", nullable = false, precision = 12, scale = 2)
    private BigDecimal balanceAfter;

    @NotNull
    @Column(name = "payment_date", nullable = false)
    private LocalDateTime paymentDate;

    protected InvoicePayment() {
    }

    public InvoicePayment(
            Estimate estimate,
            BigDecimal amountPaid,
            BigDecimal balanceAfter,
            LocalDateTime paymentDate) {
        this.estimate = estimate;
        this.amountPaid = amountPaid.setScale(2, RoundingMode.HALF_UP);
        this.balanceAfter = balanceAfter.setScale(2, RoundingMode.HALF_UP);
        this.paymentDate = paymentDate;
    }

    public Integer getPaymentId() {
        return paymentId;
    }

    public Estimate getEstimate() {
        return estimate;
    }

    public Invoice getInvoice() {
        return invoice;
    }

    public void linkInvoice(Invoice invoice) {
        this.invoice = invoice;
    }

    public void unlinkInvoice() {
        this.invoice = null;
    }

    public BigDecimal getAmountPaid() {
        return amountPaid;
    }

    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }
}
