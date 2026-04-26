package com.banco.banco_api.cuenta.controller.dto;

import com.banco.banco_api.cuenta.entity.TipoCuenta;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CuentaPatchRequest(
        @Size(max = 20) String numeroCuenta,
        TipoCuenta tipoCuenta,
        @DecimalMin(value = "0.00") BigDecimal saldoInicial,
        Boolean estado,
        Integer clienteId
) {}
