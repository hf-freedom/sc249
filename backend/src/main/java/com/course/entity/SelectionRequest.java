package com.course.entity;

import java.util.Date;

public class SelectionRequest {
    private String requestId;
    private String studentId;
    private String courseId;
    private Date submitTime;
    private RequestStatus status;
    private Date confirmDeadline;
    private Integer priorityScore;
    
    public enum RequestStatus {
        PENDING,
        PROCESSING,
        SUCCESS,
        FAILED,
        WAITLIST,
        CANCELLED,
        TIMEOUT
    }
    
    public SelectionRequest() {}
    
    public SelectionRequest(String requestId, String studentId, String courseId) {
        this.requestId = requestId;
        this.studentId = studentId;
        this.courseId = courseId;
        this.submitTime = new Date();
        this.status = RequestStatus.PENDING;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    public Date getSubmitTime() {
        return submitTime;
    }

    public void setSubmitTime(Date submitTime) {
        this.submitTime = submitTime;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public void setStatus(RequestStatus status) {
        this.status = status;
    }

    public Date getConfirmDeadline() {
        return confirmDeadline;
    }

    public void setConfirmDeadline(Date confirmDeadline) {
        this.confirmDeadline = confirmDeadline;
    }

    public Integer getPriorityScore() {
        return priorityScore;
    }

    public void setPriorityScore(Integer priorityScore) {
        this.priorityScore = priorityScore;
    }
}
