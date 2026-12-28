package com.codeb.mis.brand;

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

import com.codeb.mis.chain.ChainGroupOptionResponse;
import com.codeb.mis.exception.ApiErrorResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/brands")
public class BrandController {

    private final BrandService service;

    public BrandController(BrandService service) {
        this.service = service;
    }

    @GetMapping
    public List<BrandResponse> listBrands(
            @RequestParam(required = false) Integer chainId,
            @RequestParam(required = false) Integer groupId) {
        return service.listBrands(chainId, groupId);
    }

    @GetMapping("/summary")
    public BrandSummaryResponse getSummary() {
        return service.getSummary();
    }

    @GetMapping("/companies")
    public List<BrandCompanyOptionResponse> listCompanyOptions(
            @RequestParam(defaultValue = "false") boolean activeOnly) {
        return service.listCompanyOptions(activeOnly);
    }

    @GetMapping("/groups")
    public List<ChainGroupOptionResponse> listGroupOptions(
            @RequestParam(defaultValue = "false") boolean activeOnly) {
        return service.listGroupOptions(activeOnly);
    }

    @GetMapping("/{brandId}")
    public BrandResponse getBrand(@PathVariable Integer brandId) {
        return service.getBrand(brandId);
    }

    @PostMapping
    public ResponseEntity<BrandResponse> createBrand(
            @Valid @RequestBody BrandRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createBrand(request));
    }

    @PutMapping("/{brandId}")
    public BrandResponse updateBrand(
            @PathVariable Integer brandId,
            @Valid @RequestBody BrandRequest request) {
        return service.updateBrand(brandId, request);
    }

    @PatchMapping("/{brandId}/deactivate")
    public BrandResponse deactivateBrand(@PathVariable Integer brandId) {
        return service.deactivateBrand(brandId);
    }

    @PatchMapping("/{brandId}/activate")
    public BrandResponse activateBrand(@PathVariable Integer brandId) {
        return service.activateBrand(brandId);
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
