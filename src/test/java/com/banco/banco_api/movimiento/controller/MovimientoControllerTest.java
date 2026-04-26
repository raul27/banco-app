package com.banco.banco_api.movimiento.controller;

import com.banco.banco_api.common.entity.BusinessRuleException;
import com.banco.banco_api.common.entity.NotFoundException;
import com.banco.banco_api.movimiento.controller.dto.MovimientoRequest;
import com.banco.banco_api.movimiento.controller.dto.MovimientoResponse;
import com.banco.banco_api.movimiento.entity.TipoMovimiento;
import com.banco.banco_api.movimiento.service.MovimientoServicePort;
import com.banco.banco_api.support.ControllerTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class MovimientoControllerTest extends ControllerTestSupport {

    @Mock
    private MovimientoServicePort service;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = buildMockMvc(new MovimientoController(service));
    }

    @Test
    void listarReturnsMovimientos() throws Exception {
        when(service.listar()).thenReturn(List.of(
                new MovimientoResponse(1, LocalDateTime.of(2026, 4, 23, 10, 0), TipoMovimiento.CREDITO,
                        new BigDecimal("100.00"), new BigDecimal("2100.00"), "478758")
        ));

        mockMvc.perform(get("/movimientos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].tipoMovimiento").value("CREDITO"));
    }

    @Test
    void listarReturnsEmptyList() throws Exception {
        when(service.listar()).thenReturn(List.of());

        mockMvc.perform(get("/movimientos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void obtenerReturnsMovimiento() throws Exception {
        when(service.obtener(1)).thenReturn(new MovimientoResponse(
                1,
                LocalDateTime.of(2026, 4, 23, 10, 0),
                TipoMovimiento.DEBITO,
                new BigDecimal("50.00"),
                new BigDecimal("1950.00"),
                "478758"
        ));

        mockMvc.perform(get("/movimientos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numeroCuenta").value("478758"))
                .andExpect(jsonPath("$.valor").value(50.00));
    }

    @Test
    void obtenerReturnsNotFoundWhenMovimientoDoesNotExist() throws Exception {
        when(service.obtener(999)).thenThrow(new NotFoundException("Movimiento no encontrado"));

        mockMvc.perform(get("/movimientos/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Movimiento no encontrado"));
    }

    @Test
    void crearReturnsCreatedMovimiento() throws Exception {
        when(service.crear(any(MovimientoRequest.class))).thenReturn(new MovimientoResponse(
                5,
                LocalDateTime.of(2026, 4, 23, 10, 0),
                TipoMovimiento.CREDITO,
                new BigDecimal("100.00"),
                new BigDecimal("2100.00"),
                "478758"
        ));

        mockMvc.perform(post("/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fecha": "2026-04-23T10:00:00",
                                  "tipoMovimiento": "CREDITO",
                                  "valor": 100.00,
                                  "numeroCuenta": "478758"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.saldo").value(2100.00));
    }

    @Test
    void crearReturnsBadRequestWhenBodyIsInvalid() throws Exception {
        String invalidRequest = """
                {
                  "valor": 0,
                  "numeroCuenta": ""
                }
                """;

        mockMvc.perform(post("/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validacion fallida"))
                .andExpect(jsonPath("$.violations.length()").value(2));
    }

    @Test
    void actualizarReturnsUpdatedMovimiento() throws Exception {
        when(service.actualizar(any(), any(MovimientoRequest.class))).thenReturn(new MovimientoResponse(
                5,
                LocalDateTime.of(2026, 4, 23, 11, 0),
                TipoMovimiento.DEBITO,
                new BigDecimal("-75.00"),
                new BigDecimal("2025.00"),
                "478758"
        ));

        mockMvc.perform(put("/movimientos/5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fecha": "2026-04-23T11:00:00",
                                  "tipoMovimiento": "DEBITO",
                                  "valor": 75.00,
                                  "numeroCuenta": "478758"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.tipoMovimiento").value("DEBITO"));
    }

    @Test
    void eliminarReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/movimientos/5"))
                .andExpect(status().isNoContent());

        verify(service).eliminar(5);
    }

    @Test
    void eliminarReturnsBadRequestWhenBusinessRuleFails() throws Exception {
        doThrow(new BusinessRuleException("Saldo no disponible")).when(service).eliminar(9);

        mockMvc.perform(delete("/movimientos/9"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Saldo no disponible"));
    }
}
