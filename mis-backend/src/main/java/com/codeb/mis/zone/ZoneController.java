package com.codeb.mis.zone;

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

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/zones")
public class ZoneController {

    private final ZoneService service;

    public ZoneController(ZoneService service) {
        this.service = service;
    }

    @GetMapping
    public List<ZoneResponse> listZones(
            @RequestParam(required = false) Integer groupId,
            @RequestParam(required = false) Integer chainId,
            @RequestParam(required = false) Integer brandId) {
        return service.listZones(groupId, chainId, brandId);
    }

    @GetMapping("/summary")
    public ZoneSummaryResponse getSummary() {
        return service.getSummary();
    }

    @GetMapping("/brands")
    public List<ZoneBrandOptionResponse> listBrandOptions(
            @RequestParam(defaultValue = "false") boolean activeOnly) {
        return service.listBrandOptions(activeOnly);
    }

    @GetMapping("/chains")
    public List<BrandCompanyOptionResponse> listChainOptions(
            @RequestParam(defaultValue = "false") boolean activeOnly) {
        return service.listChainOptions(activeOnly);
    }

    @GetMapping("/groups")
    public List<ChainGroupOptionResponse> listGroupOptions(
            @RequestParam(defaultValue = "false") boolean activeOnly) {
        return service.listGroupOptions(activeOnly);
    }

    @GetMapping("/{zoneId}")
    public ZoneResponse getZone(@PathVariable Integer zoneId) {
        return service.getZone(zoneId);
    }

    @PostMapping
    public ResponseEntity<ZoneResponse> createZone(
            @Valid @RequestBody ZoneRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createZone(request));
    }

    @PutMapping("/{zoneId}")
    public ZoneResponse updateZone(
            @PathVariable Integer zoneId,
            @Valid @RequestBody ZoneRequest request) {
        return service.updateZone(zoneId, request);
    }

    @PatchMapping("/{zoneId}/deactivate")
    public ZoneResponse deactivateZone(@PathVariable Integer zoneId) {
        return service.deactivateZone(zoneId);
    }

    @PatchMapping("/{zoneId}/activate")
    public ZoneResponse activateZone(@PathVariable Integer zoneId) {
        return service.activateZone(zoneId);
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
