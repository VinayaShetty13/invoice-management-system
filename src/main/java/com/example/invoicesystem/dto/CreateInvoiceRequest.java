package com.example.invoicesystem.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateInvoiceRequest(
        @NotNull @Positive BigDecimal amount,
        @NotNull LocalDate dueDate
) {
}
