package com.challeng.ForoHub.servicio;

import com.challeng.ForoHub.exception.TopicoYaExisteException;
import com.challeng.ForoHub.modelo.Topico;
import com.challeng.ForoHub.repositorio.TopicoRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TopicoServicio {

    @Autowired
    private TopicoRepositorio topicoRepositorio;

    public Topico crearTopico(Topico topico) {
        // Validar que no exista un tópico duplicado
        if (topicoRepositorio.existsByTituloAndMensaje(topico.getTitulo(), topico.getMensaje())) {
            throw new TopicoYaExisteException("Ya existe un tópico con el mismo título y mensaje");
        }
        Topico guardado = topicoRepositorio.save(topico);
        System.out.println("✅ Tópico guardado exitosamente con ID: " + guardado.getId());
        return guardado;
    }

    public List<Topico> listarTodosTopicos() {
        List<Topico> todos = topicoRepositorio.findAll();
        System.out.println("📋 Total de tópicos en la base de datos: " + todos.size());
        return todos;
    }

    public Page<Topico> listarTopicosConPaginacion(int pagina, int tamaño) {
        Pageable paginacion = PageRequest.of(pagina, tamaño, Sort.by("fechaCreacion").ascending());
        return topicoRepositorio.findAll(paginacion);
    }

    public Page<Topico> listarTopicosConPaginacionLimitado() {
        Pageable paginacion = PageRequest.of(0, 10, Sort.by("fechaCreacion").ascending());
        return topicoRepositorio.findAll(paginacion);
    }

    public Page<Topico> buscarPorCurso(String curso) {
        Pageable paginacion = PageRequest.of(0, 10, Sort.by("fechaCreacion").ascending());
        return topicoRepositorio.findByCurso(curso, paginacion);
    }

    public Page<Topico> buscarPorCursoYAño(String curso, int año) {
        Pageable paginacion = PageRequest.of(0, 10, Sort.by("fechaCreacion").ascending());
        return topicoRepositorio.findByCursoAndFechaCreacionYear(curso, año, paginacion);
    }

    public Optional<Topico> obtenerTopicoPorId(Long id) {
        return topicoRepositorio.findById(id);
    }

    public Topico actualizarTopico(Long id, Topico datosActualizados) {
        Optional<Topico> topicoExistente = topicoRepositorio.findById(id);
        
        if (topicoExistente.isPresent()) {
            Topico topico = topicoExistente.get();
            
            // Si se proporciona título o mensaje, validar que no sea duplicado
            if ((datosActualizados.getTitulo() != null || datosActualizados.getMensaje() != null)) {
                String nuevoTitulo = datosActualizados.getTitulo() != null ? datosActualizados.getTitulo() : topico.getTitulo();
                String nuevoMensaje = datosActualizados.getMensaje() != null ? datosActualizados.getMensaje() : topico.getMensaje();
                
                // Validar que no exista otro tópico duplicado con el mismo título y mensaje
                if (!topico.getTitulo().equals(nuevoTitulo) || !topico.getMensaje().equals(nuevoMensaje)) {
                    if (topicoRepositorio.existsByTituloAndMensaje(nuevoTitulo, nuevoMensaje)) {
                        throw new TopicoYaExisteException("Ya existe un tópico con el mismo título y mensaje");
                    }
                }
            }
            
            // Actualizar solo los campos proporcionados
            if (datosActualizados.getTitulo() != null && !datosActualizados.getTitulo().isBlank()) {
                topico.setTitulo(datosActualizados.getTitulo());
            }
            if (datosActualizados.getMensaje() != null && !datosActualizados.getMensaje().isBlank()) {
                topico.setMensaje(datosActualizados.getMensaje());
            }
            if (datosActualizados.getAutor() != null && !datosActualizados.getAutor().isBlank()) {
                topico.setAutor(datosActualizados.getAutor());
            }
            if (datosActualizados.getCurso() != null && !datosActualizados.getCurso().isBlank()) {
                topico.setCurso(datosActualizados.getCurso());
            }
            
            Topico actualizado = topicoRepositorio.save(topico);
            System.out.println("✅ Tópico con ID " + id + " actualizado exitosamente");
            return actualizado;
        } else {
            throw new com.challeng.ForoHub.exception.RecursoNoEncontradoException(
                    "No se puede actualizar. Tópico con ID " + id + " no encontrado"
            );
        }
    }

    public void eliminarTopico(Long id) {
        Optional<Topico> topicoExistente = topicoRepositorio.findById(id);
        
        if (topicoExistente.isPresent()) {
            topicoRepositorio.deleteById(id);
            System.out.println("✅ Tópico con ID " + id + " eliminado exitosamente");
        } else {
            throw new com.challeng.ForoHub.exception.RecursoNoEncontradoException(
                    "No se puede eliminar. Tópico con ID " + id + " no encontrado"
            );
        }
    }
}
