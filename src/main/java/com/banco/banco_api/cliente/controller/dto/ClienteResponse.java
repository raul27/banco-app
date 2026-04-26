package com.banco.banco_api.cliente.controller.dto;

public record ClienteResponse(
        Integer id,
        String nombre,
        String genero,
        Integer edad,
        String identificacion,
        String direccion,
        String telefono,
        Boolean estado
) {}

