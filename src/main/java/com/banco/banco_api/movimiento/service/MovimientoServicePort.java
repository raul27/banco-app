package com.banco.banco_api.movimiento.service;

import com.banco.banco_api.movimiento.controller.dto.MovimientoRequest;
import com.banco.banco_api.movimiento.controller.dto.MovimientoResponse;

import java.util.List;

/**
 * Contrato de aplicación para movimientos bancarios.
 */
public interface MovimientoServicePort {
    List<MovimientoResponse> listar();
    MovimientoResponse obtener(Integer id);
    MovimientoResponse crear(MovimientoRequest req);
    MovimientoResponse actualizar(Integer id, MovimientoRequest req);
    void eliminar(Integer id);
}
