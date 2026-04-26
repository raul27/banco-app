package com.banco.banco_api.reporte.mapper;

import com.banco.banco_api.cuenta.entity.Cuenta;
import com.banco.banco_api.movimiento.entity.Movimiento;
import com.banco.banco_api.reporte.controller.dto.ReporteCuentaItem;
import com.banco.banco_api.reporte.controller.dto.ReporteMovimientoItem;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Convierte resultados de dominio a la estructura de respuesta del reporte.
 */
@Component
public class ReporteMapper {

    public ReporteCuentaItem toCuentaItem(
            Cuenta cuenta,
            BigDecimal saldoAlCorte,
            BigDecimal totalCreditos,
            BigDecimal totalDebitos,
            List<Movimiento> movimientos
    ) {
        return new ReporteCuentaItem(
                cuenta.getNumeroCuenta(),
                cuenta.getTipoCuenta(),
                saldoAlCorte,
                totalCreditos,
                totalDebitos,
                movimientos.stream().map(this::toMovimientoItem).toList()
        );
    }

    public ReporteMovimientoItem toMovimientoItem(Movimiento movimiento) {
        return new ReporteMovimientoItem(
                movimiento.getFecha().toLocalDate(),
                movimiento.getTipoMovimiento(),
                movimiento.getValor(),
                movimiento.getSaldo()
        );
    }
}
