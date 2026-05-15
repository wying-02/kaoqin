package com.kaoqin.mapper;

import com.kaoqin.entity.LeaveApply;

import java.util.List;

public interface LeaveApplyMapper {
    LeaveApply selectById(Long id);
    List<LeaveApply> selectList();
    void insert(LeaveApply leaveApply);
    void updateById(LeaveApply leaveApply);
    void deleteById(Long id);
    List<LeaveApply> selectByStudentId(Long studentId);
    List<LeaveApply> selectByCourseId(Long courseId);
    List<LeaveApply> selectByStatus(String status);
}
