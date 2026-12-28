package com.codeb.mis.chain;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.codeb.mis.exception.ApiErrorResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/chains")
public class CustomerChainController {

    private final CustomerChainService service;

    public CustomerChainController(CustomerChainService service) {
        this.service = service;
    }

    @GetMapping
    public List<CustomerChainResponse> listChains(
            @RequestParam(required = false) Integer groupId) {
        return service.listChains(groupId);
    }

    @GetMapping("/summary")
    public ChainSummaryResponse getSummary() {
        return service.getSummary();
    }

    @GetMapping("/groups")
    public List<ChainGroupOptionResponse> listGroupOptions(
            @RequestParam(defaultValue = "false") boolean activeOnly) {
        return service.listGroupOptions(activeOnly);
    }

    @GetMapping("/{chainId}")
    public CustomerChainResponse getChain(@PathVariable Integer chainId) {
        return service.getChain(chainId);
    }

    @PostMapping
    public ResponseEntity<CustomerChainResponse> createChain(
            @Valid @RequestBody CustomerChainRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createChain(request));
    }

    @PutMapping("/{chainId}")
    public CustomerChainResponse updateChain(
            @PathVariable Integer chainId,
            @Valid @RequestBody CustomerChainRequest request) {
        return service.updateChain(chainId, request);
    }

    @PatchMapping("/{chainId}/deactivate")
    public CustomerChainResponse deactivateChain(@PathVariable Integer chainId) {
        return service.deactivateChain(chainId);
    }

    @PatchMapping("/{chainId}/activate")
    public CustomerChainResponse activateChain(@PathVariable Integer chainId) {
        return service.activateChain(chainId);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidationError(
            MethodArgumentNotValidException exception) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors().forEach(error ->
                fieldErrors.putIfAbsent(
                        error.getField(),
                        error.getDefaultMessage() == null ? "Invalid value." : error.getDefaultMessage()));
        String message = fieldErrors.values().stream().findFirst().orElse("Validation failed.");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiErrorResponse(
                Instant.now(),
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                message,
                fieldErrors));
    }
}
