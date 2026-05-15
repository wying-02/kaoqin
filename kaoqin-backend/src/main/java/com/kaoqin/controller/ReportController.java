package com.kaoqin.controller;

import com.kaoqin.dto.ApiResponse;
import com.kaoqin.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @GetMapping("/attendance/export")
    public ApiResponse<byte[]> exportAttendanceReport(
            @RequestParam Long courseId,
            @RequestParam(required = false) Integer startWeek,
            @RequestParam(required = false) Integer endWeek) {
        try {
            byte[] report = reportService.generateAttendanceReport(courseId, startWeek, endWeek);
            return ApiResponse.success(report);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
