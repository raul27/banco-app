package com.banco.banco_api.cliente.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "cliente")
@PrimaryKeyJoinColumn(name = "cliente_id", referencedColumnName = "persona_id")
public class Cliente extends Persona {

    @NotBlank
    @Size(min = 4, max = 100)
    @Column(name = "contrasena", nullable = false, length = 100)
    private String contrasena;

    @NotNull
    @Column(name = "estado", nullable = false)
    private Boolean estado;
}

