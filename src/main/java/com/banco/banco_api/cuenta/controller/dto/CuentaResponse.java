package com.banco.banco_api.cuenta.controller.dto;

import com.banco.banco_api.cuenta.entity.TipoCuenta;

import java.math.BigDecimal;

public record CuentaResponse(
        String numeroCuenta,
        TipoCuenta tipoCuenta,
        BigDecimal saldoInicial,
        Boolean estado,
        Integer clienteId
) {}

