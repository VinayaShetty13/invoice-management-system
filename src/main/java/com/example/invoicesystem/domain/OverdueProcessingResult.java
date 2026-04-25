package com.example.invoicesystem.domain;

import java.util.Objects;

import static com.example.invoicesystem.constants.InvoiceConstants.NEW_INVOICE_REQUIRED_MESSAGE;

public record OverdueProcessingResult(Invoice newInvoice) {

    public OverdueProcessingResult {
        Objects.requireNonNull(newInvoice, NEW_INVOICE_REQUIRED_MESSAGE);
    }
}
