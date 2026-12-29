package com.codeb.mis.zone;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ZoneRequest(
        @NotBlank(message = "Zone name is required.")
        @Size(max = 50, message = "Zone name must not exceed 50 characters.")
        String zoneName,

        @NotNull(message = "Brand selection is required.")
        Integer brandId
) {
    public ZoneRequest {
        zoneName = zoneName == null ? null : zoneName.trim();
    }
}
