package com.banco.banco_api.reporte.controller.dto;

import java.time.LocalDate;
import java.util.List;

public record ReporteResponse(
        Integer clienteId,
        String clienteNombre,
        LocalDate desde,
        LocalDate hasta,
        List<ReporteCuentaItem> cuentas,
        String pdfBase64
) {}
