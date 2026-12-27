package com.codeb.mis.group;

import java.time.LocalDateTime;

public record CustomerGroupResponse(
        Integer groupId,
        String groupName,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static CustomerGroupResponse from(CustomerGroup group) {
        return new CustomerGroupResponse(
                group.getGroupId(),
                group.getGroupName(),
                group.isActive(),
                group.getCreatedAt(),
                group.getUpdatedAt());
    }
}
