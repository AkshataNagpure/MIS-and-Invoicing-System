package com.codeb.mis.brand;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BrandRequest(
        @NotBlank(message = "Brand name is required.")
        @Size(max = 50, message = "Brand name must not exceed 50 characters.")
        String brandName,

        @NotNull(message = "Company selection is required.")
        Integer chainId
) {
    public BrandRequest {
        brandName = brandName == null ? null : brandName.trim();
    }
}
