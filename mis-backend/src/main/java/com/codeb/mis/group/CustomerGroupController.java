package com.codeb.mis.group;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/groups")
public class CustomerGroupController {

    private final CustomerGroupService service;

    public CustomerGroupController(CustomerGroupService service) {
        this.service = service;
    }

    @GetMapping
    public List<CustomerGroupResponse> listGroups() {
        return service.listGroups();
    }

    @GetMapping("/{groupId}")
    public CustomerGroupResponse getGroup(@PathVariable Long groupId) {
        return service.getGroup(groupId);
    }

    @PostMapping
    public ResponseEntity<CustomerGroupResponse> createGroup(
            @Valid @RequestBody CustomerGroupRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createGroup(request));
    }

    @PutMapping("/{groupId}")
    public CustomerGroupResponse updateGroup(
            @PathVariable Long groupId,
            @Valid @RequestBody CustomerGroupRequest request) {
        return service.updateGroup(groupId, request);
    }

    @PatchMapping("/{groupId}/deactivate")
    public CustomerGroupResponse deactivateGroup(@PathVariable Long groupId) {
        return service.deactivateGroup(groupId);
    }
}
