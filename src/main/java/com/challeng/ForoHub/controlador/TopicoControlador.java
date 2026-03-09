package com.challeng.ForoHub.controlador;

import com.challeng.ForoHub.dto.DatosDetalleTopico;
import com.challeng.ForoHub.dto.DatosRegistroTopico;
import com.challeng.ForoHub.dto.DatosActualizarTopico;
import com.challeng.ForoHub.modelo.Topico;
import com.challeng.ForoHub.servicio.TopicoServicio;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/topicos")
@Tag(name = "Tópicos", description = "Endpoints para la gestión de tópicos del foro (CRUD completo)")
@SecurityRequirement(name = "bearer-jwt")
public class TopicoControlador {

    @Autowired
    private TopicoServicio topicoServicio;

    @PostMapping
    @Operation(summary = "Crear nuevo tópico", description = "Crea un nuevo tópico en el foro. Los campos titulo, mensaje, autor y curso son obligatorios")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Tópico creado exitosamente",
                    content = @Content(schema = @Schema(implementation = DatosDetalleTopico.class))),
            @ApiResponse(responseCode = "400", description = "Validación fallida - campos inválidos"),
            @ApiResponse(responseCode = "409", description = "Tópico duplicado - ya existe con el mismo título y mensaje"),
            @ApiResponse(responseCode = "403", description = "No tiene permisos - token inválido o expirado")
    })
    public ResponseEntity<DatosDetalleTopico> registrarTopico(@RequestBody @Valid DatosRegistroTopico datos) {
        Topico topico = new Topico(
                datos.getTitulo(),
                datos.getMensaje(),
                datos.getAutor(),
                datos.getCurso()
        );

        Topico topicoGuardado = topicoServicio.crearTopico(topico);
        return ResponseEntity.status(HttpStatus.CREATED).body(new DatosDetalleTopico(topicoGuardado));
    }

    @GetMapping
    @Operation(summary = "Listar tópicos", description = "Lista todos los tópicos o filtra por curso y/o año de creación")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de tópicos obtenida exitosamente",
                    content = @Content(schema = @Schema(implementation = DatosDetalleTopico.class))),
            @ApiResponse(responseCode = "403", description = "No tiene permisos - token inválido o expirado")
    })
    public ResponseEntity<List<DatosDetalleTopico>> listarTopicos(
            @Parameter(description = "Nombre del curso para filtrar tópicos")
            @RequestParam(required = false) String curso,
            @Parameter(description = "Año de creación del tópico para filtrar")
            @RequestParam(required = false) Integer año) {

        List<DatosDetalleTopico> respuesta;

        // Si se proporcionan curso y año
        if (curso != null && año != null) {
            Page<Topico> topicos = topicoServicio.buscarPorCursoYAño(curso, año);
            respuesta = topicos.getContent()
                    .stream()
                    .map(DatosDetalleTopico::new)
                    .collect(Collectors.toList());
        }
        // Si solo se proporciona curso
        else if (curso != null) {
            Page<Topico> topicos = topicoServicio.buscarPorCurso(curso);
            respuesta = topicos.getContent()
                    .stream()
                    .map(DatosDetalleTopico::new)
                    .collect(Collectors.toList());
        }
        // Sin criterios de búsqueda: todos los tópicos
        else {
            List<Topico> todos = topicoServicio.listarTodosTopicos();
            respuesta = todos.stream()
                    .map(DatosDetalleTopico::new)
                    .collect(Collectors.toList());
        }

        return ResponseEntity.ok(respuesta);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener tópico por ID", description = "Obtiene los detalles de un tópico específico usando su ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tópico encontrado",
                    content = @Content(schema = @Schema(implementation = DatosDetalleTopico.class))),
            @ApiResponse(responseCode = "404", description = "Tópico no encontrado"),
            @ApiResponse(responseCode = "403", description = "No tiene permisos - token inválido o expirado")
    })
    public ResponseEntity<DatosDetalleTopico> obtenerTopicoPorId(
            @Parameter(description = "ID del tópico a obtener")
            @PathVariable Long id) {
        System.out.println("🔍 Buscando tópico con ID: " + id);
        return topicoServicio.obtenerTopicoPorId(id)
                .map(topico -> {
                    System.out.println("✅ Tópico encontrado: " + topico.getTitulo());
                    return ResponseEntity.ok(new DatosDetalleTopico(topico));
                })
                .orElseThrow(() -> {
                    System.out.println("❌ Tópico con ID " + id + " no encontrado");
                    return new com.challeng.ForoHub.exception.RecursoNoEncontradoException(
                            "Tópico con ID " + id + " no encontrado"
                    );
                });
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar tópico", description = "Actualiza un tópico existente. Se permite actualizar parcialmente (no es necesario incluir todos los campos)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tópico actualizado exitosamente",
                    content = @Content(schema = @Schema(implementation = DatosDetalleTopico.class))),
            @ApiResponse(responseCode = "404", description = "Tópico no encontrado"),
            @ApiResponse(responseCode = "409", description = "Conflicto - ya existe un tópico con el mismo título y mensaje"),
            @ApiResponse(responseCode = "403", description = "No tiene permisos - token inválido o expirado")
    })
    public ResponseEntity<DatosDetalleTopico> actualizarTopico(
            @Parameter(description = "ID del tópico a actualizar")
            @PathVariable Long id,
            @RequestBody DatosActualizarTopico datos) {

        System.out.println("🔄 Actualizando tópico con ID: " + id);

        Topico topicoActualizado = new Topico(
                datos.getTitulo(),
                datos.getMensaje(),
                datos.getAutor(),
                datos.getCurso()
        );

        Topico topico = topicoServicio.actualizarTopico(id, topicoActualizado);
        return ResponseEntity.ok(new DatosDetalleTopico(topico));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar tópico", description = "Elimina un tópico del foro de forma permanente")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tópico eliminado exitosamente"),
            @ApiResponse(responseCode = "404", description = "Tópico no encontrado"),
            @ApiResponse(responseCode = "403", description = "No tiene permisos - token inválido o expirado")
    })
    public ResponseEntity<?> eliminarTopico(
            @Parameter(description = "ID del tópico a eliminar")
            @PathVariable Long id) {
        System.out.println("🗑️ Eliminando tópico con ID: " + id);
        topicoServicio.eliminarTopico(id);
        
        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("mensaje", "Tópico eliminado exitosamente");
        respuesta.put("id", id);
        respuesta.put("timestamp", java.time.LocalDateTime.now());
        respuesta.put("status", 200);
        
        return ResponseEntity.ok(respuesta);
    }
}
