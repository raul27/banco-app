package com.banco.banco_api.cuenta.controller;

import com.banco.banco_api.common.entity.BusinessRuleException;
import com.banco.banco_api.common.entity.NotFoundException;
import com.banco.banco_api.cuenta.controller.dto.CuentaRequest;
import com.banco.banco_api.cuenta.controller.dto.CuentaResponse;
import com.banco.banco_api.cuenta.entity.TipoCuenta;
import com.banco.banco_api.cuenta.service.CuentaServicePort;
import com.banco.banco_api.support.ControllerTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class CuentaControllerTest extends ControllerTestSupport {

    @Mock
    private CuentaServicePort service;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = buildMockMvc(new CuentaController(service));
    }

    @Test
    void listarReturnsCuentas() throws Exception {
        when(service.listar()).thenReturn(List.of(
                new CuentaResponse("478758", TipoCuenta.AHORRO, new BigDecimal("2000.00"), true, 1)
        ));

        mockMvc.perform(get("/cuentas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].numeroCuenta").value("478758"))
                .andExpect(jsonPath("$[0].tipoCuenta").value("AHORRO"));
    }

    @Test
    void listarReturnsEmptyList() throws Exception {
        when(service.listar()).thenReturn(List.of());

        mockMvc.perform(get("/cuentas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void obtenerReturnsCuenta() throws Exception {
        when(service.obtener("478758"))
                .thenReturn(new CuentaResponse("478758", TipoCuenta.AHORRO, new BigDecimal("2000.00"), true, 1));

        mockMvc.perform(get("/cuentas/478758"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numeroCuenta").value("478758"))
                .andExpect(jsonPath("$.clienteId").value(1));
    }

    @Test
    void obtenerReturnsNotFoundWhenCuentaDoesNotExist() throws Exception {
        when(service.obtener("0000")).thenThrow(new NotFoundException("Cuenta no encontrada"));

        mockMvc.perform(get("/cuentas/0000"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Cuenta no encontrada"));
    }

    @Test
    void crearReturnsCreatedCuenta() throws Exception {
        when(service.crear(any(CuentaRequest.class)))
                .thenReturn(new CuentaResponse("478758", TipoCuenta.AHORRO, new BigDecimal("2000.00"), true, 1));

        mockMvc.perform(post("/cuentas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "numeroCuenta": "478758",
                                  "tipoCuenta": "AHORRO",
                                  "saldoInicial": 2000.00,
                                  "estado": true,
                                  "clienteId": 1
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.numeroCuenta").value("478758"))
                .andExpect(jsonPath("$.saldoInicial").value(2000.00));
    }

    @Test
    void crearReturnsBadRequestWhenBodyIsInvalid() throws Exception {
        String invalidRequest = """
                {
                  "numeroCuenta": "",
                  "saldoInicial": 0,
                  "estado": null,
                  "clienteId": null
                }
                """;

        mockMvc.perform(post("/cuentas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validacion fallida"))
                .andExpect(jsonPath("$.violations.length()").value(4));
    }

    @Test
    void actualizarReturnsUpdatedCuenta() throws Exception {
        when(service.actualizar(eq("478758"), any(CuentaRequest.class)))
                .thenReturn(new CuentaResponse("478758", TipoCuenta.CORRIENTE, new BigDecimal("1500.00"), true, 1));

        mockMvc.perform(put("/cuentas/478758")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "numeroCuenta": "478758",
                                  "tipoCuenta": "CORRIENTE",
                                  "saldoInicial": 1500.00,
                                  "estado": true,
                                  "clienteId": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipoCuenta").value("CORRIENTE"))
                .andExpect(jsonPath("$.saldoInicial").value(1500.00));
    }

    @Test
    void actualizarReturnsNotFoundWhenCuentaDoesNotExist() throws Exception {
        when(service.actualizar(eq("0000"), any(CuentaRequest.class)))
                .thenThrow(new NotFoundException("Cuenta no encontrada"));

        mockMvc.perform(put("/cuentas/0000")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "numeroCuenta": "0000",
                                  "tipoCuenta": "AHORRO",
                                  "saldoInicial": 50.00,
                                  "estado": true,
                                  "clienteId": 1
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Cuenta no encontrada"));
    }

    @Test
    void actualizarParcialReturnsUpdatedCuenta() throws Exception {
        when(service.actualizarParcial(eq("478758"), any()))
                .thenReturn(new CuentaResponse("478758", TipoCuenta.CORRIENTE, new BigDecimal("1500.00"), false, 1));

        mockMvc.perform(patch("/cuentas/478758")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tipoCuenta": "CORRIENTE",
                                  "saldoInicial": 1500.00,
                                  "estado": false
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipoCuenta").value("CORRIENTE"))
                .andExpect(jsonPath("$.estado").value(false));
    }

    @Test
    void actualizarParcialReturnsNotFoundWhenCuentaDoesNotExist() throws Exception {
        when(service.actualizarParcial(eq("0000"), any()))
                .thenThrow(new NotFoundException("Cuenta no encontrada"));

        mockMvc.perform(patch("/cuentas/0000")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "estado": false
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Cuenta no encontrada"));
    }

    @Test
    void eliminarReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/cuentas/478758"))
                .andExpect(status().isNoContent());

        verify(service).eliminar("478758");
    }

    @Test
    void eliminarReturnsNotFoundWhenCuentaDoesNotExist() throws Exception {
        doThrow(new NotFoundException("Cuenta no encontrada")).when(service).eliminar("0000");

        mockMvc.perform(delete("/cuentas/0000"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Cuenta no encontrada"));
    }

    @Test
    void eliminarReturnsBadRequestWhenCuentaHasRelatedMovimientos() throws Exception {
        doThrow(new BusinessRuleException(
                "No se puede eliminar la cuenta porque tiene movimientos relacionados. Debes eliminar primero esos movimientos"
        )).when(service).eliminar("478758");

        mockMvc.perform(delete("/cuentas/478758"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "No se puede eliminar la cuenta porque tiene movimientos relacionados. Debes eliminar primero esos movimientos"
                ));
    }
}
