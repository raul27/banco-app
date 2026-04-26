package com.banco.banco_api.cliente.mapper;

import com.banco.banco_api.cliente.controller.dto.ClienteRequest;
import com.banco.banco_api.cliente.controller.dto.ClienteResponse;
import com.banco.banco_api.cliente.entity.Cliente;
import org.springframework.stereotype.Component;

/**
 * Convierte entre DTOs de cliente y la entidad persistente.
 */
@Component
public class ClienteMapper {

    public Cliente toNewEntity(ClienteRequest request) {
        Cliente cliente = new Cliente();
        apply(cliente, request);
        return cliente;
    }

    public void apply(Cliente cliente, ClienteRequest request) {
        cliente.setNombre(request.nombre());
        cliente.setGenero(request.genero());
        cliente.setEdad(request.edad());
        cliente.setIdentificacion(request.identificacion());
        cliente.setDireccion(request.direccion());
        cliente.setTelefono(request.telefono());
        cliente.setEstado(request.estado());
    }

    public ClienteResponse toResponse(Cliente cliente) {
        return new ClienteResponse(
                cliente.getPersonaId(),
                cliente.getNombre(),
                cliente.getGenero(),
                cliente.getEdad(),
                cliente.getIdentificacion(),
                cliente.getDireccion(),
                cliente.getTelefono(),
                cliente.getEstado()
        );
    }
}
