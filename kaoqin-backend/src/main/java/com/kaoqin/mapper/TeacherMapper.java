package com.kaoqin.mapper;

import com.kaoqin.entity.Teacher;

import java.util.List;

public interface TeacherMapper {
    Teacher selectById(Long id);
    List<Teacher> selectList();
    void insert(Teacher teacher);
    void updateById(Teacher teacher);
    void deleteById(Long id);
}
