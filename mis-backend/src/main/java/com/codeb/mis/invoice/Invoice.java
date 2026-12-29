package com.codeb.mis.invoice;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.codeb.mis.chain.CustomerChain;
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
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Persistence entity mapped to the {@code invoices} table.
 * Contains only the required assignment columns; Amount Paid is always
 * calculated dynamically as {@code amount_payable - balance}.
 */
@Entity
@Table(
        name = "invoices",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_invoices_invoice_no", columnNames = "invoice_no"),
                @UniqueConstraint(
                        name = "uk_invoices_estimate_payment_date",
                        columnNames = { "estimated_id", "date_of_payment" })
        },
        indexes = {
                @Index(name = "idx_invoices_estimated_id", columnList = "estimated_id"),
                @Index(name = "idx_invoices_chain_id", columnList = "chain_id")
        })
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @NotNull
    @Column(name = "invoice_no", nullable = false, unique = true)
    private Integer invoiceNo;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "estimated_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_invoices_estimated_id"))
    private Estimate estimate;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "chain_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_invoices_chain_id"))
    private CustomerChain chain;

    @NotBlank
    @Size(max = 50)
    @Column(name = "service_details", nullable = false, length = 50)
    private String serviceDetails;

    @NotNull
    @Min(1)
    @Column(name = "qty", nullable = false)
    private Integer qty;

    @NotNull
    @DecimalMin(value = "0.01")
    @Column(name = "cost_per_qty", nullable = false, precision = 12, scale = 2)
    private BigDecimal costPerQty;

    @NotNull
    @DecimalMin(value = "0.01")
    @Column(name = "amount_payable", nullable = false, precision = 12, scale = 2)
    private BigDecimal amountPayable;

    @NotNull
    @DecimalMin(value = "0.00")
    @Column(name = "balance", nullable = false, precision = 12, scale = 2)
    private BigDecimal balance;

    @NotNull
    @Column(name = "date_of_payment", nullable = false)
    private LocalDateTime dateOfPayment;

    @NotNull
    @Column(name = "date_of_service", nullable = false)
    private LocalDate dateOfService;

    @Size(max = 100)
    @Column(name = "delivery_details", length = 100)
    private String deliveryDetails;

    @NotBlank
    @Email
    @Size(max = 255)
    @Column(name = "email_id", nullable = false, length = 255)
    private String emailId;

    protected Invoice() {
    }

    public Invoice(
            Integer invoiceNo,
            Estimate estimate,
            CustomerChain chain,
            String serviceDetails,
            Integer qty,
            BigDecimal costPerQty,
            BigDecimal amountPayable,
            BigDecimal balance,
            LocalDateTime dateOfPayment,
            LocalDate dateOfService,
            String deliveryDetails,
            String emailId) {
        this.invoiceNo = invoiceNo;
        this.estimate = estimate;
        this.chain = chain;
        this.serviceDetails = truncateRequired(serviceDetails, 50, "Service details");
        this.qty = qty;
        this.costPerQty = costPerQty.setScale(2, RoundingMode.HALF_UP);
        this.amountPayable = amountPayable.setScale(2, RoundingMode.HALF_UP);
        this.balance = balance.setScale(2, RoundingMode.HALF_UP);
        this.dateOfPayment = dateOfPayment;
        this.dateOfService = dateOfService;
        this.deliveryDetails = truncateOptional(deliveryDetails, 100);
        updateEmailId(emailId);
    }

    public BigDecimal calculateAmountPaid() {
        return amountPayable.subtract(balance).setScale(2, RoundingMode.HALF_UP);
    }

    public void updateEmailId(String emailId) {
        if (emailId == null || emailId.trim().isEmpty()) {
            throw new IllegalArgumentException("Email ID is required.");
        }
        String trimmed = emailId.trim();
        if (trimmed.length() > 255) {
            throw new IllegalArgumentException("Email ID must not exceed 255 characters.");
        }
        this.emailId = trimmed;
    }

    private String truncateRequired(String value, int maxLength, String label) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " is required.");
        }
        String trimmed = value.trim();
        return trimmed.length() > maxLength ? trimmed.substring(0, maxLength) : trimmed;
    }

    private String truncateOptional(String value, int maxLength) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.length() > maxLength ? trimmed.substring(0, maxLength) : trimmed;
    }

    public Integer getId() {
        return id;
    }

    public Integer getInvoiceNo() {
        return invoiceNo;
    }

    public Estimate getEstimate() {
        return estimate;
    }

    public CustomerChain getChain() {
        return chain;
    }

    public String getServiceDetails() {
        return serviceDetails;
    }

    public Integer getQty() {
        return qty;
    }

    public BigDecimal getCostPerQty() {
        return costPerQty;
    }

    public BigDecimal getAmountPayable() {
        return amountPayable;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public LocalDateTime getDateOfPayment() {
        return dateOfPayment;
    }

    public LocalDate getDateOfService() {
        return dateOfService;
    }

    public String getDeliveryDetails() {
        return deliveryDetails;
    }

    public String getEmailId() {
        return emailId;
    }
}
