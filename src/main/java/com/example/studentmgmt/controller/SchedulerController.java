package com.example.studentmgmt.controller;

import com.example.studentmgmt.scheduler.StudentImportScheduler;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST controller to monitor and control the student import scheduler.
 */
@RestController
@RequestMapping("/api/scheduler")
public class SchedulerController {

    private final StudentImportScheduler scheduler;

    public SchedulerController(StudentImportScheduler scheduler) {
        this.scheduler = scheduler;
    }

    /**
     * Get current scheduler status and progress
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getStatus() {
        Map<String, Object> status = Map.of(
            "enabled", scheduler.isEnabled(),
            "totalStudents", scheduler.getTotalStudents(),
            "currentIndex", scheduler.getCurrentIndex(),
            "progress", scheduler.getProgress(),
            "percentComplete", (scheduler.getCurrentIndex() * 100.0 / scheduler.getTotalStudents())
        );
        return ResponseEntity.ok(status);
    }

    /**
     * Reset scheduler to start from beginning
     */
    @PostMapping("/reset")
    public ResponseEntity<Map<String, String>> reset() {
        scheduler.reset();
        return ResponseEntity.ok(Map.of(
            "message", "Scheduler reset to beginning",
            "progress", scheduler.getProgress()
        ));
    }
}
