package com.example.invoicesystem.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

import static com.example.invoicesystem.constants.InvoiceConstants.MIN_LATE_FEE_VALUE;

public record ProcessOverdueRequest(
        @NotNull @DecimalMin(value = MIN_LATE_FEE_VALUE, inclusive = true) BigDecimal lateFee,
        @Positive int overdueDays
) {
}
