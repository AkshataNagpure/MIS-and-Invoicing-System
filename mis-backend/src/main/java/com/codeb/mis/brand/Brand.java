package com.codeb.mis.brand;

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
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Persistence entity mapped to the {@code brands} table.
 * Each brand belongs to one {@link CustomerChain}; company and group details
 * are resolved via the existing {@code chains -> groups} relationships.
 */
@Entity
@Table(name = "brands", uniqueConstraints = {
        @UniqueConstraint(
                name = "uk_brands_chain_brand_name",
                columnNames = { "chain_id", "brand_name" })
})
public class Brand {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "brand_id")
    private Integer brandId;

    @NotBlank
    @Size(max = 50)
    @Column(name = "brand_name", nullable = false, length = 50)
    private String brandName;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "chain_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_brands_chain_id"))
    private CustomerChain chain;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected Brand() {
    }

    public Brand(String brandName, CustomerChain chain) {
        updateDetails(brandName, chain);
        this.active = true;
    }

    public Integer getBrandId() {
        return brandId;
    }

    public String getBrandName() {
        return brandName;
    }

    public CustomerChain getChain() {
        return chain;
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

    public void updateDetails(String brandName, CustomerChain chain) {
        if (brandName == null || brandName.trim().isEmpty()) {
            throw new IllegalArgumentException("Brand name is required.");
        }
        String trimmed = brandName.trim();
        if (trimmed.length() > 50) {
            throw new IllegalArgumentException("Brand name must not exceed 50 characters.");
        }
        if (chain == null) {
            throw new IllegalArgumentException("Company selection is required.");
        }
        this.brandName = trimmed;
        this.chain = chain;
    }

    public void deactivate() {
        this.active = false;
    }

    public void activate() {
        this.active = true;
    }
}
