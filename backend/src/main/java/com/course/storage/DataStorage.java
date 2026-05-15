package com.course.storage;

import com.course.entity.*;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class DataStorage {
    public final Map<String, Student> students = new ConcurrentHashMap<>();
    public final Map<String, Course> courses = new ConcurrentHashMap<>();
    public final Map<String, Teacher> teachers = new ConcurrentHashMap<>();
    public final Map<String, SelectionRequest> requests = new ConcurrentHashMap<>();
    public final List<StudentCourse> studentCourses = new CopyOnWriteArrayList<>();
    public final Map<String, Map<String, Integer>> dailySelectionCount = new ConcurrentHashMap<>();
    public final Map<String, List<SelectionRequest>> waitlist = new ConcurrentHashMap<>();
    
    public DataStorage() {
        initData();
    }
    
    private void initData() {
        teachers.put("T001", new Teacher("T001", "张教授"));
        teachers.put("T002", new Teacher("T002", "李教授"));
        teachers.put("T003", new Teacher("T003", "王教授"));
        
        Course course1 = new Course("C001", "高等数学", "T001", "张教授", 30, 3, "周一1-2节", "教学楼A101");
        Course course2 = new Course("C002", "线性代数", "T001", "张教授", 25, 2, "周二3-4节", "教学楼A102");
        Course course3 = new Course("C003", "Java程序设计", "T002", "李教授", 40, 3, "周三5-6节", "教学楼B201");
        Course course4 = new Course("C004", "数据结构", "T002", "李教授", 30, 3, "周四7-8节", "教学楼B202");
        Course course5 = new Course("C005", "人工智能导论", "T003", "王教授", 20, 2, "周五1-2节", "教学楼C301");
        
        course3.getPrerequisites().add("C001");
        course4.getPrerequisites().add("C002");
        course4.getPrerequisites().add("C003");
        course5.getPrerequisites().add("C004");
        
        courses.put("C001", course1);
        courses.put("C002", course2);
        courses.put("C003", course3);
        courses.put("C004", course4);
        courses.put("C005", course5);
        
        Student student1 = new Student("S001", "张三", 2023, "计算机科学");
        Student student2 = new Student("S002", "李四", 2022, "计算机科学");
        Student student3 = new Student("S003", "王五", 2021, "软件工程");
        Student student4 = new Student("S004", "赵六", 2023, "软件工程");
        
        student2.getCompletedCourses().add("C001");
        student2.getCompletedCourses().add("C002");
        student3.getCompletedCourses().add("C001");
        student3.getCompletedCourses().add("C002");
        student3.getCompletedCourses().add("C003");
        
        students.put("S001", student1);
        students.put("S002", student2);
        students.put("S003", student3);
        students.put("S004", student4);
    }
}
