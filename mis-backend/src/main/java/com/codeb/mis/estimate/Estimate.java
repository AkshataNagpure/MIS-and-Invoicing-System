package com.codeb.mis.estimate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.codeb.mis.chain.CustomerChain;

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
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Persistence entity mapped to the {@code estimates} table.
 * Each estimate is linked to a {@link CustomerChain} via {@code chain_id}
 * for future Invoice Generation and snapshots the selected hierarchy names.
 */
@Entity
@Table(
        name = "estimates",
        indexes = {
                @Index(name = "idx_estimates_chain_id", columnList = "chain_id"),
                @Index(name = "idx_estimates_brand_name", columnList = "brand_name"),
                @Index(name = "idx_estimates_is_active", columnList = "is_active")
        })
public class Estimate {

    public static final BigDecimal MAX_TOTAL_COST = new BigDecimal("999999999999.99");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "estimated_id")
    private Integer estimatedId;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "chain_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_estimates_chain_id"))
    private CustomerChain chain;

    @NotBlank
    @Size(max = 50)
    @Column(name = "group_name", nullable = false, length = 50)
    private String groupName;

    @NotBlank
    @Size(max = 50)
    @Column(name = "brand_name", nullable = false, length = 50)
    private String brandName;

    @NotBlank
    @Size(max = 50)
    @Column(name = "zone_name", nullable = false, length = 50)
    private String zoneName;

    @NotBlank
    @Size(max = 100)
    @Column(name = "service", nullable = false, length = 100)
    private String service;

    @NotNull
    @Min(1)
    @Column(name = "qty", nullable = false)
    private Integer qty;

    @NotNull
    @DecimalMin(value = "0.01")
    @Column(name = "cost_per_unit", nullable = false, precision = 12, scale = 2)
    private BigDecimal costPerUnit;

    @NotNull
    @DecimalMin(value = "0.01")
    @Column(name = "total_cost", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalCost;

    @NotNull
    @Column(name = "delivery_date", nullable = false)
    private LocalDate deliveryDate;

    @Size(max = 500)
    @Column(name = "delivery_details", length = 500)
    private String deliveryDetails;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected Estimate() {
    }

    public Estimate(
            CustomerChain chain,
            String groupName,
            String brandName,
            String zoneName,
            String service,
            Integer qty,
            BigDecimal costPerUnit,
            LocalDate deliveryDate,
            String deliveryDetails) {
        updateDetails(chain, groupName, brandName, zoneName, service, qty, costPerUnit, deliveryDate, deliveryDetails);
        this.active = true;
    }

    public static BigDecimal calculateTotalCost(Integer qty, BigDecimal costPerUnit) {
        if (qty == null || qty < 1) {
            throw new IllegalArgumentException("Total quantity must be a positive whole number.");
        }
        if (costPerUnit == null || costPerUnit.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Cost per quantity must be greater than zero.");
        }
        BigDecimal normalizedUnitCost = costPerUnit.setScale(2, RoundingMode.HALF_UP);
        BigDecimal computed = normalizedUnitCost
                .multiply(BigDecimal.valueOf(qty))
                .setScale(2, RoundingMode.HALF_UP);
        if (computed.compareTo(MAX_TOTAL_COST) > 0) {
            throw new IllegalArgumentException("Estimated total exceeds the maximum supported amount.");
        }
        return computed;
    }

    public void updateDetails(
            CustomerChain chain,
            String groupName,
            String brandName,
            String zoneName,
            String service,
            Integer qty,
            BigDecimal costPerUnit,
            LocalDate deliveryDate,
            String deliveryDetails) {
        if (chain == null) {
            throw new IllegalArgumentException("Chain selection is required.");
        }
        this.chain = chain;
        this.groupName = requireBounded(groupName, 50, "Group name");
        this.brandName = requireBounded(brandName, 50, "Brand name");
        this.zoneName = requireBounded(zoneName, 50, "Zone name");
        this.service = requireBounded(service, 100, "Service provided");
        this.qty = qty;
        this.costPerUnit = costPerUnit.setScale(2, RoundingMode.HALF_UP);
        this.totalCost = calculateTotalCost(qty, this.costPerUnit);
        if (deliveryDate == null) {
            throw new IllegalArgumentException("Expected delivery date is required.");
        }
        this.deliveryDate = deliveryDate;
        if (deliveryDetails == null || deliveryDetails.trim().isEmpty()) {
            this.deliveryDetails = null;
        } else {
            String trimmedDetails = deliveryDetails.trim();
            if (trimmedDetails.length() > 500) {
                throw new IllegalArgumentException("Other delivery details must not exceed 500 characters.");
            }
            this.deliveryDetails = trimmedDetails;
        }
    }

    private String requireBounded(String value, int maxLength, String label) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " is required.");
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new IllegalArgumentException(label + " must not exceed " + maxLength + " characters.");
        }
        return trimmed;
    }

    public void deactivate() {
        this.active = false;
    }

    public void activate() {
        this.active = true;
    }

    public Integer getEstimatedId() {
        return estimatedId;
    }

    public CustomerChain getChain() {
        return chain;
    }

    public String getGroupName() {
        return groupName;
    }

    public String getBrandName() {
        return brandName;
    }

    public String getZoneName() {
        return zoneName;
    }

    public String getService() {
        return service;
    }

    public Integer getQty() {
        return qty;
    }

    public BigDecimal getCostPerUnit() {
        return costPerUnit;
    }

    public BigDecimal getTotalCost() {
        return totalCost;
    }

    public LocalDate getDeliveryDate() {
        return deliveryDate;
    }

    public String getDeliveryDetails() {
        return deliveryDetails;
    }

    public boolean isActive() {
        return active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
