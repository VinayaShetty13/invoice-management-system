package com.example.invoicesystem.dto;

import java.time.Instant;
import java.util.List;

public record ApiError(
        Instant timestamp,
        String message,
        List<String> details
) {
    public ApiError(String message, List<String> details) {
        this(Instant.now(), message, details);
    }

    public static ApiError fromMessage(String message) {
        return new ApiError(message, List.of());
    }
}
