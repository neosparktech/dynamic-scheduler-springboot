package com.example.scheduler;

import java.time.Duration;
import java.util.concurrent.ExecutorService;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import com.github.kagkarlsson.scheduler.Scheduler;
import com.github.kagkarlsson.scheduler.serializer.GsonSerializer;
import com.github.kagkarlsson.scheduler.serializer.JavaSerializer;
import com.github.kagkarlsson.scheduler.serializer.SerializerWithFallbackDeserializers;
import com.github.kagkarlsson.scheduler.task.helper.RecurringTaskWithPersistentSchedule;
import com.github.kagkarlsson.scheduler.task.schedule.Schedules;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;

/**
 * Service class that initializes and manages the db-scheduler.
 * Uses RecurringTaskWithPersistentSchedule to allow multiple task instances
 * with different schedules stored in the database.
 * 
 * Based on: https://github.com/kagkarlsson/db-scheduler/blob/master/examples/features/src/main/java/com/github/kagkarlsson/examples/RecurringTaskWithPersistentScheduleMain.java
 */
@Slf4j
@Component
public class SchedulerService {

    private final DataSource dataSource;
    private final ExecutorService executorService;
    private final ExampleRecurringTask exampleRecurringTask;
    private Scheduler scheduler;

    public SchedulerService(
            DataSource dataSource,
            @Qualifier("schedulerExecutorService") ExecutorService executorService,
            ExampleRecurringTask exampleRecurringTask) {
        this.dataSource = dataSource;
        this.executorService = executorService;
        this.exampleRecurringTask = exampleRecurringTask;
    }

    /**
     * Initializes the scheduler with recurring task that has persistent schedule.
     * This method is called after dependency injection is complete.
     * 
     * The schedule is stored in the task instance data, allowing different
     * instances to have different schedules.
     */
    @PostConstruct
    public void initializeScheduler() {
        log.info("Initializing db-scheduler with persistent schedule...");

        try {
            // Create the recurring task with persistent schedule
            RecurringTaskWithPersistentSchedule<ScheduleAndNoData> task = 
                    exampleRecurringTask.createPrintTask();

            // Build and configure the scheduler
            scheduler = Scheduler.create(dataSource, task)
                    .executorService(executorService)
                    .threads(2) // Number of threads for task execution
                    .pollingInterval(Duration.ofSeconds(10)) // How often to check for due tasks
                    .shutdownMaxWait(Duration.ofMinutes(2)) // Max wait time on shutdown
                    .registerShutdownHook() // Register JVM shutdown hook
                    .deleteUnresolvedAfter(Duration.ofDays(1)) // Clean up unresolved tasks after 1 day
                    .serializer(new SerializerWithFallbackDeserializers(new GsonSerializer(), new JavaSerializer())) // User Json to serialize and deserialize the schedule and data
                    .build();

            // Start the scheduler
            scheduler.start();
            Thread.sleep(2_000);

            log.info("db-scheduler started successfully");

            // Schedule task instances with different schedules
           // scheduleTaskInstances();
        } catch (Exception e) {
            log.error("Failed to initialize db-scheduler", e);
            throw new RuntimeException("Scheduler initialization failed", e);
        }
    }

    /**
     * Schedules task instances with different cron schedules.
     * Each instance can have its own cron schedule stored in the database.
     * 
     * Cron format: "second minute hour day month day-of-week"
     */
    private void scheduleTaskInstances() {
        log.info("Scheduling task instances...");

        // Instance 1: runs every 30 seconds (cron: "*/30 * * * * *")
        scheduler.schedule(
            ExampleRecurringTask.PRINT_TASK
                .instance("user-1")
                .data(new ScheduleAndNoData(Schedules.cron("*/30 * * * * *")))
                .scheduledAccordingToData()
        );
        log.info("Scheduled instance-1 with cron: */30 * * * * * (every 30 seconds)");

        // Instance 2: runs every 2 minutes (cron: "0 */2 * * * *")
        scheduler.schedule(
            ExampleRecurringTask.PRINT_TASK
                .instance("user-2")
                .data(new ScheduleAndNoData(Schedules.cron("0 */2 * * * *")))
                .scheduledAccordingToData()
        );
        log.info("Scheduled instance-2 with cron: 0 */2 * * * * (every 2 minutes)");
    
        // Schedule email task instance with different schedule
        scheduler.schedule(
            ExampleRecurringTask.PRINT_TASK
                .instance("user-3")
                .data(new ScheduleAndNoData(Schedules.cron("0 */2 * * * *")))
                .scheduledAccordingToData()
        );
        log.info("Scheduled email task instance with cron: 0 */2 * * * * (every 2 minutes)");
    }

    /**
     * Gracefully shuts down the scheduler.
     * This method is called before the application context is destroyed.
     */
    @PreDestroy
    public void shutdownScheduler() {
        if (scheduler != null) {
            log.info("Shutting down db-scheduler...");
            scheduler.stop();
            log.info("db-scheduler shut down successfully");
        }
    }


    public void addTask(String userId, String cronExpression) {
        scheduler.schedule(
            ExampleRecurringTask.PRINT_TASK
                .instance(userId)
                .data(new ScheduleAndNoData(Schedules.cron(cronExpression)))
                .scheduledAccordingToData()
        );
        log.info("Added task instance: {} with cron: {}", userId, cronExpression);
    }

    /**
     * Get the scheduler instance (for advanced usage).
     * 
     * @return Scheduler instance
     */
    public Scheduler getScheduler() {
        return scheduler;
    }
}
