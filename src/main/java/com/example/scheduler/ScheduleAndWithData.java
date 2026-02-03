package com.example.scheduler;

import com.github.kagkarlsson.scheduler.task.helper.ScheduleAndData;
import com.github.kagkarlsson.scheduler.task.schedule.Schedule;

/**
 * This class is used to store the schedule and no data for the task. 
 * this is for each task instance (users), we can have different schedules.
 */
public class ScheduleAndWithData implements ScheduleAndData {
    
    private static final long serialVersionUID = 1L; // Required for Java serialization
    
    private final Schedule schedule;

    private final Object taskData;

    // Private no-arg constructor for deserialization (used by Java serialization)
    @SuppressWarnings("unused")
    private ScheduleAndWithData() {
        this(null, null);
    }

    /**
     * Constructor for creating schedule with cron expression.
     * Use Schedules.cron() to create cron schedules.
     * 
     * @param schedule Schedule instance (typically created with Schedules.cron())
     */
    public ScheduleAndWithData(Schedule schedule, Object taskData) {
        this.schedule = schedule;
        this.taskData = taskData;
    }

    @Override
    public Schedule getSchedule() {
        return schedule;
    }

    @Override
    public Object getData() {
        return taskData; 
    }
}
