package com.challeng.ForoHub.dto;

import com.challeng.ForoHub.modelo.StatusTopico;
import com.challeng.ForoHub.modelo.Topico;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "DatosDetalleTopico", description = "DTO con los detalles completos de un tópico")
public class DatosDetalleTopico {

    @Schema(description = "ID único del tópico", example = "1")
    private Long id;

    @Schema(description = "Título del tópico", example = "¿Cómo usar Spring Boot?")
    private String titulo;

    @Schema(description = "Mensaje o descripción del tópico", example = "Necesito ayuda para configurar Spring Boot")
    private String mensaje;

    @Schema(description = "Fecha de creación del tópico", example = "2026-03-08T20:15:30.123456")
    private LocalDateTime fechaCreacion;

    @Schema(description = "Estado actual del tópico", example = "ABIERTO")
    private StatusTopico status;

    @Schema(description = "Autor del tópico", example = "Juan Pérez")
    private String autor;

    @Schema(description = "Curso relacionado al tópico", example = "Spring Boot")
    private String curso;

    public DatosDetalleTopico(Topico topico) {
        this.id = topico.getId();
        this.titulo = topico.getTitulo();
        this.mensaje = topico.getMensaje();
        this.fechaCreacion = topico.getFechaCreacion();
        this.status = topico.getStatus();
        this.autor = topico.getAutor();
        this.curso = topico.getCurso();
    }
}
