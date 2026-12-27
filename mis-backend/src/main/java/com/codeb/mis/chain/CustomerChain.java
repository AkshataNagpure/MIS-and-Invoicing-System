package com.codeb.mis.chain;

import java.time.LocalDateTime;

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
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Minimal persistence entity establishing the foreign-key relationship from
 * future Chain Management records to {@link CustomerGroup} so that Group
 * deactivation validates real database references.
 */
@Entity
@Table(name = "customer_chains")
public class CustomerChain {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "chain_id")
    private Integer chainId;

    @NotBlank
    @Size(max = 255)
    @Column(name = "chain_name", nullable = false, length = 255)
    private String chainName;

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

    public CustomerChain(String chainName, CustomerGroup group) {
        if (chainName == null || chainName.trim().isEmpty()) {
            throw new IllegalArgumentException("Chain name is required.");
        }
        if (group == null) {
            throw new IllegalArgumentException("Customer group is required.");
        }
        this.chainName = chainName.trim();
        this.group = group;
        this.active = true;
    }

    public Integer getChainId() {
        return chainId;
    }

    public String getChainName() {
        return chainName;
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
}
