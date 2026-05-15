package com.kaoqin.service;

import com.kaoqin.entity.Course;
import com.kaoqin.mapper.CourseMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class CourseService {

    @Autowired
    private CourseMapper courseMapper;

    public List<Course> getCourses(int pageNum, int pageSize, String semester, String keyword) {
        List<Course> courses = courseMapper.selectList();
        List<Course> filtered = new ArrayList<>();
        
        // 清理空字符串
        if (semester != null) semester = semester.trim();
        if (keyword != null) keyword = keyword.trim();
        
        // 如果没有任何搜索条件，直接返回所有课程
        if ((semester == null || semester.isEmpty()) && (keyword == null || keyword.isEmpty())) {
            filtered.addAll(courses);
        } else {
            for (Course course : courses) {
                boolean pass = true;
                
                // 学期过滤：支持包含匹配（宽松模式）
                if (semester != null && !semester.isEmpty()) {
                    String courseSemester = course.getSemester();
                    if (courseSemester == null || !courseSemester.toLowerCase().contains(semester.toLowerCase())) {
                        pass = false;
                    }
                }
                
                // 关键词过滤：支持课程代码、课程名称（宽松模式）
                if (pass && keyword != null && !keyword.isEmpty()) {
                    String kw = keyword.toLowerCase();
                    boolean match = false;
                    if (course.getCourseCode() != null && course.getCourseCode().toLowerCase().contains(kw)) {
                        match = true;
                    }
                    if (course.getCourseName() != null && course.getCourseName().toLowerCase().contains(kw)) {
                        match = true;
                    }
                    if (!match) {
                        pass = false;
                    }
                }
                
                if (pass) {
                    filtered.add(course);
                }
            }
        }
        
        // 简单的内存分页
        int start = (pageNum - 1) * pageSize;
        int end = Math.min(start + pageSize, filtered.size());
        if (start >= filtered.size()) {
            return new ArrayList<>();
        }
        return filtered.subList(start, end);
    }

    public Course getCourseById(Long id) {
        return courseMapper.selectById(id);
    }

    public List<Course> getCoursesByTeacherId(Long teacherId) {
        if (teacherId == null || teacherId == 0) {
            return courseMapper.selectList();
        }
        return courseMapper.selectByTeacherId(teacherId);
    }

    public List<Course> getCoursesBySemester(String semester) {
        List<Course> courses = courseMapper.selectList();
        List<Course> filtered = new ArrayList<>();
        for (Course course : courses) {
            if (course.getSemester().equals(semester)) {
                filtered.add(course);
            }
        }
        return filtered;
    }

    public void saveCourse(Course course) {
        if (course.getId() == null) {
            course.setCreateTime(LocalDateTime.now());
            course.setStatus(1);
            courseMapper.insert(course);
        } else {
            courseMapper.updateById(course);
        }
    }

    public void deleteCourse(Long id) {
        courseMapper.deleteById(id);
    }
}
