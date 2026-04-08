package com.vijay.springai.model;

import jakarta.validation.constraints.NotBlank;

public record ChatRequest(
        @NotBlank(message = "message is required")
        String message,
        String sessionId
) {
}
