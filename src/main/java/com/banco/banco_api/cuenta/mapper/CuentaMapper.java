package com.banco.banco_api.cuenta.mapper;

import com.banco.banco_api.cliente.entity.Cliente;
import com.banco.banco_api.cuenta.controller.dto.CuentaRequest;
import com.banco.banco_api.cuenta.controller.dto.CuentaResponse;
import com.banco.banco_api.cuenta.entity.Cuenta;
import org.springframework.stereotype.Component;

/**
 * Convierte entre DTOs de cuenta y entidad JPA.
 */
@Component
public class CuentaMapper {

    public Cuenta toNewEntity(CuentaRequest request, Cliente cliente) {
        Cuenta cuenta = new Cuenta();
        apply(cuenta, request, cliente);
        return cuenta;
    }

    public void apply(Cuenta cuenta, CuentaRequest request, Cliente cliente) {
        cuenta.setNumeroCuenta(request.numeroCuenta());
        cuenta.setTipoCuenta(request.tipoCuenta());
        cuenta.setSaldoInicial(request.saldoInicial());
        cuenta.setEstado(request.estado());
        cuenta.setCliente(cliente);
    }

    public CuentaResponse toResponse(Cuenta cuenta) {
        return new CuentaResponse(
                cuenta.getNumeroCuenta(),
                cuenta.getTipoCuenta(),
                cuenta.getSaldoInicial(),
                cuenta.getEstado(),
                cuenta.getCliente() == null ? null : cuenta.getCliente().getPersonaId()
        );
    }
}
