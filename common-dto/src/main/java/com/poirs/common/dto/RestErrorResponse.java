package com.poirs.common.dto;

import java.time.LocalDateTime;

public record RestErrorResponse(
        LocalDateTime timestamp,
        int status,
        String message,
        String path) {
}
