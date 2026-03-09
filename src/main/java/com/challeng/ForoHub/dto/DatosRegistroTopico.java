package com.challeng.ForoHub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "DatosRegistroTopico", description = "DTO para registrar un nuevo tópico")
public class DatosRegistroTopico {

    @Schema(description = "Título del tópico", example = "¿Cómo usar Spring Boot?")
    @NotBlank(message = "El título es obligatorio")
    @NotEmpty(message = "El título no puede estar vacío")
    private String titulo;

    @Schema(description = "Mensaje o descripción del tópico", example = "Necesito ayuda para configurar Spring Boot en mi proyecto")
    @NotBlank(message = "El mensaje es obligatorio")
    @NotEmpty(message = "El mensaje no puede estar vacío")
    private String mensaje;

    @Schema(description = "Autor del tópico", example = "Juan Pérez")
    @NotBlank(message = "El autor es obligatorio")
    @NotEmpty(message = "El autor no puede estar vacío")
    private String autor;

    @Schema(description = "Curso relacionado al tópico", example = "Spring Boot")
    @NotBlank(message = "El curso es obligatorio")
    @NotEmpty(message = "El curso no puede estar vacío")
    private String curso;
}

