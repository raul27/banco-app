package com.banco.banco_api.reporte.controller;

import com.banco.banco_api.common.entity.NotFoundException;
import com.banco.banco_api.cuenta.entity.TipoCuenta;
import com.banco.banco_api.movimiento.entity.TipoMovimiento;
import com.banco.banco_api.reporte.controller.dto.ReporteCuentaItem;
import com.banco.banco_api.reporte.controller.dto.ReporteMovimientoItem;
import com.banco.banco_api.reporte.controller.dto.ReporteResponse;
import com.banco.banco_api.reporte.service.ReporteServicePort;
import com.banco.banco_api.support.ControllerTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ReporteControllerTest extends ControllerTestSupport {

    @Mock
    private ReporteServicePort service;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = buildMockMvc(new ReporteController(service));
    }

    @Test
    void reporteReturnsGeneratedReport() throws Exception {
        ReporteResponse response = new ReporteResponse(
                1,
                "Jose Lema",
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 4, 23),
                List.of(new ReporteCuentaItem(
                        "478758",
                        TipoCuenta.AHORRO,
                        new BigDecimal("2000.00"),
                        new BigDecimal("500.00"),
                        new BigDecimal("100.00"),
                        List.of(new ReporteMovimientoItem(
                                LocalDate.of(2026, 4, 10),
                                TipoMovimiento.CREDITO,
                                new BigDecimal("100.00"),
                                new BigDecimal("2000.00")
                        ))
                )),
                "cGRm"
        );
        when(service.generar(1, LocalDate.of(2026, 4, 1), LocalDate.of(2026, 4, 23))).thenReturn(response);

        mockMvc.perform(get("/reportes")
                        .param("clienteId", "1")
                        .param("desde", "2026-04-01")
                        .param("hasta", "2026-04-23"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clienteId").value(1))
                .andExpect(jsonPath("$.clienteNombre").value("Jose Lema"))
                .andExpect(jsonPath("$.cuentas[0].numeroCuenta").value("478758"))
                .andExpect(jsonPath("$.pdfBase64").value("cGRm"));
    }

    @Test
    void reporteReturnsNotFoundWhenClienteDoesNotExist() throws Exception {
        when(service.generar(99, LocalDate.of(2026, 4, 1), LocalDate.of(2026, 4, 23)))
                .thenThrow(new NotFoundException("Cliente no encontrado"));

        mockMvc.perform(get("/reportes")
                        .param("clienteId", "99")
                        .param("desde", "2026-04-01")
                        .param("hasta", "2026-04-23"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Cliente no encontrado"))
                .andExpect(jsonPath("$.path").value("/reportes"));
    }
}
