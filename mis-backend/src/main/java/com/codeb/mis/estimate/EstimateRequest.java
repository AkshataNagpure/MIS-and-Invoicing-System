package com.codeb.mis.estimate;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record EstimateRequest(
        @NotNull(message = "Group selection is required.")
        Integer groupId,

        @NotNull(message = "Chain selection is required.")
        Integer chainId,

        @NotNull(message = "Brand selection is required.")
        Integer brandId,

        @NotNull(message = "Zone selection is required.")
        Integer zoneId,

        @NotBlank(message = "Service provided is required.")
        @Size(max = 100, message = "Service provided must not exceed 100 characters.")
        String service,

        @NotNull(message = "Total quantity is required.")
        @Min(value = 1, message = "Total quantity must be at least 1.")
        Integer qty,

        @NotNull(message = "Cost per quantity is required.")
        @DecimalMin(value = "0.01", message = "Cost per quantity must be greater than zero.")
        @Digits(integer = 10, fraction = 2, message = "Cost per quantity must have at most 10 digits and 2 decimal places.")
        BigDecimal costPerUnit,

        @NotNull(message = "Expected delivery date is required.")
        LocalDate deliveryDate,

        @Size(max = 500, message = "Other delivery details must not exceed 500 characters.")
        String deliveryDetails
) {
    public EstimateRequest {
        service = service == null ? null : service.trim();
        deliveryDetails = deliveryDetails == null ? null : deliveryDetails.trim();
        if (deliveryDetails != null && deliveryDetails.isEmpty()) {
            deliveryDetails = null;
        }
    }
}
