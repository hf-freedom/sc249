package com.course.controller;

import com.course.dto.Result;
import com.course.service.CourseSelectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/teacher")
@CrossOrigin(origins = "*")
public class TeacherController {
    
    @Autowired
    private CourseSelectionService courseSelectionService;
    
    @PostMapping("/adjust-capacity")
    public Result<Void> adjustCourseCapacity(
            @RequestParam String courseId,
            @RequestParam Integer newCapacity) {
        try {
            courseSelectionService.adjustCourseCapacity(courseId, newCapacity);
            return Result.success("课程容量调整成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
