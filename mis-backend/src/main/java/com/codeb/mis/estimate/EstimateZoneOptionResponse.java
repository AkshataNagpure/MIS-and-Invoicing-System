package com.codeb.mis.estimate;

import com.codeb.mis.zone.Zone;

public record EstimateZoneOptionResponse(
        Integer zoneId,
        String zoneName,
        Integer brandId,
        String brandName,
        Integer chainId,
        String companyName,
        Integer groupId,
        String groupName,
        boolean active
) {
    public static EstimateZoneOptionResponse from(Zone zone) {
        return new EstimateZoneOptionResponse(
                zone.getZoneId(),
                zone.getZoneName(),
                zone.getBrand().getBrandId(),
                zone.getBrand().getBrandName(),
                zone.getBrand().getChain().getChainId(),
                zone.getBrand().getChain().getCompanyName(),
                zone.getBrand().getChain().getGroup().getGroupId(),
                zone.getBrand().getChain().getGroup().getGroupName(),
                zone.isActive());
    }
}
