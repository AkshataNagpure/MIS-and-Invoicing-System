package com.codeb.mis.brand;

import com.codeb.mis.chain.CustomerChain;

public record BrandCompanyOptionResponse(
        Integer chainId,
        String companyName,
        Integer groupId,
        String groupName,
        boolean active
) {
    public static BrandCompanyOptionResponse from(CustomerChain chain) {
        return new BrandCompanyOptionResponse(
                chain.getChainId(),
                chain.getCompanyName(),
                chain.getGroup().getGroupId(),
                chain.getGroup().getGroupName(),
                chain.isActive());
    }
}
