package com.codeb.mis.brand;

import java.time.LocalDateTime;

public record BrandResponse(
        Integer brandId,
        String brandName,
        Integer chainId,
        String companyName,
        boolean companyActive,
        Integer groupId,
        String groupName,
        boolean groupActive,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static BrandResponse from(Brand brand) {
        return new BrandResponse(
                brand.getBrandId(),
                brand.getBrandName(),
                brand.getChain().getChainId(),
                brand.getChain().getCompanyName(),
                brand.getChain().isActive(),
                brand.getChain().getGroup().getGroupId(),
                brand.getChain().getGroup().getGroupName(),
                brand.getChain().getGroup().isActive(),
                brand.isActive(),
                brand.getCreatedAt(),
                brand.getUpdatedAt());
    }
}
