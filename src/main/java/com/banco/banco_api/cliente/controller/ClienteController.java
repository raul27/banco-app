package com.banco.banco_api.cliente.controller;

import com.banco.banco_api.cliente.controller.dto.ClienteRequest;
import com.banco.banco_api.cliente.controller.dto.ClientePatchRequest;
import com.banco.banco_api.cliente.controller.dto.ClienteResponse;
import com.banco.banco_api.cliente.service.ClienteServicePort;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints REST para la gestión de clientes.
 */
@RestController
@RequestMapping("/clientes")
@RequiredArgsConstructor
public class ClienteController {
    private final ClienteServicePort service;

    /**
     * Retorna todos los clientes registrados.
     */
    @GetMapping
    public List<ClienteResponse> listar() {
        return service.listar();
    }

    /**
     * Busca un cliente por su identificador interno.
     */
    @GetMapping("/{id}")
    public ClienteResponse obtener(@PathVariable Integer id) {
        return service.obtener(id);
    }

    /**
     * Crea un cliente nuevo a partir del payload validado.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClienteResponse crear(@Valid @RequestBody ClienteRequest req) {
        return service.crear(req);
    }

    /**
     * Actualiza los datos persistidos de un cliente existente.
     */
    @PutMapping("/{id}")
    public ClienteResponse actualizar(@PathVariable Integer id, @Valid @RequestBody ClienteRequest req) {
        return service.actualizar(id, req);
    }

    /**
     * Actualiza de forma parcial los datos de un cliente existente.
     */
    @PatchMapping("/{id}")
    public ClienteResponse actualizarParcial(@PathVariable Integer id, @Valid @RequestBody ClientePatchRequest req) {
        return service.actualizarParcial(id, req);
    }

    /**
     * Elimina un cliente por id.
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Integer id) {
        service.eliminar(id);
    }
}
