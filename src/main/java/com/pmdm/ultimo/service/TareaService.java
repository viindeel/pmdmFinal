package com.pmdm.ultimo.service;

import com.pmdm.ultimo.model.Tarea;
import com.pmdm.ultimo.repository.TareaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

@Service
public class TareaService {

    private static final Logger logger = LoggerFactory.getLogger(TareaService.class);

    @Autowired
    private TareaRepository tareaRepository;


     // Crea una nueva tarea y lanza un hilo para procesarla en segundo plano.

    public Tarea crearTarea(Tarea tarea) {
        // Guardamos la tarea en estado PENDIENTE
        tarea.setEstado("PENDIENTE");
        Tarea tareaGuardada = tareaRepository.save(tarea);
        logger.info("Tarea creada con ID: {} - Estado: {}", tareaGuardada.getId(), tareaGuardada.getEstado());

        // Lanzamos el procesamiento en un hilo separado (asíncrono)
        procesarTareaEnSegundoPlano(tareaGuardada.getId());

        return tareaGuardada;
    }


     // Método asíncrono que simula el procesamiento prolongado de una tarea.
     // Se ejecuta en un hilo separado del pool de threads configurado.

    @Async("taskExecutor")
    public CompletableFuture<Void> procesarTareaEnSegundoPlano(String tareaId) {
        logger.info("[HILO: {}] Iniciando procesamiento de tarea ID: {}",
                Thread.currentThread().getName(), tareaId);

        try {
            // Actualizamos el estado a EN_PROCESO
            Optional<Tarea> optTarea = tareaRepository.findById(tareaId);
            if (optTarea.isPresent()) {
                Tarea tarea = optTarea.get();
                tarea.setEstado("EN_PROCESO");
                tareaRepository.save(tarea);
                logger.info("[HILO: {}] Tarea {} en proceso...",
                        Thread.currentThread().getName(), tareaId);
            }

            // Simulamos un procesamiento de 3 segs
            Thread.sleep(3000);

            // Marcamos la tarea como COMPLETADA
            Optional<Tarea> optTareaFinal = tareaRepository.findById(tareaId);
            if (optTareaFinal.isPresent()) {
                Tarea tarea = optTareaFinal.get();
                tarea.setEstado("COMPLETADA");
                tareaRepository.save(tarea);
                logger.info("[HILO: {}] Tarea {} completada exitosamente.",
                        Thread.currentThread().getName(), tareaId);
            }

        } catch (InterruptedException e) {
            logger.error("[HILO: {}] El procesamiento de la tarea {} fue interrumpido.",
                    Thread.currentThread().getName(), tareaId);
            Thread.currentThread().interrupt();
        }

        return CompletableFuture.completedFuture(null);
    }


     // Retorna todas las tareas almacenadas en la base de datos.

    public List<Tarea> obtenerTodasLasTareas() {
        return tareaRepository.findAll();
    }

    // Busca una tarea por su ID.
    public Optional<Tarea> obtenerTareaPorId(String id) {
        return tareaRepository.findById(id);
    }


    // Busca tareas filtradas por estado.

    public List<Tarea> obtenerTareasPorEstado(String estado) {
        return tareaRepository.findByEstado(estado);
    }

    // Elimina una tarea por su ID.

    public boolean eliminarTarea(String id) {
        if (tareaRepository.existsById(id)) {
            tareaRepository.deleteById(id);
            logger.info("Tarea con ID {} eliminada.", id);
            return true;
        }
        logger.warn("Intento de eliminar tarea que no existe con ID: {}", id);
        return false;
    }
}
