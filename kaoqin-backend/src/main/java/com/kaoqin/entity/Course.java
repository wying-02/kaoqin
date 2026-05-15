package com.kaoqin.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class Course implements Serializable {
    private Long id;

    private String courseCode;

    private String courseName;

    private Long teacherId;

    private String classroom;

    private Integer weekDay;

    private String startTime;

    private String endTime;

    private String semester;

    private String weeks;

    private Integer status;

    private LocalDateTime createTime;

    private String teacherName;
}
