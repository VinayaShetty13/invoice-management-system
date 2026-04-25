package com.example.invoicesystem.service;

import com.example.invoicesystem.domain.Invoice;
import com.example.invoicesystem.domain.InvoiceStatus;
import com.example.invoicesystem.domain.OverdueProcessingResult;
import com.example.invoicesystem.dto.CreateInvoiceRequest;
import com.example.invoicesystem.dto.IdResponse;
import com.example.invoicesystem.dto.InvoiceResponse;
import com.example.invoicesystem.dto.PaymentRequest;
import com.example.invoicesystem.dto.ProcessOverdueRequest;
import com.example.invoicesystem.dto.ProcessOverdueResponse;
import com.example.invoicesystem.exception.NotFoundException;
import com.example.invoicesystem.repository.InvoiceRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static com.example.invoicesystem.constants.InvoiceConstants.INVOICE_NOT_FOUND_MESSAGE;

@Service
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;

    public InvoiceService(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    public IdResponse createInvoice(CreateInvoiceRequest request) {
        Invoice invoice = Invoice.create(request.amount(), request.dueDate());
        invoiceRepository.save(invoice);
        return new IdResponse(invoice.getId());
    }

    public List<InvoiceResponse> getAllInvoices() {
        return invoiceRepository.findAll()
                .stream()
                .map(InvoiceResponse::from)
                .toList();
    }

    public InvoiceResponse payInvoice(String id, PaymentRequest request) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(INVOICE_NOT_FOUND_MESSAGE + id));
        invoice.pay(request.amount());
        invoiceRepository.save(invoice);
        return InvoiceResponse.from(invoice);
    }

    public ProcessOverdueResponse processOverdue(ProcessOverdueRequest request) {
        LocalDate today = LocalDate.now();
        List<InvoiceResponse> newInvoices = new ArrayList<>();
        int processed = 0;

        for (Invoice invoice : invoiceRepository.findAll()) {
            if (invoice.getStatus() != InvoiceStatus.PENDING) {
                continue;
            }
            if (!invoice.isOverdue(today, request.overdueDays())) {
                continue;
            }
            OverdueProcessingResult result = invoice.processOverdue(request.lateFee(), request.overdueDays(), today);
            invoiceRepository.save(invoice);
            invoiceRepository.save(result.newInvoice());
            newInvoices.add(InvoiceResponse.from(result.newInvoice()));
            processed++;
        }

        return new ProcessOverdueResponse(processed, newInvoices);
    }
}
