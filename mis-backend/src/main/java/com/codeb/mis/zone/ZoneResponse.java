package com.codeb.mis.zone;

import java.time.LocalDateTime;

public record ZoneResponse(
        Integer zoneId,
        String zoneName,
        Integer brandId,
        String brandName,
        boolean brandActive,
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
    public static ZoneResponse from(Zone zone) {
        return new ZoneResponse(
                zone.getZoneId(),
                zone.getZoneName(),
                zone.getBrand().getBrandId(),
                zone.getBrand().getBrandName(),
                zone.getBrand().isActive(),
                zone.getBrand().getChain().getChainId(),
                zone.getBrand().getChain().getCompanyName(),
                zone.getBrand().getChain().isActive(),
                zone.getBrand().getChain().getGroup().getGroupId(),
                zone.getBrand().getChain().getGroup().getGroupName(),
                zone.getBrand().getChain().getGroup().isActive(),
                zone.isActive(),
                zone.getCreatedAt(),
                zone.getUpdatedAt());
    }
}
