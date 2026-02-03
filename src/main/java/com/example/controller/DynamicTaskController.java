package com.example.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.scheduler.SchedulerService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class DynamicTaskController {

    private final SchedulerService schedulerService;

    /**
     * Add a new scheduled task instance dynamically with cron expression.
     * 
     * @param instanceId Unique ID for the task instance
     * @param cronExpression Cron expression format: second minute hour day month day-of-week.
     *                       Default runs every 5 minutes.
     *                       Examples: every 30 seconds, every 5 minutes, daily at 9 AM, daily at midnight.
     * @return Response with status
     */
    @GetMapping("/task")
    public Map<String, String> addTask(
            @RequestParam String userId,
            @RequestParam(defaultValue = "0 */5 * * * *") String cronExpression) {
        
        Map<String, String> response = new HashMap<>();
        try {
            schedulerService.addTask(userId, cronExpression);
            
            response.put("status", "success");
            response.put("message", "Task scheduled successfully");
            response.put("instanceId", userId);
            response.put("cronExpression", cronExpression);
        } catch (Exception e) {
            log.error("Failed to add task: {}", e.getMessage(), e);
            response.put("status", "error");
            response.put("message", e.getMessage());
        }
        return response;
    }
}

