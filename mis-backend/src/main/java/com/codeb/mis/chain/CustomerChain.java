package com.codeb.mis.chain;

import java.time.LocalDateTime;
import java.util.Locale;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.codeb.mis.group.CustomerGroup;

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
 * Persistence entity mapped to the existing {@code customer_chains} table.
 * Each chain/company belongs to one {@link CustomerGroup} and carries a unique GSTN number.
 */
@Entity
@Table(name = "customer_chains", uniqueConstraints = {
        @UniqueConstraint(name = "uk_customer_chains_gstn_no", columnNames = "gstn_no")
})
public class CustomerChain {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "chain_id")
    private Integer chainId;

    @NotBlank
    @Size(max = 255)
    @Column(name = "company_name", nullable = false, length = 255)
    private String companyName;

    @NotBlank
    @Size(max = 15)
    @Column(name = "gstn_no", nullable = false, length = 15)
    private String gstnNo;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "group_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_customer_chains_group_id"))
    private CustomerGroup group;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected CustomerChain() {
    }

    public CustomerChain(String companyName, String gstnNo, CustomerGroup group) {
        updateDetails(companyName, gstnNo, group);
        this.active = true;
    }

    public Integer getChainId() {
        return chainId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public String getGstnNo() {
        return gstnNo;
    }

    public CustomerGroup getGroup() {
        return group;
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

    public void updateDetails(String companyName, String gstnNo, CustomerGroup group) {
        if (companyName == null || companyName.trim().isEmpty()) {
            throw new IllegalArgumentException("Company name is required.");
        }
        if (gstnNo == null || gstnNo.trim().isEmpty()) {
            throw new IllegalArgumentException("GSTN number is required.");
        }
        if (group == null) {
            throw new IllegalArgumentException("Customer group is required.");
        }
        this.companyName = companyName.trim();
        this.gstnNo = gstnNo.trim().toUpperCase(Locale.ROOT);
        this.group = group;
    }

    public void deactivate() {
        this.active = false;
    }

    public void activate() {
        this.active = true;
    }
}
