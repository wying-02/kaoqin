package com.kaoqin.mapper;

import com.kaoqin.entity.CourseStudent;

import java.util.List;

public interface CourseStudentMapper {
    CourseStudent selectById(Long id);
    List<CourseStudent> selectList();
    void insert(CourseStudent courseStudent);
    void updateById(CourseStudent courseStudent);
    void deleteById(Long id);
}
