package com.example.scheduler;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import lombok.extern.slf4j.Slf4j;

/**
 * Configuration class for db-scheduler.
 * Sets up the executor service and scheduler bean.
 */
@Slf4j
@Configuration
public class SchedulerConfig {

    private static final AtomicInteger threadCounter = new AtomicInteger(1);

    /**
     * Creates a dedicated thread pool executor for scheduler tasks.
     * Limited to 2 threads to prevent scheduler tasks from consuming application resources.
     */
    @Bean(name = "schedulerExecutorService", destroyMethod = "shutdown")
    public ExecutorService schedulerExecutorService() {
        log.info("Creating dedicated thread pool for scheduler with 2 threads");

        ExecutorService executorService = Executors.newFixedThreadPool(2, r -> {
            Thread thread = new Thread(r);
            thread.setName("scheduler-worker-" + threadCounter.getAndIncrement());
            thread.setDaemon(false); // Non-daemon to complete tasks on shutdown
            return thread;
        });

        log.info("Scheduler thread pool created successfully");
        return executorService;
    }
}
