package com.kaoqin.mapper;

import com.kaoqin.entity.Department;

import java.util.List;

public interface DepartmentMapper {
    Department selectById(Long id);
    List<Department> selectList();
    void insert(Department department);
    void updateById(Department department);
    void deleteById(Long id);
}
