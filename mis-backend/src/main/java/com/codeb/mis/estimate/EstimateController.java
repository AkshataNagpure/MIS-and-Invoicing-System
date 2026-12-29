package com.codeb.mis.estimate;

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

import com.codeb.mis.brand.BrandCompanyOptionResponse;
import com.codeb.mis.chain.ChainGroupOptionResponse;
import com.codeb.mis.exception.ApiErrorResponse;
import com.codeb.mis.zone.ZoneBrandOptionResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/estimates")
public class EstimateController {

    private final EstimateService service;

    public EstimateController(EstimateService service) {
        this.service = service;
    }

    @GetMapping
    public List<EstimateResponse> listEstimates(
            @RequestParam(required = false) Integer groupId,
            @RequestParam(required = false) String brandName,
            @RequestParam(required = false) String status) {
        return service.listEstimates(groupId, brandName, status);
    }

    @GetMapping("/summary")
    public EstimateSummaryResponse getSummary() {
        return service.getSummary();
    }

    @GetMapping("/groups")
    public List<ChainGroupOptionResponse> listGroupOptions(
            @RequestParam(defaultValue = "false") boolean activeOnly) {
        return service.listGroupOptions(activeOnly);
    }

    @GetMapping("/chains")
    public List<BrandCompanyOptionResponse> listChainOptions(
            @RequestParam(defaultValue = "false") boolean activeOnly) {
        return service.listChainOptions(activeOnly);
    }

    @GetMapping("/brands")
    public List<ZoneBrandOptionResponse> listBrandOptions(
            @RequestParam(defaultValue = "false") boolean activeOnly) {
        return service.listBrandOptions(activeOnly);
    }

    @GetMapping("/zones")
    public List<EstimateZoneOptionResponse> listZoneOptions(
            @RequestParam(defaultValue = "false") boolean activeOnly) {
        return service.listZoneOptions(activeOnly);
    }

    @GetMapping("/{estimatedId}")
    public EstimateResponse getEstimate(@PathVariable Integer estimatedId) {
        return service.getEstimate(estimatedId);
    }

    @PostMapping
    public ResponseEntity<EstimateResponse> createEstimate(
            @Valid @RequestBody EstimateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createEstimate(request));
    }

    @PutMapping("/{estimatedId}")
    public EstimateResponse updateEstimate(
            @PathVariable Integer estimatedId,
            @Valid @RequestBody EstimateRequest request) {
        return service.updateEstimate(estimatedId, request);
    }

    @PatchMapping("/{estimatedId}/deactivate")
    public EstimateResponse deactivateEstimate(@PathVariable Integer estimatedId) {
        return service.deactivateEstimate(estimatedId);
    }

    @PatchMapping("/{estimatedId}/activate")
    public EstimateResponse activateEstimate(@PathVariable Integer estimatedId) {
        return service.activateEstimate(estimatedId);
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
