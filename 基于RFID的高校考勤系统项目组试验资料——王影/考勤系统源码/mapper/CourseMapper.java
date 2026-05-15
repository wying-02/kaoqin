package com.kaoqin.mapper;

import com.kaoqin.entity.Course;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface CourseMapper {
    Course selectById(Long id);
    List<Course> selectList();
    void insert(Course course);
    void updateById(Course course);
    void deleteById(Long id);
    List<Course> selectByTeacherId(Long teacherId);
    List<Course> selectByDepartment(String department);
}
