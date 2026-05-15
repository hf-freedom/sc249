package com.course.service;

import com.course.entity.*;
import com.course.storage.DataStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class CourseSelectionService {
    
    @Autowired
    private DataStorage dataStorage;
    
    @Value("${course.max-daily-selections:10}")
    private int maxDailySelections;
    
    public List<Course> getAllCourses() {
        return new ArrayList<>(dataStorage.courses.values());
    }
    
    public List<Student> getAllStudents() {
        return new ArrayList<>(dataStorage.students.values());
    }
    
    public Student getStudentById(String studentId) {
        return dataStorage.students.get(studentId);
    }
    
    public Course getCourseById(String courseId) {
        return dataStorage.courses.get(courseId);
    }
    
    public List<SelectionRequest> getRequestsByStudentId(String studentId) {
        return dataStorage.requests.values().stream()
                .filter(r -> r.getStudentId().equals(studentId))
                .collect(Collectors.toList());
    }
    
    public List<StudentCourse> getStudentCourses(String studentId) {
        return dataStorage.studentCourses.stream()
                .filter(sc -> sc.getStudentId().equals(studentId))
                .collect(Collectors.toList());
    }
    
    public List<SelectionRequest> getWaitlistByCourseId(String courseId) {
        return dataStorage.waitlist.getOrDefault(courseId, new ArrayList<>());
    }
    
    public synchronized SelectionRequest submitSelectionRequest(String studentId, String courseId) {
        Student student = dataStorage.students.get(studentId);
        Course course = dataStorage.courses.get(courseId);
        
        if (student == null || course == null) {
            throw new RuntimeException("学生或课程不存在");
        }
        
        String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        Map<String, Integer> studentDailyCount = dataStorage.dailySelectionCount
                .computeIfAbsent(studentId, k -> new ConcurrentHashMap<>());
        int todayCount = studentDailyCount.getOrDefault(today, 0);
        if (todayCount >= maxDailySelections) {
            throw new RuntimeException("今日选课次数已达上限");
        }
        
        boolean hasCompletedPrerequisites = true;
        List<String> missingPrerequisites = new ArrayList<>();
        for (String prerequisiteId : course.getPrerequisites()) {
            if (!student.getCompletedCourses().contains(prerequisiteId)) {
                hasCompletedPrerequisites = false;
                missingPrerequisites.add(prerequisiteId);
            }
        }
        if (!hasCompletedPrerequisites) {
            throw new RuntimeException("未完成先修课程: " + String.join(", ", missingPrerequisites));
        }
        
        List<StudentCourse> currentCourses = dataStorage.studentCourses.stream()
                .filter(sc -> sc.getStudentId().equals(studentId))
                .collect(Collectors.toList());
        for (StudentCourse sc : currentCourses) {
            Course selectedCourse = dataStorage.courses.get(sc.getCourseId());
            if (selectedCourse != null && selectedCourse.getTimeSlot().equals(course.getTimeSlot())) {
                throw new RuntimeException("课程时间冲突: 已选" + selectedCourse.getCourseName() + "在" + course.getTimeSlot());
            }
        }
        
        boolean alreadyInQueue = dataStorage.requests.values().stream()
                .anyMatch(r -> r.getStudentId().equals(studentId) 
                        && r.getCourseId().equals(courseId)
                        && (r.getStatus() == SelectionRequest.RequestStatus.PENDING
                        || r.getStatus() == SelectionRequest.RequestStatus.WAITLIST));
        if (alreadyInQueue) {
            throw new RuntimeException("已在选课队列中");
        }
        
        studentDailyCount.put(today, todayCount + 1);
        
        SelectionRequest request = new SelectionRequest(
                "REQ" + System.currentTimeMillis(),
                studentId,
                courseId
        );
        request.setPriorityScore(calculatePriorityScore(student));
        
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.MINUTE, 30);
        request.setConfirmDeadline(calendar.getTime());
        
        dataStorage.requests.put(request.getRequestId(), request);
        
        processRequest(request);
        
        return request;
    }
    
    private int calculatePriorityScore(Student student) {
        int score = 0;
        score += (2025 - student.getGrade()) * 100;
        if ("计算机科学".equals(student.getMajor())) {
            score += 50;
        } else if ("软件工程".equals(student.getMajor())) {
            score += 40;
        }
        return score;
    }
    
    private void processRequest(SelectionRequest request) {
        Course course = dataStorage.courses.get(request.getCourseId());
        
        if (course.getRemainingCapacity() > 0) {
            course.setRemainingCapacity(course.getRemainingCapacity() - 1);
            request.setStatus(SelectionRequest.RequestStatus.SUCCESS);
            
            StudentCourse studentCourse = new StudentCourse(
                    request.getStudentId(),
                    request.getCourseId()
            );
            dataStorage.studentCourses.add(studentCourse);
        } else {
            request.setStatus(SelectionRequest.RequestStatus.WAITLIST);
            List<SelectionRequest> courseWaitlist = dataStorage.waitlist
                    .computeIfAbsent(request.getCourseId(), k -> new ArrayList<>());
            courseWaitlist.add(request);
            sortWaitlist(courseWaitlist);
        }
    }
    
    private void sortWaitlist(List<SelectionRequest> waitlist) {
        waitlist.sort((r1, r2) -> {
            int scoreCompare = r2.getPriorityScore().compareTo(r1.getPriorityScore());
            if (scoreCompare != 0) {
                return scoreCompare;
            }
            return r1.getSubmitTime().compareTo(r2.getSubmitTime());
        });
    }
    
    public synchronized boolean cancelSelection(String studentId, String courseId) {
        StudentCourse toRemove = dataStorage.studentCourses.stream()
                .filter(sc -> sc.getStudentId().equals(studentId) && sc.getCourseId().equals(courseId))
                .findFirst()
                .orElse(null);
        
        if (toRemove != null) {
            dataStorage.studentCourses.remove(toRemove);
            
            Course course = dataStorage.courses.get(courseId);
            if (course != null) {
                course.setRemainingCapacity(course.getRemainingCapacity() + 1);
                processWaitlist(courseId);
            }
            return true;
        }
        
        SelectionRequest request = dataStorage.requests.values().stream()
                .filter(r -> r.getStudentId().equals(studentId) 
                        && r.getCourseId().equals(courseId)
                        && r.getStatus() == SelectionRequest.RequestStatus.WAITLIST)
                .findFirst()
                .orElse(null);
        
        if (request != null) {
            request.setStatus(SelectionRequest.RequestStatus.CANCELLED);
            List<SelectionRequest> courseWaitlist = dataStorage.waitlist.get(courseId);
            if (courseWaitlist != null) {
                courseWaitlist.removeIf(r -> r.getRequestId().equals(request.getRequestId()));
            }
            return true;
        }
        
        return false;
    }
    
    private void processWaitlist(String courseId) {
        List<SelectionRequest> courseWaitlist = dataStorage.waitlist.get(courseId);
        if (courseWaitlist == null || courseWaitlist.isEmpty()) {
            return;
        }
        
        Course course = dataStorage.courses.get(courseId);
        
        Iterator<SelectionRequest> iterator = courseWaitlist.iterator();
        while (iterator.hasNext() && course.getRemainingCapacity() > 0) {
            SelectionRequest waitlistedRequest = iterator.next();
            if (waitlistedRequest.getStatus() == SelectionRequest.RequestStatus.WAITLIST) {
                Student student = dataStorage.students.get(waitlistedRequest.getStudentId());
                if (student != null) {
                    boolean hasConflict = dataStorage.studentCourses.stream()
                            .filter(sc -> sc.getStudentId().equals(student.getStudentId()))
                            .anyMatch(sc -> {
                                Course selected = dataStorage.courses.get(sc.getCourseId());
                                return selected != null && selected.getTimeSlot().equals(course.getTimeSlot());
                            });
                    
                    if (!hasConflict) {
                        course.setRemainingCapacity(course.getRemainingCapacity() - 1);
                        waitlistedRequest.setStatus(SelectionRequest.RequestStatus.SUCCESS);
                        
                        StudentCourse studentCourse = new StudentCourse(
                                waitlistedRequest.getStudentId(),
                                courseId
                        );
                        dataStorage.studentCourses.add(studentCourse);
                        iterator.remove();
                    }
                }
            }
        }
    }
    
    public synchronized void adjustCourseCapacity(String courseId, int newCapacity) {
        Course course = dataStorage.courses.get(courseId);
        if (course == null) {
            throw new RuntimeException("课程不存在");
        }
        
        long enrolledCount = dataStorage.studentCourses.stream()
                .filter(sc -> sc.getCourseId().equals(courseId))
                .count();
        
        if (newCapacity < enrolledCount) {
            throw new RuntimeException("新容量不能小于已选人数: " + enrolledCount);
        }
        
        int oldCapacity = course.getCapacity();
        course.setCapacity(newCapacity);
        course.setRemainingCapacity(newCapacity - (int)enrolledCount);
        
        if (newCapacity > oldCapacity) {
            processWaitlist(courseId);
        }
    }
    
    public void cleanupTimeoutRequests() {
        Date now = new Date();
        for (SelectionRequest request : dataStorage.requests.values()) {
            if (request.getStatus() == SelectionRequest.RequestStatus.PENDING
                    && request.getConfirmDeadline() != null
                    && now.after(request.getConfirmDeadline())) {
                request.setStatus(SelectionRequest.RequestStatus.TIMEOUT);
            }
        }
    }
    
    public List<Map<String, Object>> getCourseStatistics() {
        List<Map<String, Object>> statistics = new ArrayList<>();
        for (Course course : dataStorage.courses.values()) {
            Map<String, Object> stats = new HashMap<>();
            stats.put("courseId", course.getCourseId());
            stats.put("courseName", course.getCourseName());
            stats.put("capacity", course.getCapacity());
            stats.put("remaining", course.getRemainingCapacity());
            stats.put("waitlistCount", dataStorage.waitlist.getOrDefault(course.getCourseId(), new ArrayList<>()).size());
            statistics.add(stats);
        }
        return statistics;
    }
}
