package com.kaoqin.controller;

import com.kaoqin.dto.ApiResponse;
import com.kaoqin.entity.RfidDevice;
import com.kaoqin.mapper.RfidDeviceMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/devices")
public class DeviceController {

    @Autowired
    private RfidDeviceMapper deviceMapper;

    @GetMapping("/list")
    public ApiResponse<List<RfidDevice>> getDeviceList() {
        List<RfidDevice> devices = deviceMapper.selectList();
        return ApiResponse.success(devices);
    }

    @GetMapping("/{id}")
    public ApiResponse<RfidDevice> getDeviceById(@PathVariable Long id) {
        RfidDevice device = deviceMapper.selectById(id);
        return ApiResponse.success(device);
    }

    @PostMapping
    public ApiResponse<?> saveDevice(@RequestBody RfidDevice device) {
        try {
            if (device.getId() == null) {
                device.setCreateTime(LocalDateTime.now());
                deviceMapper.insert(device);
            } else {
                deviceMapper.updateById(device);
            }
            return ApiResponse.success("保存成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ApiResponse<?> deleteDevice(@PathVariable Long id) {
        try {
            deviceMapper.deleteById(id);
            return ApiResponse.success("删除成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/status")
    public ApiResponse<?> updateDeviceStatus(@PathVariable Long id, @RequestParam Integer status) {
        try {
            RfidDevice device = deviceMapper.selectById(id);
            if (device != null) {
                device.setStatus(status);
                deviceMapper.updateById(device);
            }
            return ApiResponse.success("状态更新成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
