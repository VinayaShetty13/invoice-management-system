package com.example.invoicesystem.constants;

public final class InvoiceConstants {

    private InvoiceConstants() {
    }

    // API paths
    public static final String INVOICES_PATH = "/invoices";
    public static final String PAYMENTS_PATH = "/{id}/payments";
    public static final String PROCESS_OVERDUE_PATH = "/process-overdue";

    // Domain field names
    public static final String FIELD_ID = "id";
    public static final String FIELD_AMOUNT = "amount";
    public static final String FIELD_PAID_AMOUNT = "paidAmount";
    public static final String FIELD_PAYMENT_AMOUNT = "payment amount";
    public static final String FIELD_LATE_FEE = "late fee";
    public static final String FIELD_STATUS = "status";
    public static final String FIELD_DUE_DATE = "dueDate";
    public static final String FIELD_TODAY = "today";

    // Domain validation suffixes
    public static final String MUST_NOT_BE_EMPTY_SUFFIX = " must not be empty";
    public static final String MUST_BE_GREATER_THAN_ZERO_SUFFIX = " must be greater than zero";
    public static final String MUST_BE_ZERO_OR_GREATER_SUFFIX = " must be zero or greater";
    public static final String MUST_NOT_BE_NULL_SUFFIX = " must not be null";

    // Domain error messages
    public static final String PAID_AMOUNT_EXCEEDS_MESSAGE = "Paid amount cannot exceed invoice amount";
    public static final String OVERDUE_DAYS_GREATER_THAN_ZERO_MESSAGE = "overdueDays must be greater than zero";
    public static final String INVOICE_NOT_OVERDUE_MESSAGE = "Invoice is not overdue";
    public static final String OVERDUE_DAYS_NEGATIVE_MESSAGE = "overdueDays cannot be negative";
    public static final String ONLY_PENDING_MESSAGE = "Only pending invoices can be modified";
    public static final String PAYMENT_EXCEEDS_MESSAGE = "Payment exceeds remaining balance";
    public static final String NEW_INVOICE_REQUIRED_MESSAGE = "newInvoice must not be null";

    // Service messages
    public static final String INVOICE_NOT_FOUND_MESSAGE = "Invoice not found: ";

    // Exception messages
    public static final String VALIDATION_FAILED_MESSAGE = "Validation failed";
    public static final String MALFORMED_REQUEST_MESSAGE = "Malformed request body";
    public static final String UNEXPECTED_ERROR_MESSAGE = "Unexpected error";
    public static final String FIELD_ERROR_SEPARATOR = ": ";

    // Validation values
    public static final String MIN_LATE_FEE_VALUE = "0.0";
}
