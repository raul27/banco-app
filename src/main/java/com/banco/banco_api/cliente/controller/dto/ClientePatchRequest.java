package com.banco.banco_api.cliente.controller.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record ClientePatchRequest(
        @Size(max = 100) String nombre,
        @Size(max = 20) String genero,
        @Min(0) Integer edad,
        @Size(max = 50) String identificacion,
        @Size(max = 255) String direccion,
        @Size(max = 20) String telefono,
        @Size(min = 4, max = 100) String contrasena,
        Boolean estado
) {}
