package com.kaoqin.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class Teacher implements Serializable {
    private Long id;

    private Long userId;

    private String teacherCode;

    private Long departmentId;

    private String title;

    private LocalDateTime createTime;
}
