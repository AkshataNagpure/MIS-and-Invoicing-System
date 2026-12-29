package com.codeb.mis.zone;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.codeb.mis.brand.Brand;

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
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Persistence entity mapped to the {@code zones} table.
 * Each zone belongs to exactly one {@link Brand}; chain and group details
 * are resolved through {@code zones -> brands -> chains -> groups}.
 */
@Entity
@Table(
        name = "zones",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_zones_brand_zone_name",
                        columnNames = { "brand_id", "zone_name" })
        },
        indexes = {
                @Index(name = "idx_zones_brand_id", columnList = "brand_id"),
                @Index(name = "idx_zones_is_active", columnList = "is_active")
        })
public class Zone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "zone_id")
    private Integer zoneId;

    @NotBlank
    @Size(max = 50)
    @Column(name = "zone_name", nullable = false, length = 50)
    private String zoneName;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "brand_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_zones_brand_id"))
    private Brand brand;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected Zone() {
    }

    public Zone(String zoneName, Brand brand) {
        updateDetails(zoneName, brand);
        this.active = true;
    }

    public Integer getZoneId() {
        return zoneId;
    }

    public String getZoneName() {
        return zoneName;
    }

    public Brand getBrand() {
        return brand;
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

    public void updateDetails(String zoneName, Brand brand) {
        if (zoneName == null || zoneName.trim().isEmpty()) {
            throw new IllegalArgumentException("Zone name is required.");
        }
        String trimmed = zoneName.trim();
        if (trimmed.length() > 50) {
            throw new IllegalArgumentException("Zone name must not exceed 50 characters.");
        }
        if (brand == null) {
            throw new IllegalArgumentException("Brand selection is required.");
        }
        this.zoneName = trimmed;
        this.brand = brand;
    }

    public void deactivate() {
        this.active = false;
    }

    public void activate() {
        this.active = true;
    }
}
