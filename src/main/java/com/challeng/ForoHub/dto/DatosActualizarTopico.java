package com.challeng.ForoHub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "DatosActualizarTopico", description = "DTO para actualizar un tópico existente (los campos son opcionales)")
public class DatosActualizarTopico {

    @Schema(description = "Nuevo título del tópico (opcional)", example = "¿Cómo usar Spring Boot 3?")
    private String titulo;

    @Schema(description = "Nuevo mensaje o descripción del tópico (opcional)", example = "Actualización sobre las nuevas características")
    private String mensaje;

    @Schema(description = "Nuevo autor del tópico (opcional)", example = "Juan Pérez")
    private String autor;

    @Schema(description = "Nuevo curso relacionado al tópico (opcional)", example = "Spring Boot Avanzado")
    private String curso;
}
