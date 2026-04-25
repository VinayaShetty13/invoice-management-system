package com.example.invoicesystem.dto;

import java.util.List;

public record ProcessOverdueResponse(
        int processed,
        List<InvoiceResponse> newInvoices
) {
}
