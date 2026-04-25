package com.example.invoicesystem.domain;

import com.example.invoicesystem.exception.DomainException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

import static com.example.invoicesystem.constants.InvoiceConstants.FIELD_AMOUNT;
import static com.example.invoicesystem.constants.InvoiceConstants.FIELD_DUE_DATE;
import static com.example.invoicesystem.constants.InvoiceConstants.FIELD_ID;
import static com.example.invoicesystem.constants.InvoiceConstants.FIELD_LATE_FEE;
import static com.example.invoicesystem.constants.InvoiceConstants.FIELD_PAID_AMOUNT;
import static com.example.invoicesystem.constants.InvoiceConstants.FIELD_PAYMENT_AMOUNT;
import static com.example.invoicesystem.constants.InvoiceConstants.FIELD_STATUS;
import static com.example.invoicesystem.constants.InvoiceConstants.FIELD_TODAY;
import static com.example.invoicesystem.constants.InvoiceConstants.INVOICE_NOT_OVERDUE_MESSAGE;
import static com.example.invoicesystem.constants.InvoiceConstants.MUST_BE_GREATER_THAN_ZERO_SUFFIX;
import static com.example.invoicesystem.constants.InvoiceConstants.MUST_BE_ZERO_OR_GREATER_SUFFIX;
import static com.example.invoicesystem.constants.InvoiceConstants.MUST_NOT_BE_EMPTY_SUFFIX;
import static com.example.invoicesystem.constants.InvoiceConstants.MUST_NOT_BE_NULL_SUFFIX;
import static com.example.invoicesystem.constants.InvoiceConstants.ONLY_PENDING_MESSAGE;
import static com.example.invoicesystem.constants.InvoiceConstants.OVERDUE_DAYS_GREATER_THAN_ZERO_MESSAGE;
import static com.example.invoicesystem.constants.InvoiceConstants.OVERDUE_DAYS_NEGATIVE_MESSAGE;
import static com.example.invoicesystem.constants.InvoiceConstants.PAID_AMOUNT_EXCEEDS_MESSAGE;
import static com.example.invoicesystem.constants.InvoiceConstants.PAYMENT_EXCEEDS_MESSAGE;

public class Invoice {

    private final String id;
    private final BigDecimal amount;
    private BigDecimal paidAmount;
    private final LocalDate dueDate;
    private InvoiceStatus status;

    private Invoice(String id, BigDecimal amount, BigDecimal paidAmount, LocalDate dueDate, InvoiceStatus status) {
        this.id = requireText(id, FIELD_ID);
        this.amount = requirePositive(amount, FIELD_AMOUNT);
        this.paidAmount = requireNonNegative(paidAmount, FIELD_PAID_AMOUNT);
        if (this.paidAmount.compareTo(this.amount) > 0) {
            throw new DomainException(PAID_AMOUNT_EXCEEDS_MESSAGE);
        }
        this.dueDate = Objects.requireNonNull(dueDate, FIELD_DUE_DATE + MUST_NOT_BE_NULL_SUFFIX);
        this.status = Objects.requireNonNull(status, FIELD_STATUS + MUST_NOT_BE_NULL_SUFFIX);
    }

    public static Invoice create(BigDecimal amount, LocalDate dueDate) {
        return new Invoice(UUID.randomUUID().toString(), requirePositive(amount, FIELD_AMOUNT), BigDecimal.ZERO, dueDate, InvoiceStatus.PENDING);
    }

    public void pay(BigDecimal paymentAmount) {
        ensurePending();
        BigDecimal value = requirePositive(paymentAmount, FIELD_PAYMENT_AMOUNT);
        BigDecimal newPaidAmount = paidAmount.add(value);
        if (newPaidAmount.compareTo(amount) > 0) {
            throw new DomainException(PAYMENT_EXCEEDS_MESSAGE);
        }
        paidAmount = newPaidAmount;
        if (paidAmount.compareTo(amount) >= 0) {
            status = InvoiceStatus.PAID;
        }
    }

    public OverdueProcessingResult processOverdue(BigDecimal lateFee, int overdueDays, LocalDate today) {
        ensurePending();
        if (overdueDays <= 0) {
            throw new DomainException(OVERDUE_DAYS_GREATER_THAN_ZERO_MESSAGE);
        }
        Objects.requireNonNull(today, FIELD_TODAY + MUST_NOT_BE_NULL_SUFFIX);
        BigDecimal validatedLateFee = requireNonNegative(lateFee, FIELD_LATE_FEE);
        if (!isOverdue(today, overdueDays)) {
            throw new DomainException(INVOICE_NOT_OVERDUE_MESSAGE);
        }

        Invoice newInvoice;
        LocalDate newDueDate = today.plusDays(overdueDays);
        if (paidAmount.compareTo(BigDecimal.ZERO) > 0) {
            status = InvoiceStatus.PAID;
            BigDecimal remaining = amount.subtract(paidAmount);
            BigDecimal newAmount = remaining.add(validatedLateFee);
            newInvoice = new Invoice(UUID.randomUUID().toString(), newAmount, BigDecimal.ZERO, newDueDate, InvoiceStatus.PENDING);
        } else {
            status = InvoiceStatus.VOID;
            BigDecimal newAmount = amount.add(validatedLateFee);
            newInvoice = new Invoice(UUID.randomUUID().toString(), newAmount, BigDecimal.ZERO, newDueDate, InvoiceStatus.PENDING);
        }

        return new OverdueProcessingResult(newInvoice);
    }

    public boolean isOverdue(LocalDate today, int overdueDays) {
        if (overdueDays < 0) {
            throw new DomainException(OVERDUE_DAYS_NEGATIVE_MESSAGE);
        }
        Objects.requireNonNull(today, FIELD_TODAY + MUST_NOT_BE_NULL_SUFFIX);
        return status == InvoiceStatus.PENDING && dueDate.plusDays(overdueDays).isBefore(today);
    }

    public BigDecimal getRemainingBalance() {
        return amount.subtract(paidAmount);
    }

    public String getId() {
        return id;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getPaidAmount() {
        return paidAmount;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public InvoiceStatus getStatus() {
        return status;
    }

    private void ensurePending() {
        if (status != InvoiceStatus.PENDING) {
            throw new DomainException(ONLY_PENDING_MESSAGE);
        }
    }

    private static BigDecimal requirePositive(BigDecimal value, String fieldName) {
        if (value == null || value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new DomainException(fieldName + MUST_BE_GREATER_THAN_ZERO_SUFFIX);
        }
        return value;
    }

    private static BigDecimal requireNonNegative(BigDecimal value, String fieldName) {
        if (value == null || value.compareTo(BigDecimal.ZERO) < 0) {
            throw new DomainException(fieldName + MUST_BE_ZERO_OR_GREATER_SUFFIX);
        }
        return value;
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new DomainException(fieldName + MUST_NOT_BE_EMPTY_SUFFIX);
        }
        return value;
    }
}
