package com.kaoqin.service;

import com.kaoqin.entity.*;
import com.kaoqin.mapper.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.*;

@Service
public class ReportService {

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private CourseStudentMapper courseStudentMapper;

    @Autowired
    private AttendanceMapper attendanceMapper;

    @Autowired
    private LeaveApplyMapper leaveApplyMapper;

    @Autowired
    private SysUserMapper userMapper;

    public byte[] generateAttendanceReport(Long courseId, Integer startWeek, Integer endWeek) throws IOException {
        Course course = courseMapper.selectById(courseId);
        if (course == null) {
            throw new RuntimeException("课程不存在");
        }

        List<SysUser> students = getStudentsByCourseId(courseId);

        Map<Long, Map<Integer, String>> attendanceMap = buildAttendanceMap(courseId, startWeek, endWeek);

        Map<Long, Map<Integer, String>> leaveMap = buildLeaveMap(courseId, startWeek, endWeek);

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet(course.getCourseName() + " 考勤表");

        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);

        int totalWeeks = (endWeek != null ? endWeek : 16) - (startWeek != null ? startWeek : 1) + 1;
        if (totalWeeks <= 0) totalWeeks = 16;

        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("班级");
        headerRow.createCell(1).setCellValue("学号");
        headerRow.createCell(2).setCellValue("姓名");
        for (int i = 0; i < totalWeeks; i++) {
            int weekNo = (startWeek != null ? startWeek : 1) + i;
            Cell cell = headerRow.createCell(3 + i);
            cell.setCellValue("第" + weekNo + "周");
        }

        for (int i = 0; i <= 3 + totalWeeks; i++) {
            if (headerRow.getCell(i) != null) {
                headerRow.getCell(i).setCellStyle(headerStyle);
            }
        }

        int rowNum = 1;
        for (SysUser student : students) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(student.getClassName() != null ? student.getClassName() : "");
            row.createCell(1).setCellValue(student.getStudentNo() != null ? student.getStudentNo() : "");
            row.createCell(2).setCellValue(student.getRealName() != null ? student.getRealName() : "");

            Map<Integer, String> studentAttendance = attendanceMap.getOrDefault(student.getId(), new HashMap<>());
            Map<Integer, String> studentLeave = leaveMap.getOrDefault(student.getId(), new HashMap<>());

            for (int i = 0; i < totalWeeks; i++) {
                int weekNo = (startWeek != null ? startWeek : 1) + i;
                Cell cell = row.createCell(3 + i);

                String leaveStatus = studentLeave.get(weekNo);
                if (leaveStatus != null) {
                    cell.setCellValue("假");
                } else {
                    String status = studentAttendance.get(weekNo);
                    if ("normal".equals(status) || "late".equals(status)) {
                        cell.setCellValue("✓");
                    } else if ("absent".equals(status)) {
                        cell.setCellValue("✗");
                    } else {
                        cell.setCellValue("");
                    }
                }
            }
        }

        for (int i = 0; i < 3 + totalWeeks; i++) {
            sheet.autoSizeColumn(i);
        }

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();

        return outputStream.toByteArray();
    }

    private List<SysUser> getStudentsByCourseId(Long courseId) {
        List<CourseStudent> courseStudents = courseStudentMapper.selectList();
        List<SysUser> students = new ArrayList<>();
        
        for (CourseStudent cs : courseStudents) {
            if (cs.getCourseId().equals(courseId)) {
                SysUser student = userMapper.selectById(cs.getStudentId());
                if (student != null) {
                    students.add(student);
                }
            }
        }
        
        return students;
    }

    private Map<Long, Map<Integer, String>> buildAttendanceMap(Long courseId, Integer startWeek, Integer endWeek) {
        List<Attendance> attendances = attendanceMapper.selectList();
        Map<Long, Map<Integer, String>> result = new HashMap<>();
        
        for (Attendance attendance : attendances) {
            if (attendance.getCourseId().equals(courseId)) {
                Integer weekNo = attendance.getWeekNo();
                if ((startWeek == null || weekNo >= startWeek) && (endWeek == null || weekNo <= endWeek)) {
                    Long studentId = attendance.getStudentId();
                    result.computeIfAbsent(studentId, k -> new HashMap<>())
                            .put(weekNo, attendance.getStatus());
                }
            }
        }
        
        return result;
    }

    private Map<Long, Map<Integer, String>> buildLeaveMap(Long courseId, Integer startWeek, Integer endWeek) {
        List<LeaveApply> leaves = leaveApplyMapper.selectList();
        Map<Long, Map<Integer, String>> result = new HashMap<>();
        
        for (LeaveApply leave : leaves) {
            if (leave.getCourseId().equals(courseId) && "approved".equals(leave.getStatus())) {
                Long studentId = leave.getStudentId();
                LocalDate start = leave.getStartDate();
                LocalDate end = leave.getEndDate();

                int startWeekNo = start.get(java.time.temporal.WeekFields.of(java.util.Locale.getDefault()).weekOfWeekBasedYear());
                int endWeekNo = end.get(java.time.temporal.WeekFields.of(java.util.Locale.getDefault()).weekOfWeekBasedYear());

                for (int week = startWeekNo; week <= endWeekNo; week++) {
                    if ((startWeek == null || week >= startWeek) && (endWeek == null || week <= endWeek)) {
                        result.computeIfAbsent(studentId, k -> new HashMap<>())
                                .put(week, "leave");
                    }
                }
            }
        }
        
        return result;
    }
}
