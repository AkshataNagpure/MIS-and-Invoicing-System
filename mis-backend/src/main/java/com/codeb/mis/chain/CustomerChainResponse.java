package com.codeb.mis.chain;

import java.time.LocalDateTime;

public record CustomerChainResponse(
        Integer chainId,
        String companyName,
        String gstnNo,
        Integer groupId,
        String groupName,
        boolean groupActive,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static CustomerChainResponse from(CustomerChain chain) {
        return new CustomerChainResponse(
                chain.getChainId(),
                chain.getCompanyName(),
                chain.getGstnNo(),
                chain.getGroup().getGroupId(),
                chain.getGroup().getGroupName(),
                chain.getGroup().isActive(),
                chain.isActive(),
                chain.getCreatedAt(),
                chain.getUpdatedAt());
    }
}
