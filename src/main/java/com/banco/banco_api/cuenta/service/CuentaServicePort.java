package com.banco.banco_api.cuenta.service;

import com.banco.banco_api.cuenta.controller.dto.CuentaPatchRequest;
import com.banco.banco_api.cuenta.controller.dto.CuentaRequest;
import com.banco.banco_api.cuenta.controller.dto.CuentaResponse;

import java.util.List;

/**
 * Contrato de aplicación para casos de uso de cuentas.
 */
public interface CuentaServicePort {
    List<CuentaResponse> listar();
    CuentaResponse obtener(String numeroCuenta);
    CuentaResponse crear(CuentaRequest req);
    CuentaResponse actualizar(String numeroCuenta, CuentaRequest req);
    CuentaResponse actualizarParcial(String numeroCuenta, CuentaPatchRequest req);
    void eliminar(String numeroCuenta);
}
