package com.codeb.mis.zone;

import com.codeb.mis.brand.Brand;

public record ZoneBrandOptionResponse(
        Integer brandId,
        String brandName,
        Integer chainId,
        String companyName,
        Integer groupId,
        String groupName,
        boolean active
) {
    public static ZoneBrandOptionResponse from(Brand brand) {
        return new ZoneBrandOptionResponse(
                brand.getBrandId(),
                brand.getBrandName(),
                brand.getChain().getChainId(),
                brand.getChain().getCompanyName(),
                brand.getChain().getGroup().getGroupId(),
                brand.getChain().getGroup().getGroupName(),
                brand.isActive());
    }
}
