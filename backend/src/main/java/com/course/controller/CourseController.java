package com.course.controller;

import com.course.dto.Result;
import com.course.entity.*;
import com.course.service.CourseSelectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/course")
@CrossOrigin(origins = "*")
public class CourseController {
    
    @Autowired
    private CourseSelectionService courseSelectionService;
    
    @GetMapping("/list")
    public Result<List<Course>> getCourseList() {
        return Result.success(courseSelectionService.getAllCourses());
    }
    
    @GetMapping("/{courseId}")
    public Result<Course> getCourseById(@PathVariable String courseId) {
        Course course = courseSelectionService.getCourseById(courseId);
        if (course == null) {
            return Result.error("课程不存在");
        }
        return Result.success(course);
    }
    
    @GetMapping("/statistics")
    public Result<List<Map<String, Object>>> getCourseStatistics() {
        return Result.success(courseSelectionService.getCourseStatistics());
    }
    
    @GetMapping("/waitlist/{courseId}")
    public Result<List<SelectionRequest>> getWaitlist(@PathVariable String courseId) {
        return Result.success(courseSelectionService.getWaitlistByCourseId(courseId));
    }
}
