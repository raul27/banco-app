package com.banco.banco_api.reporte.service;

import com.banco.banco_api.reporte.controller.dto.ReporteResponse;

import java.time.LocalDate;

/**
 * Contrato de aplicación para la generación de reportes.
 */
public interface ReporteServicePort {
    ReporteResponse generar(Integer clienteId, LocalDate desde, LocalDate hasta);
}
