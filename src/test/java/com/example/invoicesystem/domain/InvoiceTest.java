package com.example.invoicesystem.domain;

import com.example.invoicesystem.exception.DomainException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InvoiceTest {

    @Test
    void payInvoiceMarksPaidWhenFullySettled() {
        Invoice invoice = Invoice.create(BigDecimal.valueOf(199.99), LocalDate.now().plusDays(5));

        invoice.pay(BigDecimal.valueOf(199.99));

        assertThat(invoice.getPaidAmount()).isEqualByComparingTo(BigDecimal.valueOf(199.99));
        assertThat(invoice.getStatus()).isEqualTo(InvoiceStatus.PAID);
    }

    @Test
    void payInvoicePreventsOverpayment() {
        Invoice invoice = Invoice.create(BigDecimal.valueOf(100), LocalDate.now().plusDays(3));
        invoice.pay(BigDecimal.valueOf(40));

        assertThrows(DomainException.class, () -> invoice.pay(BigDecimal.valueOf(70)));
        assertThat(invoice.getStatus()).isEqualTo(InvoiceStatus.PENDING);
    }

    @Test
    void payInvoiceRejectsWhenAlreadyPaid() {
        Invoice invoice = Invoice.create(BigDecimal.valueOf(50), LocalDate.now().plusDays(2));
        invoice.pay(BigDecimal.valueOf(50));

        assertThrows(DomainException.class, () -> invoice.pay(BigDecimal.ONE));
    }

    @Test
    void processOverduePartiallyPaidInvoice() {
        LocalDate today = LocalDate.now();
        Invoice invoice = Invoice.create(BigDecimal.valueOf(200), today.minusDays(15));
        invoice.pay(BigDecimal.valueOf(50));

        OverdueProcessingResult result = invoice.processOverdue(BigDecimal.valueOf(10.5), 10, today);

        assertThat(invoice.getStatus()).isEqualTo(InvoiceStatus.PAID);
        assertThat(result.newInvoice().getAmount()).isEqualByComparingTo(BigDecimal.valueOf(160.5));
        assertThat(result.newInvoice().getPaidAmount()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(result.newInvoice().getDueDate()).isEqualTo(today.plusDays(10));
        assertThat(result.newInvoice().getStatus()).isEqualTo(InvoiceStatus.PENDING);
    }

    @Test
    void processOverdueUnpaidInvoice() {
        LocalDate today = LocalDate.now();
        Invoice invoice = Invoice.create(BigDecimal.valueOf(200), today.minusDays(12));

        OverdueProcessingResult result = invoice.processOverdue(BigDecimal.TEN, 10, today);

        assertThat(invoice.getStatus()).isEqualTo(InvoiceStatus.VOID);
        assertThat(result.newInvoice().getAmount()).isEqualByComparingTo(BigDecimal.valueOf(210));
        assertThat(result.newInvoice().getDueDate()).isEqualTo(today.plusDays(10));
        assertThat(result.newInvoice().getStatus()).isEqualTo(InvoiceStatus.PENDING);
    }

    @Test
    void processOverdueThrowsWhenInvoiceNotOverdue() {
        LocalDate today = LocalDate.now();
        Invoice invoice = Invoice.create(BigDecimal.valueOf(200), today.plusDays(5));

        assertThrows(DomainException.class, () -> invoice.processOverdue(BigDecimal.ONE, 5, today));
        assertThat(invoice.getStatus()).isEqualTo(InvoiceStatus.PENDING);
    }

    @Test
    void processOverdueRejectsNegativeLateFee() {
        LocalDate today = LocalDate.now();
        Invoice invoice = Invoice.create(BigDecimal.valueOf(200), today.minusDays(8));

        assertThrows(DomainException.class, () -> invoice.processOverdue(BigDecimal.valueOf(-5), 3, today));
    }
}
