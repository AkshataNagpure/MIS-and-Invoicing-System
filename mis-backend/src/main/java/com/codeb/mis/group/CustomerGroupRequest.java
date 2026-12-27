package com.codeb.mis.group;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CustomerGroupRequest(
        @NotBlank(message = "Group name is required.")
        @Size(max = 255, message = "Group name must not exceed 255 characters.")
        String groupName
) {
}
