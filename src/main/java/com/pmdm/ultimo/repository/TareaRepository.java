package com.pmdm.ultimo.repository;

import com.pmdm.ultimo.model.Tarea;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TareaRepository extends MongoRepository<Tarea, String> {

    // Buscar tareas por estado
    List<Tarea> findByEstado(String estado);

    // Buscar tareas por título (búsqueda parcial, ignorando mayúsculas)
    List<Tarea> findByTituloContainingIgnoreCase(String titulo);
}
