package com.banco.banco_api.reporte.controller.dto;

import com.banco.banco_api.cuenta.entity.TipoCuenta;

import java.math.BigDecimal;
import java.util.List;

public record ReporteCuentaItem(
        String numeroCuenta,
        TipoCuenta tipoCuenta,
        BigDecimal saldo,
        BigDecimal totalCreditos,
        BigDecimal totalDebitos,
        List<ReporteMovimientoItem> movimientos
) {}

