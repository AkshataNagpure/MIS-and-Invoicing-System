package com.codeb.mis.chain;

import java.util.Locale;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CustomerChainRequest(
        @NotBlank(message = "Company name is required.")
        @Size(max = 255, message = "Company name must not exceed 255 characters.")
        String companyName,

        @NotBlank(message = "GSTN number is required.")
        @Size(max = 15, message = "GSTN number must be 15 characters.")
        String gstnNo,

        @NotNull(message = "Group selection is required.")
        Integer groupId
) {
    public CustomerChainRequest {
        companyName = companyName == null ? null : companyName.trim();
        gstnNo = gstnNo == null ? null : gstnNo.trim().toUpperCase(Locale.ROOT);
    }
}
