package com.kaoqin.entity;

import lombok.Data;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class LeaveApply implements Serializable {
    private Long id;
    private Long studentId;
    private Long courseId;
    private Long teacherId;
    private String leaveType;
    private LocalDate startDate;
    private LocalDate endDate;
    private String reason;
    private String status;
    private String approveComment;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private LocalDateTime approveTime;
    private String studentName;
    private String studentNo;
    private String courseName;
    private String teacherName;
}
