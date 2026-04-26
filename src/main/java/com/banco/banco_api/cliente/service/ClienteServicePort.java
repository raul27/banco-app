package com.banco.banco_api.cliente.service;

import com.banco.banco_api.cliente.controller.dto.ClienteRequest;
import com.banco.banco_api.cliente.controller.dto.ClientePatchRequest;
import com.banco.banco_api.cliente.controller.dto.ClienteResponse;

import java.util.List;

/**
 * Contrato de aplicación para casos de uso de clientes.
 */
public interface ClienteServicePort {
    List<ClienteResponse> listar();
    ClienteResponse obtener(Integer id);
    ClienteResponse crear(ClienteRequest req);
    ClienteResponse actualizar(Integer id, ClienteRequest req);
    ClienteResponse actualizarParcial(Integer id, ClientePatchRequest req);
    void eliminar(Integer id);
}
