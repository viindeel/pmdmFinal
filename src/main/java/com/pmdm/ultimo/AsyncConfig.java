package com.pmdm.ultimo;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import java.util.concurrent.Executor;

@Configuration
@EnableAsync
public class AsyncConfig {

    @Bean(name = "taskExecutor")
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor(); // Crea el pool de hilos
        executor.setCorePoolSize(4);        // Mínimo de hilos siempre activos
        executor.setMaxPoolSize(8);         // Máximo de hilos en picos de carga
        executor.setQueueCapacity(100);     // Tareas en espera si todos los hilos están ocupados
        executor.setThreadNamePrefix("TareaWorker-"); // Nombre de los hilos en los logs
        executor.initialize();              // Aplica la configuración e inicia el pool
        return executor;                    // Registra el pool como bean de Spring
    }
}