package com.course.scheduler;

import com.course.service.CourseSelectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class CourseCleanupScheduler {
    
    @Autowired
    private CourseSelectionService courseSelectionService;
    
    @Scheduled(fixedRateString = "${course.scheduler.cleanup-interval:60000}")
    public void cleanupTimeoutRequests() {
        courseSelectionService.cleanupTimeoutRequests();
    }
}
