package com.banco.banco_api.cuenta.controller.dto;

import com.banco.banco_api.cuenta.entity.TipoCuenta;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CuentaRequest(
        @NotBlank @Size(max = 20) String numeroCuenta,
        @NotNull TipoCuenta tipoCuenta,
        @NotNull @DecimalMin(value = "0.00") BigDecimal saldoInicial,
        @NotNull Boolean estado,
        @NotNull Integer clienteId
) {}

