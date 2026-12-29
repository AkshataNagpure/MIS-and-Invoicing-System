package com.codeb.mis.estimate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record EstimateResponse(
        Integer estimatedId,
        Integer groupId,
        String groupName,
        Integer chainId,
        String companyName,
        Integer brandId,
        String brandName,
        Integer zoneId,
        String zoneName,
        String service,
        Integer qty,
        BigDecimal costPerUnit,
        BigDecimal totalCost,
        LocalDate deliveryDate,
        String deliveryDetails,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static EstimateResponse from(Estimate estimate, Integer brandId, Integer zoneId) {
        return new EstimateResponse(
                estimate.getEstimatedId(),
                estimate.getChain().getGroup().getGroupId(),
                estimate.getGroupName(),
                estimate.getChain().getChainId(),
                estimate.getChain().getCompanyName(),
                brandId,
                estimate.getBrandName(),
                zoneId,
                estimate.getZoneName(),
                estimate.getService(),
                estimate.getQty(),
                estimate.getCostPerUnit(),
                estimate.getTotalCost(),
                estimate.getDeliveryDate(),
                estimate.getDeliveryDetails(),
                estimate.isActive(),
                estimate.getCreatedAt(),
                estimate.getUpdatedAt());
    }
}
