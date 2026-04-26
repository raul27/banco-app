package com.banco.banco_api.cuenta.controller;

import com.banco.banco_api.cuenta.controller.dto.CuentaPatchRequest;
import com.banco.banco_api.cuenta.controller.dto.CuentaRequest;
import com.banco.banco_api.cuenta.controller.dto.CuentaResponse;
import com.banco.banco_api.cuenta.service.CuentaServicePort;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints REST para la administración de cuentas bancarias.
 */
@RestController
@RequestMapping("/cuentas")
@RequiredArgsConstructor
public class CuentaController {
    private final CuentaServicePort service;

    @GetMapping
    public List<CuentaResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public CuentaResponse obtener(@PathVariable("id") String numeroCuenta) {
        return service.obtener(numeroCuenta);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CuentaResponse crear(@Valid @RequestBody CuentaRequest req) {
        return service.crear(req);
    }

    @PutMapping("/{id}")
    public CuentaResponse actualizar(@PathVariable("id") String numeroCuenta, @Valid @RequestBody CuentaRequest req) {
        return service.actualizar(numeroCuenta, req);
    }

    @PatchMapping("/{id}")
    public CuentaResponse actualizarParcial(@PathVariable("id") String numeroCuenta, @Valid @RequestBody CuentaPatchRequest req) {
        return service.actualizarParcial(numeroCuenta, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable("id") String numeroCuenta) {
        service.eliminar(numeroCuenta);
    }
}
