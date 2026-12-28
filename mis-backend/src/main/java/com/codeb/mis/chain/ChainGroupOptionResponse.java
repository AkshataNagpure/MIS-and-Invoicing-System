package com.codeb.mis.chain;

import com.codeb.mis.group.CustomerGroup;

public record ChainGroupOptionResponse(
        Integer groupId,
        String groupName,
        boolean active
) {
    public static ChainGroupOptionResponse from(CustomerGroup group) {
        return new ChainGroupOptionResponse(
                group.getGroupId(),
                group.getGroupName(),
                group.isActive());
    }
}
