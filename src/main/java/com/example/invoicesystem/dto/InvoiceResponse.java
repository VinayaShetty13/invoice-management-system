package com.example.invoicesystem.dto;

import com.example.invoicesystem.domain.Invoice;
import com.example.invoicesystem.domain.InvoiceStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public record InvoiceResponse(
        String id,
        BigDecimal amount,
        BigDecimal paidAmount,
        LocalDate dueDate,
        InvoiceStatus status
) {
    public static InvoiceResponse from(Invoice invoice) {
        return new InvoiceResponse(
                invoice.getId(),
                invoice.getAmount(),
                invoice.getPaidAmount(),
                invoice.getDueDate(),
                invoice.getStatus()
        );
    }
}
