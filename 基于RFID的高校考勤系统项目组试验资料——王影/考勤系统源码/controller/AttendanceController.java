package com.kaoqin.controller;

//import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.kaoqin.dto.ApiResponse;
import com.kaoqin.entity.Attendance;
import com.kaoqin.service.AttendanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    @Autowired
    private AttendanceService attendanceService;

    @PostMapping("/rfid")
    public ApiResponse<?> recordAttendanceByRfid(
            @RequestParam Long courseId,
            @RequestParam String rfidCard,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime attendanceTime) {
        try {
            if (attendanceTime == null) {
                attendanceTime = LocalDateTime.now();
            }
            attendanceService.recordAttendance(courseId, rfidCard, attendanceTime);
            return ApiResponse.success("考勤记录成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/student")
    public ApiResponse<?> recordAttendanceByStudentNo(
            @RequestParam Long courseId,
            @RequestParam String studentNo,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime attendanceTime) {
        try {
            if (attendanceTime == null) {
                attendanceTime = LocalDateTime.now();
            }
            attendanceService.recordAttendanceByStudentNo(courseId, studentNo, attendanceTime);
            return ApiResponse.success("考勤记录成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/manual")
    public ApiResponse<?> manualAttendance(
            @RequestParam Long courseId,
            @RequestParam Long studentId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date,
            @RequestParam String status) {
        try {
            attendanceService.manualAttendance(courseId, studentId, date, status);
            return ApiResponse.success("手动考勤记录成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/page")
    public ApiResponse<java.util.Map<String, Object>> getAttendancePage(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        List<Attendance> attendances = attendanceService.getAttendances(pageNum, pageSize, courseId, studentId, startDate, endDate);
        List<Attendance> allAttendances = attendanceService.getAttendances(1, Integer.MAX_VALUE, courseId, studentId, startDate, endDate);
        
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("records", attendances);
        result.put("total", allAttendances.size());
        
        return ApiResponse.success(result);
    }

    @GetMapping("/course/{courseId}/date/{date}")
    public ApiResponse<List<Attendance>> getAttendancesByCourseAndDate(
            @PathVariable Long courseId,
            @PathVariable @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        List<Attendance> attendances = attendanceService.getAttendancesByCourseAndDate(courseId, date);
        return ApiResponse.success(attendances);
    }

    @PutMapping("/{id}/status")
    public ApiResponse<?> updateAttendanceStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        try {
            attendanceService.updateAttendanceStatus(id, status);
            return ApiResponse.success("状态更新成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/report")
    public ApiResponse<List<Attendance>> getAttendanceReport(
            @RequestParam Long courseId,
            @RequestParam(required = false) Integer startWeek,
            @RequestParam(required = false) Integer endWeek) {
        List<Attendance> report = attendanceService.getAttendanceReport(courseId, startWeek, endWeek);
        return ApiResponse.success(report);
    }
}
