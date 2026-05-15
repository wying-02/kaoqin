package com.kaoqin.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class RfidDevice implements Serializable {
    private Long id;

    private String deviceCode;

    private String deviceName;

    private String deviceType;

    private String location;

    private String classroom;

    private String apiUrl;

    private Integer status;

    private LocalDateTime lastHeartbeat;

    private LocalDateTime createTime;
}
