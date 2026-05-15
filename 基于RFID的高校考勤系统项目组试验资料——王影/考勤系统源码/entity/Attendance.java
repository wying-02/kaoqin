package com.kaoqin.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class Attendance implements Serializable {
    private Long id;

    private Long courseId;

    private Long studentId;

    private String rfidCard;

    private Integer weekNo;

    private LocalDate attendanceDate;

    private LocalDateTime attendanceTime;

    private String attendanceType;

    private String status;

    private LocalDateTime createTime;

    private String studentName;
    private String studentNo;
    private String className;
    private String courseName;
}
