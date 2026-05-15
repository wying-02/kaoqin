package com.kaoqin.mapper;

import com.kaoqin.entity.RfidDevice;

import java.util.List;

public interface RfidDeviceMapper {
    RfidDevice selectById(Long id);
    List<RfidDevice> selectList();
    void insert(RfidDevice device);
    void updateById(RfidDevice device);
    void deleteById(Long id);
}
