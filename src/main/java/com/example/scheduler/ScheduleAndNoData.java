package com.example.scheduler;

import com.github.kagkarlsson.scheduler.task.helper.ScheduleAndData;
import com.github.kagkarlsson.scheduler.task.schedule.Schedule;

/**
 * This class is used to store the schedule and no data for the task. 
 * This is for each task instance (users), we can have different schedules.
 * 
 * Note: Schedule objects require Java serialization, not JSON serialization.
 */
public class ScheduleAndNoData implements ScheduleAndData {
    
    private static final long serialVersionUID = 1L;
    
    private final Schedule schedule; // Non-final for proper Java deserialization

    // Private no-arg constructor for deserialization (required for Java serialization)
    @SuppressWarnings("unused")
    private ScheduleAndNoData() {
       this(null);
    }

    /**
     * Constructor for creating schedule with cron expression.
     * Use Schedules.cron() to create cron schedules.
     * 
     * @param schedule Schedule instance (typically created with Schedules.cron())
     */
    public ScheduleAndNoData(Schedule schedule) {
        this.schedule = schedule;
    }

    @Override
    public Schedule getSchedule() {
        return schedule;
    }

    @Override
    public Object getData() {
        return null; // No additional data needed
    }
}
