package com.example.scheduler;

import java.time.Instant;

import org.springframework.stereotype.Component;

import com.github.kagkarlsson.scheduler.task.TaskDescriptor;
import com.github.kagkarlsson.scheduler.task.helper.RecurringTaskWithPersistentSchedule;
import com.github.kagkarlsson.scheduler.task.helper.Tasks;

import lombok.extern.slf4j.Slf4j;

/**
 * Example recurring task with persistent schedule.
 * This task uses RecurringTaskWithPersistentSchedule to allow multiple
 * instances
 * with different schedules stored in the database.
 * 
 * Based on:
 * https://github.com/kagkarlsson/db-scheduler/blob/master/examples/features/src/main/java/com/github/kagkarlsson/examples/RecurringTaskWithPersistentScheduleMain.java
 */
@Slf4j
@Component
public class ExampleRecurringTask {

    /**
     * Task descriptor for the example recurring task.
     * Defines the task name and data type.
     */
    public static final TaskDescriptor<ScheduleAndNoData> PRINT_TASK = TaskDescriptor.of("print-recurring-task",
            ScheduleAndNoData.class);

    /**
     * Creates a recurring task with persistent schedule.
     * The schedule is stored in the task instance data, allowing different
     * instances to have different schedules.
     * 
     * @return RecurringTaskWithPersistentSchedule instance
     */
    public RecurringTaskWithPersistentSchedule<ScheduleAndNoData> createPrintTask() {
        return Tasks.recurringWithPersistentSchedule(PRINT_TASK)
                .execute((taskInstance, ctx) -> {
                    log.info("Instance: '{}' ran using persistent schedule: {} at {}",
                            taskInstance.getId(),
                            Instant.now());
                    // Add your task logic here
                    performPrintLogic(taskInstance.getId());
                });
    }

    /**
     * Example task logic - replace with your actual business logic.
     * 
     * @param instanceId The ID of the task instance being executed
     */
    private void performPrintLogic(String instanceId) {
        log.debug("Performing PRINT logic for instance: {}", instanceId);
        // Example: Process data, send notifications, cleanup, etc.
    }

}
