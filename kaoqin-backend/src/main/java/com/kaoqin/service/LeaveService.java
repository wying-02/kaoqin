package com.kaoqin.service;

import com.kaoqin.entity.Attendance;
import com.kaoqin.entity.Course;
import com.kaoqin.entity.LeaveApply;
import com.kaoqin.mapper.AttendanceMapper;
import com.kaoqin.mapper.CourseMapper;
import com.kaoqin.mapper.LeaveApplyMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class LeaveService {

    @Autowired
    private LeaveApplyMapper leaveApplyMapper;

    @Autowired
    private AttendanceMapper attendanceMapper;

    @Autowired
    private CourseMapper courseMapper;

    public List<LeaveApply> getLeaves(int pageNum, int pageSize, Long studentId, Long teacherId, String status) {
        List<LeaveApply> leaves = leaveApplyMapper.selectList();
        List<LeaveApply> filtered = new ArrayList<>();

        for (LeaveApply leave : leaves) {
            if (studentId != null && !studentId.equals(leave.getStudentId())) {
                continue;
            }
            if (teacherId != null) {
                boolean match = false;
                // 如果请假记录有教师ID，直接匹配
                if (leave.getTeacherId() != null && teacherId.equals(leave.getTeacherId())) {
                    match = true;
                }
                // 如果没有教师ID，通过课程ID查找
                else if (leave.getCourseId() != null && leave.getTeacherId() == null) {
                    Course course = courseMapper.selectById(leave.getCourseId());
                    if (course != null && teacherId.equals(course.getTeacherId())) {
                        match = true;
                    }
                }
                if (!match) {
                    continue;
                }
            }
            if (StringUtils.hasText(status) && !status.equals(leave.getStatus())) {
                continue;
            }
            filtered.add(leave);
        }

        int start = (pageNum - 1) * pageSize;
        int end = Math.min(start + pageSize, filtered.size());
        if (start >= filtered.size()) {
            return new ArrayList<>();
        }
        return filtered.subList(start, end);
    }

    public LeaveApply getLeaveById(Long id) {
        return leaveApplyMapper.selectById(id);
    }

    public List<LeaveApply> getLeavesByStudentId(Long studentId) {
        return leaveApplyMapper.selectByStudentId(studentId);
    }

    public List<LeaveApply> getPendingLeavesByTeacherId(Long teacherId) {
        List<LeaveApply> leaves = leaveApplyMapper.selectByStatus("pending");
        if (teacherId == null || teacherId == 0) {
            return leaves;
        }
        List<LeaveApply> filtered = new ArrayList<>();
        for (LeaveApply leave : leaves) {
            // 如果请假记录有教师ID，直接匹配
            if (leave.getTeacherId() != null && teacherId.equals(leave.getTeacherId())) {
                filtered.add(leave);
            }
            // 如果没有教师ID，通过课程ID查找
            else if (leave.getCourseId() != null && leave.getTeacherId() == null) {
                Course course = courseMapper.selectById(leave.getCourseId());
                if (course != null && teacherId.equals(course.getTeacherId())) {
                    filtered.add(leave);
                }
            }
        }
        return filtered;
    }

    public void saveLeave(LeaveApply leave) {
        if (leave.getId() == null) {
            leave.setStatus("pending");
            leave.setCreateTime(LocalDateTime.now());
            // 自动关联课程的教师ID
            if (leave.getCourseId() != null && leave.getTeacherId() == null) {
                Course course = courseMapper.selectById(leave.getCourseId());
                if (course != null && course.getTeacherId() != null) {
                    leave.setTeacherId(course.getTeacherId());
                }
            }
            leaveApplyMapper.insert(leave);
        } else {
            leaveApplyMapper.updateById(leave);
        }
    }

    public void approveLeave(Long leaveId, Long teacherId, String comment) {
        LeaveApply leave = leaveApplyMapper.selectById(leaveId);
        if (leave == null) {
            throw new RuntimeException("请假记录不存在");
        }

        leave.setStatus("approved");
        leave.setTeacherId(teacherId);
        leave.setApproveTime(LocalDateTime.now());
        leave.setApproveComment(comment);
        leaveApplyMapper.updateById(leave);

        markAttendanceAsLeave(leave);
    }

    public void rejectLeave(Long leaveId, Long teacherId, String comment) {
        LeaveApply leave = leaveApplyMapper.selectById(leaveId);
        if (leave == null) {
            throw new RuntimeException("请假记录不存在");
        }

        leave.setStatus("rejected");
        leave.setTeacherId(teacherId);
        leave.setApproveTime(LocalDateTime.now());
        leave.setApproveComment(comment);
        leaveApplyMapper.updateById(leave);
    }

    private void markAttendanceAsLeave(LeaveApply leave) {
        List<Attendance> attendances = attendanceMapper.selectList();
        for (Attendance attendance : attendances) {
            if (attendance.getStudentId().equals(leave.getStudentId()) &&
                attendance.getCourseId().equals(leave.getCourseId()) &&
                attendance.getAttendanceDate().compareTo(leave.getStartDate()) >= 0 &&
                attendance.getAttendanceDate().compareTo(leave.getEndDate()) <= 0) {
                attendance.setStatus("leave");
                attendanceMapper.updateById(attendance);
            }
        }
    }

    public void deleteLeave(Long id) {
        leaveApplyMapper.deleteById(id);
    }
}
