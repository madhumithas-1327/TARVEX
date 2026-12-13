package com.tarvex.tarvex;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

@Service
public class ActivityLogService {

    private final ActivityLogRepository repository;

    public ActivityLogService(ActivityLogRepository repository) {
        this.repository = repository;
    }

    public void logActivity(String username, String action) {

        ActivityLog log = new ActivityLog();

        log.setUsername(username);
        log.setAction(action);
        log.setActivityTime(LocalDateTime.now());

        repository.save(log);
    }
}