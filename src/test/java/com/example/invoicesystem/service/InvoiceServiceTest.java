package com.example.invoicesystem.service;

import com.example.invoicesystem.domain.Invoice;
import com.example.invoicesystem.domain.InvoiceStatus;
import com.example.invoicesystem.dto.CreateInvoiceRequest;
import com.example.invoicesystem.dto.IdResponse;
import com.example.invoicesystem.dto.InvoiceResponse;
import com.example.invoicesystem.dto.PaymentRequest;
import com.example.invoicesystem.dto.ProcessOverdueRequest;
import com.example.invoicesystem.dto.ProcessOverdueResponse;
import com.example.invoicesystem.exception.NotFoundException;
import com.example.invoicesystem.repository.InMemoryInvoiceRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InvoiceServiceTest {

    private final InMemoryInvoiceRepository repository = new InMemoryInvoiceRepository();
    private final InvoiceService service = new InvoiceService(repository);

    @Test
    void createInvoicePersistsAndReturnsId() {
        LocalDate dueDate = LocalDate.now().plusDays(3);
        CreateInvoiceRequest request = new CreateInvoiceRequest(BigDecimal.valueOf(150), dueDate);

        IdResponse response = service.createInvoice(request);

        assertThat(response.id()).isNotNull();
        List<Invoice> stored = repository.findAll();
        assertThat(stored).hasSize(1);
        Invoice invoice = stored.get(0);
        assertThat(invoice.getId()).isEqualTo(response.id());
        assertThat(invoice.getAmount()).isEqualByComparingTo(request.amount());
        assertThat(invoice.getDueDate()).isEqualTo(dueDate);
        assertThat(invoice.getStatus()).isEqualTo(InvoiceStatus.PENDING);
    }

    @Test
    void payInvoiceMarksAsPaid() {
        String id = createInvoice(BigDecimal.valueOf(200), LocalDate.now().plusDays(5));
        PaymentRequest payment = new PaymentRequest(BigDecimal.valueOf(200));

        InvoiceResponse response = service.payInvoice(id, payment);

        assertThat(response.status()).isEqualTo(InvoiceStatus.PAID);
        Invoice stored = repository.findById(id).orElseThrow();
        assertThat(stored.getPaidAmount()).isEqualByComparingTo(BigDecimal.valueOf(200));
        assertThat(stored.getStatus()).isEqualTo(InvoiceStatus.PAID);
    }

    @Test
    void payInvoiceThrowsWhenNotFound() {
        PaymentRequest payment = new PaymentRequest(BigDecimal.ONE);
        assertThrows(NotFoundException.class, () -> service.payInvoice(UUID.randomUUID().toString(), payment));
    }

    @Test
    void processOverdueCreatesReplacementInvoice() {
        LocalDate today = LocalDate.now();
        String originalId = createInvoice(BigDecimal.valueOf(100), today.minusDays(7));
        ProcessOverdueRequest request = new ProcessOverdueRequest(BigDecimal.TEN, 5);

        ProcessOverdueResponse response = service.processOverdue(request);

        assertThat(response.processed()).isEqualTo(1);
        assertThat(response.newInvoices()).hasSize(1);
        InvoiceResponse newInvoice = response.newInvoices().get(0);
        assertThat(newInvoice.amount()).isEqualByComparingTo(BigDecimal.valueOf(110));
        assertThat(newInvoice.status()).isEqualTo(InvoiceStatus.PENDING);
        assertThat(newInvoice.dueDate()).isEqualTo(today.plusDays(5));

        Invoice original = repository.findById(originalId).orElseThrow();
        assertThat(original.getStatus()).isEqualTo(InvoiceStatus.VOID);
    }

    private String createInvoice(BigDecimal amount, LocalDate dueDate) {
        CreateInvoiceRequest request = new CreateInvoiceRequest(amount, dueDate);
        IdResponse response = service.createInvoice(request);
        return response.id();
    }
}
