package com.banco.banco_api.common.controller;

import java.time.Instant;
import java.util.List;

/**
 * Contrato estándar de error expuesto por la API.
 */
public record ApiError(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        List<FieldViolation> violations
) {
    public record FieldViolation(String field, String message) {}
}
