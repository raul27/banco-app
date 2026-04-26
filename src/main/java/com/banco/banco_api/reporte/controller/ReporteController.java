package com.banco.banco_api.reporte.controller;

import com.banco.banco_api.reporte.controller.dto.ReporteResponse;
import com.banco.banco_api.reporte.service.ReporteServicePort;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * Endpoint para generar reportes consolidados por cliente y rango de fechas.
 */
@RestController
@RequestMapping("/reportes")
@RequiredArgsConstructor
public class ReporteController {
    private final ReporteServicePort service;

    @GetMapping
    public ReporteResponse reporte(
            @RequestParam Integer clienteId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta
    ) {
        return service.generar(clienteId, desde, hasta);
    }
}
