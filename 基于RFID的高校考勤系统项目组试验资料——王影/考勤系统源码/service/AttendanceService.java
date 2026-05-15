package com.kaoqin.service;

import com.kaoqin.entity.Attendance;
import com.kaoqin.entity.Course;
import com.kaoqin.entity.LeaveApply;
import com.kaoqin.entity.SysUser;
import com.kaoqin.mapper.AttendanceMapper;
import com.kaoqin.mapper.CourseMapper;
import com.kaoqin.mapper.LeaveApplyMapper;
import com.kaoqin.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class AttendanceService {

    @Autowired
    private AttendanceMapper attendanceMapper;

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private LeaveApplyMapper leaveApplyMapper;

    public void recordAttendance(Long courseId, String rfidCard, LocalDateTime attendanceTime) {
        SysUser user = null;
        if (StringUtils.hasText(rfidCard)) {
            user = userMapper.selectByRfidCard(rfidCard);
        }

        if (user == null) {
            throw new RuntimeException("未找到对应的学生");
        }

        Course course = courseMapper.selectById(courseId);
        if (course == null) {
            throw new RuntimeException("未找到对应的课程");
        }

        int weekNo = getWeekNo(attendanceTime.toLocalDate());
        String status = determineAttendanceStatus(attendanceTime.toLocalTime(), course.getStartTime());

        Attendance attendance = new Attendance();
        attendance.setCourseId(courseId);
        attendance.setStudentId(user.getId());
        attendance.setRfidCard(rfidCard);
        attendance.setWeekNo(weekNo);
        attendance.setAttendanceDate(attendanceTime.toLocalDate());
        attendance.setAttendanceTime(attendanceTime);
        attendance.setAttendanceType("sign_in");
        attendance.setStatus(status);
        attendance.setCreateTime(LocalDateTime.now());

        attendanceMapper.insert(attendance);
    }

    public void recordAttendanceByStudentNo(Long courseId, String studentNo, LocalDateTime attendanceTime) {
        SysUser user = null;
        if (StringUtils.hasText(studentNo)) {
            user = userMapper.selectByStudentNo(studentNo);
        }

        if (user == null) {
            throw new RuntimeException("未找到对应的学生");
        }

        Course course = courseMapper.selectById(courseId);
        if (course == null) {
            throw new RuntimeException("未找到对应的课程");
        }

        int weekNo = getWeekNo(attendanceTime.toLocalDate());
        String status = determineAttendanceStatus(attendanceTime.toLocalTime(), course.getStartTime());

        Attendance attendance = new Attendance();
        attendance.setCourseId(courseId);
        attendance.setStudentId(user.getId());
        attendance.setRfidCard(user.getRfidCard());
        attendance.setWeekNo(weekNo);
        attendance.setAttendanceDate(attendanceTime.toLocalDate());
        attendance.setAttendanceTime(attendanceTime);
        attendance.setAttendanceType("sign_in");
        attendance.setStatus(status);
        attendance.setCreateTime(LocalDateTime.now());

        attendanceMapper.insert(attendance);
    }

    public List<Attendance> getAttendances(int pageNum, int pageSize, Long courseId, Long studentId, String startDate, String endDate) {
        List<Attendance> attendances = attendanceMapper.selectList();
        List<Attendance> filtered = new ArrayList<>();
        
        for (Attendance attendance : attendances) {
            if (courseId != null && !attendance.getCourseId().equals(courseId)) continue;
            if (studentId != null && !attendance.getStudentId().equals(studentId)) continue;
            if (StringUtils.hasText(startDate)) {
                LocalDate start = LocalDate.parse(startDate);
                if (attendance.getAttendanceDate().isBefore(start)) continue;
            }
            if (StringUtils.hasText(endDate)) {
                LocalDate end = LocalDate.parse(endDate);
                if (attendance.getAttendanceDate().isAfter(end)) continue;
            }
            filtered.add(attendance);
        }
        
        // 简单的内存分页
        int start = (pageNum - 1) * pageSize;
        int end = Math.min(start + pageSize, filtered.size());
        if (start >= filtered.size()) {
            return new ArrayList<>();
        }
        return filtered.subList(start, end);
    }

    public List<Attendance> getAttendancesByCourseAndDate(Long courseId, LocalDate date) {
        List<Attendance> attendances = attendanceMapper.selectList();
        List<Attendance> filtered = new ArrayList<>();
        
        for (Attendance attendance : attendances) {
            if (attendance.getCourseId().equals(courseId) && attendance.getAttendanceDate().equals(date)) {
                filtered.add(attendance);
            }
        }
        
        return filtered;
    }

    public void updateAttendanceStatus(Long attendanceId, String status) {
        Attendance attendance = attendanceMapper.selectById(attendanceId);
        if (attendance != null) {
            attendance.setStatus(status);
            attendanceMapper.updateById(attendance);
        }
    }

    public void manualAttendance(Long courseId, Long studentId, LocalDate date, String status) {
        int weekNo = getWeekNo(date);
        Attendance attendance = new Attendance();
        attendance.setCourseId(courseId);
        attendance.setStudentId(studentId);
        attendance.setWeekNo(weekNo);
        attendance.setAttendanceDate(date);
        attendance.setAttendanceTime(LocalDateTime.of(date, LocalTime.now()));
        attendance.setAttendanceType("manual");
        attendance.setStatus(status);
        attendance.setCreateTime(LocalDateTime.now());
        attendanceMapper.insert(attendance);
    }

    private int getWeekNo(LocalDate date) {
        WeekFields weekFields = WeekFields.of(Locale.getDefault());
        return date.get(weekFields.weekOfWeekBasedYear());
    }

    private String determineAttendanceStatus(LocalTime attendanceTime, String courseStartTimeStr) {
        if (courseStartTimeStr == null || courseStartTimeStr.isEmpty()) {
            return "normal";
        }

        LocalTime courseStartTime = LocalTime.parse(courseStartTimeStr);
        LocalTime lateThreshold = courseStartTime.plusMinutes(15);

        if (attendanceTime.isBefore(courseStartTime) || attendanceTime.equals(courseStartTime)) {
            return "normal";
        } else if (attendanceTime.isBefore(lateThreshold)) {
            return "late";
        } else {
            return "late";
        }
    }

    public List<Attendance> getAttendanceReport(Long courseId, Integer startWeek, Integer endWeek) {
        List<Attendance> attendances = attendanceMapper.selectList();
        List<Attendance> filtered = new ArrayList<>();
        
        for (Attendance attendance : attendances) {
            if (attendance.getCourseId().equals(courseId)) {
                if (startWeek != null && attendance.getWeekNo() < startWeek) continue;
                if (endWeek != null && attendance.getWeekNo() > endWeek) continue;
                filtered.add(attendance);
            }
        }
        
        return filtered;
    }
}
