package com.challeng.ForoHub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "DatosAutenticacion", description = "DTO para autenticación de usuarios (login y contraseña)")
public class DatosAutenticacion {

    @Schema(description = "Login o nombre de usuario", example = "admin")
    @NotBlank(message = "El login es obligatorio")
    private String login;

    @Schema(description = "Contraseña del usuario", example = "123456")
    @NotBlank(message = "La contraseña es obligatoria")
    private String contraseña;
}
