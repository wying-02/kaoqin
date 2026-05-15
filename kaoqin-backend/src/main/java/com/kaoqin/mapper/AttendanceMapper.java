package com.kaoqin.mapper;

import com.kaoqin.entity.Attendance;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface AttendanceMapper {
    Attendance selectById(Long id);
    List<Attendance> selectList();
    void insert(Attendance attendance);
    void updateById(Attendance attendance);
    void deleteById(Long id);
    List<Attendance> selectByCourseIdAndDate(Long courseId, LocalDate date);
    List<Attendance> selectByStudentIdAndCourseId(Long studentId, Long courseId);
    Map<String, Object> selectAttendanceStatistics(Long courseId);
    List<Map<String, Object>> selectWeeklyAttendance(Long courseId, Integer startWeek, Integer endWeek);
}
