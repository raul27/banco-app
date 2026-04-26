package com.banco.banco_api.movimiento.controller.dto;

import com.banco.banco_api.movimiento.entity.TipoMovimiento;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MovimientoRequest(
        LocalDateTime fecha,
        TipoMovimiento tipoMovimiento,
        @NotNull @DecimalMin(value = "0.01") BigDecimal valor,
        @NotBlank @Size(max = 20) String numeroCuenta
) {}

