package com.kaoqin.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class Department implements Serializable {
    private Long id;

    private String deptCode;

    private String deptName;

    private Long parentId;

    private LocalDateTime createTime;
}
