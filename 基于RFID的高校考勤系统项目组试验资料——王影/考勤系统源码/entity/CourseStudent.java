package com.kaoqin.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class CourseStudent implements Serializable {
    private Long id;

    private Long courseId;

    private Long studentId;

    private LocalDateTime createTime;
}
