package com.pmdm.ultimo.controller;

import com.pmdm.ultimo.model.Tarea;
import com.pmdm.ultimo.service.TareaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/tareas")
public class TareaController {

    @Autowired
    private TareaService tareaService;

     // POST /api/tareas
     // Crea una nueva tarea y lanza su procesamiento en segundo plano.
    @PostMapping
    public ResponseEntity<Tarea> crearTarea(@RequestBody Tarea tarea) {
        Tarea nuevaTarea = tareaService.crearTarea(tarea);
        return new ResponseEntity<>(nuevaTarea, HttpStatus.CREATED);
    }

    //GET /api/tareas
    //Retorna todas las tareas. Opcionalmente filtra por estado.
    // Ejemplo: GET /api/tareas?estado=COMPLETADA

    @GetMapping
    public ResponseEntity<List<Tarea>> obtenerTareas(
            @RequestParam(required = false) String estado) {
        List<Tarea> tareas;
        if (estado != null && !estado.isEmpty()) {
            tareas = tareaService.obtenerTareasPorEstado(estado.toUpperCase());
        } else {
            tareas = tareaService.obtenerTodasLasTareas();
        }
        return ResponseEntity.ok(tareas);
    }


    // GET /api/tareas/{id}
    // Retorna una tarea específica por su ID.

    @GetMapping("/{id}")
    public ResponseEntity<Tarea> obtenerTareaPorId(@PathVariable String id) {
        Optional<Tarea> tarea = tareaService.obtenerTareaPorId(id);
        return tarea
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

     // DELETE /api/tareas/{id}
     // Elimina una tarea por su ID.

    @DeleteMapping("/{id}")
    public ResponseEntity<String> eliminarTarea(@PathVariable String id) {
        boolean eliminada = tareaService.eliminarTarea(id);
        if (eliminada) {
            return ResponseEntity.ok("Tarea con ID " + id + " eliminada correctamente.");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("No se encontró la tarea con ID: " + id);
        }
    }
}
