package com.kaoqin.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class SysUser implements Serializable {
    private Long id;

    private String username;

    private String password;

    private String realName;

    private String role;

    private String rfidCard;

    private String studentNo;

    private String className;

    private String phone;

    private String email;

    private Long departmentId;

    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private String departmentName;
}
