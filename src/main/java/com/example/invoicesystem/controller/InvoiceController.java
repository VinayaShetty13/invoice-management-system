package com.example.invoicesystem.controller;

import com.example.invoicesystem.dto.CreateInvoiceRequest;
import com.example.invoicesystem.dto.IdResponse;
import com.example.invoicesystem.dto.InvoiceResponse;
import com.example.invoicesystem.dto.PaymentRequest;
import com.example.invoicesystem.dto.ProcessOverdueRequest;
import com.example.invoicesystem.dto.ProcessOverdueResponse;
import com.example.invoicesystem.service.InvoiceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static com.example.invoicesystem.constants.InvoiceConstants.INVOICES_PATH;
import static com.example.invoicesystem.constants.InvoiceConstants.PAYMENTS_PATH;
import static com.example.invoicesystem.constants.InvoiceConstants.PROCESS_OVERDUE_PATH;

@RestController
@RequestMapping(INVOICES_PATH)
public class InvoiceController {

    private final InvoiceService invoiceService;

    public InvoiceController(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @PostMapping
    public ResponseEntity<IdResponse> createInvoice(@Valid @RequestBody CreateInvoiceRequest request) {
        IdResponse response = invoiceService.createInvoice(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public List<InvoiceResponse> getAllInvoices() {
        return invoiceService.getAllInvoices();
    }

    @PostMapping(PAYMENTS_PATH)
    public InvoiceResponse payInvoice(@PathVariable String id, @Valid @RequestBody PaymentRequest request) {
        return invoiceService.payInvoice(id, request);
    }

    @PostMapping(PROCESS_OVERDUE_PATH)
    public ProcessOverdueResponse processOverdue(@Valid @RequestBody ProcessOverdueRequest request) {
        return invoiceService.processOverdue(request);
    }
}
