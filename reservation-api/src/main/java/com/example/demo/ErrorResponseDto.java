package com.example.demo;

import java.sql.Time;
import java.time.LocalDateTime;

public record ErrorResponseDto(
        String message,
        String detailMessage,
        LocalDateTime errorTime
) {
}
