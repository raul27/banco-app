package com.banco.banco_api.movimiento.mapper;

import com.banco.banco_api.cuenta.entity.Cuenta;
import com.banco.banco_api.movimiento.controller.dto.MovimientoResponse;
import com.banco.banco_api.movimiento.entity.Movimiento;
import com.banco.banco_api.movimiento.entity.TipoMovimiento;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Conversor entre entidad de movimiento y DTOs expuestos por la API.
 */
@Component
public class MovimientoMapper {

    public Movimiento toNewEntity(Cuenta cuenta, LocalDateTime fecha, TipoMovimiento tipoMovimiento, BigDecimal valor, BigDecimal saldo) {
        Movimiento movimiento = new Movimiento();
        movimiento.setCuenta(cuenta);
        movimiento.setFecha(fecha);
        movimiento.setTipoMovimiento(tipoMovimiento);
        movimiento.setValor(valor);
        movimiento.setSaldo(saldo);
        return movimiento;
    }

    public MovimientoResponse toResponse(Movimiento movimiento) {
        return new MovimientoResponse(
                movimiento.getMovimientoId(),
                movimiento.getFecha(),
                movimiento.getTipoMovimiento(),
                movimiento.getValor(),
                movimiento.getSaldo(),
                movimiento.getCuenta() == null ? null : movimiento.getCuenta().getNumeroCuenta()
        );
    }
}
