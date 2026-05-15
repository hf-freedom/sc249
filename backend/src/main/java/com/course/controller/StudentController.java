package com.course.controller;

import com.course.dto.Result;
import com.course.entity.*;
import com.course.service.CourseSelectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/student")
@CrossOrigin(origins = "*")
public class StudentController {
    
    @Autowired
    private CourseSelectionService courseSelectionService;
    
    @GetMapping("/list")
    public Result<List<Student>> getStudentList() {
        return Result.success(courseSelectionService.getAllStudents());
    }
    
    @GetMapping("/{studentId}")
    public Result<Student> getStudentById(@PathVariable String studentId) {
        Student student = courseSelectionService.getStudentById(studentId);
        if (student == null) {
            return Result.error("学生不存在");
        }
        return Result.success(student);
    }
    
    @GetMapping("/{studentId}/courses")
    public Result<List<StudentCourse>> getStudentCourses(@PathVariable String studentId) {
        return Result.success(courseSelectionService.getStudentCourses(studentId));
    }
    
    @GetMapping("/{studentId}/requests")
    public Result<List<SelectionRequest>> getStudentRequests(@PathVariable String studentId) {
        return Result.success(courseSelectionService.getRequestsByStudentId(studentId));
    }
    
    @PostMapping("/select")
    public Result<SelectionRequest> selectCourse(
            @RequestParam String studentId,
            @RequestParam String courseId) {
        try {
            SelectionRequest request = courseSelectionService.submitSelectionRequest(studentId, courseId);
            return Result.success("选课申请提交成功", request);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping("/cancel")
    public Result<Boolean> cancelSelection(
            @RequestParam String studentId,
            @RequestParam String courseId) {
        boolean success = courseSelectionService.cancelSelection(studentId, courseId);
        if (success) {
            return Result.success("退课成功", true);
        }
        return Result.error("退课失败");
    }
}
