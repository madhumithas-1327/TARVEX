package com.tarvex.tarvex;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ActivityLogController {

    private final ActivityLogRepository repository;

    public ActivityLogController(ActivityLogRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/api/activity-logs")
    public List<ActivityLog> getActivityLogs() {
        return repository.findAllByOrderByActivityTimeDesc();
    }
}