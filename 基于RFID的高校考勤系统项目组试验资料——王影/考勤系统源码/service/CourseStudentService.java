package com.kaoqin.service;

import com.kaoqin.entity.CourseStudent;
import com.kaoqin.entity.SysUser;
import com.kaoqin.mapper.CourseStudentMapper;
import com.kaoqin.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class CourseStudentService {

    @Autowired
    private CourseStudentMapper courseStudentMapper;

    @Autowired
    private SysUserMapper userMapper;

    public List<SysUser> getStudentsByCourseId(Long courseId) {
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

    public void addStudentToCourse(Long courseId, Long studentId) {
        List<CourseStudent> courseStudents = courseStudentMapper.selectList();
        boolean exists = false;
        
        for (CourseStudent cs : courseStudents) {
            if (cs.getCourseId().equals(courseId) && cs.getStudentId().equals(studentId)) {
                exists = true;
                break;
            }
        }
        
        if (exists) {
            return;
        }

        CourseStudent cs = new CourseStudent();
        cs.setCourseId(courseId);
        cs.setStudentId(studentId);
        cs.setCreateTime(LocalDateTime.now());
        courseStudentMapper.insert(cs);
    }

    public void removeStudentFromCourse(Long courseId, Long studentId) {
        List<CourseStudent> courseStudents = courseStudentMapper.selectList();
        for (CourseStudent cs : courseStudents) {
            if (cs.getCourseId().equals(courseId) && cs.getStudentId().equals(studentId)) {
                courseStudentMapper.deleteById(cs.getId());
                break;
            }
        }
    }

    public void batchAddStudents(Long courseId, List<Long> studentIds) {
        for (Long studentId : studentIds) {
            addStudentToCourse(courseId, studentId);
        }
    }
}
