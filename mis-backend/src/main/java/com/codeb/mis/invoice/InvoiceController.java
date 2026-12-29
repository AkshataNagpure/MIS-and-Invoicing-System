package com.codeb.mis.invoice;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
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
@RequestMapping("/api/admin/invoices")
public class InvoiceController {

    private final InvoiceService service;

    public InvoiceController(InvoiceService service) {
        this.service = service;
    }

    @GetMapping
    public List<InvoiceResponse> listInvoices() {
        return service.listInvoices();
    }

    @GetMapping("/summary")
    public InvoiceSummaryResponse getSummary() {
        return service.getSummary();
    }

    @GetMapping("/search")
    public List<InvoiceResponse> searchInvoices(@RequestParam(required = false) String query) {
        return service.searchInvoices(query);
    }

    @GetMapping("/estimate/{estimatedId}")
    public InvoiceEstimateDetailsResponse getEstimateDetails(@PathVariable Integer estimatedId) {
        return service.getEstimateDetailsForInvoice(estimatedId);
    }

    @GetMapping("/{id}")
    public InvoiceResponse getInvoice(@PathVariable Integer id) {
        return service.getInvoice(id);
    }

    @PostMapping
    public ResponseEntity<InvoiceResponse> createInvoice(
            @Valid @RequestBody CreateInvoiceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createInvoice(request));
    }

    @PostMapping("/estimate/{estimatedId}/payments/{paymentId}/regenerate")
    public ResponseEntity<InvoiceResponse> regenerateInvoiceForPayment(
            @PathVariable Integer estimatedId,
            @PathVariable Integer paymentId,
            @Valid @RequestBody UpdateInvoiceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.regenerateInvoiceForPayment(estimatedId, paymentId, request));
    }

    @PutMapping("/{id}")
    public InvoiceResponse updateInvoice(
            @PathVariable Integer id,
            @Valid @RequestBody UpdateInvoiceRequest request) {
        return service.updateInvoiceEmail(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteInvoice(@PathVariable Integer id) {
        service.deleteInvoice(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> getInvoicePdf(
            @PathVariable Integer id,
            @RequestParam(defaultValue = "false") boolean inline) {
        InvoiceResponse invoice = service.getInvoice(id);
        byte[] pdfBytes = service.generateInvoicePdf(id);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        ContentDisposition disposition = (inline
                ? ContentDisposition.inline()
                : ContentDisposition.attachment())
                .filename("invoice-" + invoice.invoiceNo() + ".pdf")
                .build();
        headers.setContentDisposition(disposition);
        return ResponseEntity.ok().headers(headers).body(pdfBytes);
    }

    @PostMapping("/{id}/send-email")
    public InvoiceResponse resendInvoiceEmail(@PathVariable Integer id) {
        return service.resendInvoiceEmail(id);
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
