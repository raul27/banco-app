package com.banco.banco_api.reporte.controller.dto;

import com.banco.banco_api.movimiento.entity.TipoMovimiento;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReporteMovimientoItem(
        LocalDate fecha,
        TipoMovimiento tipoMovimiento,
        BigDecimal valor,
        BigDecimal saldoDisponible
) {}

