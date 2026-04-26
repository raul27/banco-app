package com.banco.banco_api.movimiento.controller;

import com.banco.banco_api.movimiento.controller.dto.MovimientoRequest;
import com.banco.banco_api.movimiento.controller.dto.MovimientoResponse;
import com.banco.banco_api.movimiento.service.MovimientoServicePort;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints REST para consulta y registro de movimientos.
 */
@RestController
@RequestMapping("/movimientos")
@RequiredArgsConstructor
public class MovimientoController {
    private final MovimientoServicePort service;

    @GetMapping
    public List<MovimientoResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public MovimientoResponse obtener(@PathVariable Integer id) {
        return service.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MovimientoResponse crear(@Valid @RequestBody MovimientoRequest req) {
        return service.crear(req);
    }

    @PutMapping("/{id}")
    public MovimientoResponse actualizar(@PathVariable Integer id, @Valid @RequestBody MovimientoRequest req) {
        return service.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Integer id) {
        service.eliminar(id);
    }
}
