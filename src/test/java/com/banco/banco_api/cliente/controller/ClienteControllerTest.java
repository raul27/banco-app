package com.banco.banco_api.cliente.controller;

import com.banco.banco_api.cliente.controller.dto.ClienteRequest;
import com.banco.banco_api.cliente.controller.dto.ClienteResponse;
import com.banco.banco_api.cliente.service.ClienteServicePort;
import com.banco.banco_api.common.entity.BusinessRuleException;
import com.banco.banco_api.common.entity.NotFoundException;
import com.banco.banco_api.support.ControllerTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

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
class ClienteControllerTest extends ControllerTestSupport {

    @Mock
    private ClienteServicePort service;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = buildMockMvc(new ClienteController(service));
    }

    @Test
    void listarReturnsClientes() throws Exception {
        when(service.listar()).thenReturn(List.of(
                new ClienteResponse(1, "Jose Lema", "M", 30, "123", "Quito", "099", true)
        ));

        mockMvc.perform(get("/clientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nombre").value("Jose Lema"));
    }

    @Test
    void listarReturnsEmptyList() throws Exception {
        when(service.listar()).thenReturn(List.of());

        mockMvc.perform(get("/clientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void obtenerReturnsCliente() throws Exception {
        when(service.obtener(1)).thenReturn(new ClienteResponse(1, "Jose Lema", "M", 30, "123", "Quito", "099", true));

        mockMvc.perform(get("/clientes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.identificacion").value("123"));
    }

    @Test
    void obtenerReturnsNotFoundWhenServiceFails() throws Exception {
        when(service.obtener(99)).thenThrow(new NotFoundException("Cliente no encontrado"));

        mockMvc.perform(get("/clientes/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Cliente no encontrado"))
                .andExpect(jsonPath("$.path").value("/clientes/99"));
    }

    @Test
    void crearReturnsCreatedCliente() throws Exception {
        when(service.crear(any(ClienteRequest.class)))
                .thenReturn(new ClienteResponse(10, "Maria", "F", 28, "1718", "Quito", "099", true));

        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Maria",
                                  "genero": "F",
                                  "edad": 28,
                                  "identificacion": "1718",
                                  "direccion": "Quito",
                                  "telefono": "099",
                                  "contrasena": "1234",
                                  "estado": true
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.nombre").value("Maria"));
    }

    @Test
    void crearReturnsBadRequestWhenBodyIsInvalid() throws Exception {
        String invalidRequest = """
                {
                  "nombre": "",
                  "identificacion": "",
                  "contrasena": "123",
                  "estado": null
                }
                """;

        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validacion fallida"))
                .andExpect(jsonPath("$.violations.length()").value(4));
    }

    @Test
    void actualizarReturnsUpdatedCliente() throws Exception {
        when(service.actualizar(eq(10), any(ClienteRequest.class)))
                .thenReturn(new ClienteResponse(10, "Maria", "F", 29, "1718", "Ambato", "098", true));

        mockMvc.perform(put("/clientes/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Maria",
                                  "genero": "F",
                                  "edad": 29,
                                  "identificacion": "1718",
                                  "direccion": "Ambato",
                                  "telefono": "098",
                                  "contrasena": "1234",
                                  "estado": true
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.edad").value(29))
                .andExpect(jsonPath("$.direccion").value("Ambato"));
    }

    @Test
    void actualizarReturnsNotFoundWhenClienteDoesNotExist() throws Exception {
        when(service.actualizar(eq(999), any(ClienteRequest.class)))
                .thenThrow(new NotFoundException("Cliente no encontrado"));

        mockMvc.perform(put("/clientes/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Maria",
                                  "genero": "F",
                                  "edad": 29,
                                  "identificacion": "1718",
                                  "direccion": "Ambato",
                                  "telefono": "098",
                                  "contrasena": "1234",
                                  "estado": true
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Cliente no encontrado"));
    }

    @Test
    void actualizarParcialReturnsUpdatedCliente() throws Exception {
        when(service.actualizarParcial(eq(10), any()))
                .thenReturn(new ClienteResponse(10, "Maria", "F", 29, "1718", "Ambato", "098", false));

        mockMvc.perform(patch("/clientes/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "direccion": "Ambato",
                                  "telefono": "098",
                                  "estado": false
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.direccion").value("Ambato"))
                .andExpect(jsonPath("$.estado").value(false));
    }

    @Test
    void actualizarParcialReturnsNotFoundWhenClienteDoesNotExist() throws Exception {
        when(service.actualizarParcial(eq(999), any()))
                .thenThrow(new NotFoundException("Cliente no encontrado"));

        mockMvc.perform(patch("/clientes/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "telefono": "098"
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Cliente no encontrado"));
    }

    @Test
    void eliminarReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/clientes/10"))
                .andExpect(status().isNoContent());

        verify(service).eliminar(10);
    }

    @Test
    void eliminarReturnsNotFoundWhenClienteDoesNotExist() throws Exception {
        doThrow(new NotFoundException("Cliente no encontrado")).when(service).eliminar(999);

        mockMvc.perform(delete("/clientes/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Cliente no encontrado"));
    }

    @Test
    void eliminarReturnsBadRequestWhenClienteHasRelatedAccounts() throws Exception {
        doThrow(new BusinessRuleException("No se puede eliminar el cliente porque tiene al menos una cuenta relacionada"))
                .when(service).eliminar(10);

        mockMvc.perform(delete("/clientes/10"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "No se puede eliminar el cliente porque tiene al menos una cuenta relacionada"
                ));
    }
}
