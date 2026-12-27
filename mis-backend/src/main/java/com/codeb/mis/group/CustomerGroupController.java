package com.codeb.mis.group;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.codeb.mis.exception.ApiErrorResponse;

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
    public CustomerGroupResponse getGroup(@PathVariable Integer groupId) {
        return service.getGroup(groupId);
    }

    @PostMapping
    public ResponseEntity<CustomerGroupResponse> createGroup(
            @Valid @RequestBody CustomerGroupRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createGroup(request));
    }

    @PutMapping("/{groupId}")
    public CustomerGroupResponse updateGroup(
            @PathVariable Integer groupId,
            @Valid @RequestBody CustomerGroupRequest request) {
        return service.updateGroup(groupId, request);
    }

    @PatchMapping("/{groupId}/deactivate")
    public CustomerGroupResponse deactivateGroup(@PathVariable Integer groupId) {
        return service.deactivateGroup(groupId);
    }

    @PatchMapping("/{groupId}/activate")
    public CustomerGroupResponse activateGroup(@PathVariable Integer groupId) {
        return service.activateGroup(groupId);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidationError(
            MethodArgumentNotValidException exception) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors().forEach(error ->
                fieldErrors.putIfAbsent(
                        error.getField(),
                        error.getDefaultMessage() == null ? "Invalid value." : error.getDefaultMessage()));
        String message = fieldErrors.getOrDefault("groupName", "Validation failed.");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiErrorResponse(
                Instant.now(),
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                message,
                fieldErrors));
    }
}
