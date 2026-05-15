package com.kaoqin.controller;

import com.kaoqin.dto.ApiResponse;
import com.kaoqin.entity.LeaveApply;
import com.kaoqin.service.LeaveService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leave")
public class LeaveController {

    @Autowired
    private LeaveService leaveService;

    @GetMapping("/page")
    public ApiResponse<java.util.Map<String, Object>> getLeavePage(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Long teacherId,
            @RequestParam(required = false) String status) {
        List<LeaveApply> leaves = leaveService.getLeaves(pageNum, pageSize, studentId, teacherId, status);
        List<LeaveApply> allLeaves = leaveService.getLeaves(1, Integer.MAX_VALUE, studentId, teacherId, status);
        
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("records", leaves);
        result.put("total", allLeaves.size());
        
        return ApiResponse.success(result);
    }

    @GetMapping("/{id}")
    public ApiResponse<LeaveApply> getLeaveById(@PathVariable Long id) {
        LeaveApply leave = leaveService.getLeaveById(id);
        return ApiResponse.success(leave);
    }

    @GetMapping("/student/{studentId}")
    public ApiResponse<List<LeaveApply>> getLeavesByStudent(@PathVariable Long studentId) {
        List<LeaveApply> leaves = leaveService.getLeavesByStudentId(studentId);
        return ApiResponse.success(leaves);
    }

    @GetMapping("/pending/teacher/{teacherId}")
    public ApiResponse<List<LeaveApply>> getPendingLeavesByTeacher(@PathVariable Long teacherId) {
        List<LeaveApply> leaves = leaveService.getPendingLeavesByTeacherId(teacherId);
        return ApiResponse.success(leaves);
    }

    @PostMapping
    public ApiResponse<?> saveLeave(@RequestBody LeaveApply leave) {
        try {
            leaveService.saveLeave(leave);
            return ApiResponse.success("请假申请提交成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/approve")
    public ApiResponse<?> approveLeave(
            @PathVariable Long id,
            @RequestParam(required = false) Long teacherId,
            @RequestParam(required = false) String comment) {
        try {
            leaveService.approveLeave(id, teacherId, comment);
            return ApiResponse.success("请假已批准", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/reject")
    public ApiResponse<?> rejectLeave(
            @PathVariable Long id,
            @RequestParam(required = false) Long teacherId,
            @RequestParam(required = false) String comment) {
        try {
            leaveService.rejectLeave(id, teacherId, comment);
            return ApiResponse.success("请假已拒绝", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ApiResponse<?> deleteLeave(@PathVariable Long id) {
        try {
            leaveService.deleteLeave(id);
            return ApiResponse.success("删除成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
