package com.kaoqin.controller;

import com.kaoqin.dto.ApiResponse;
import com.kaoqin.entity.Department;
import com.kaoqin.mapper.DepartmentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    @Autowired
    private DepartmentMapper departmentMapper;

    @GetMapping("/list")
    public ApiResponse<List<Department>> getDepartmentList() {
        List<Department> departments = departmentMapper.selectList();
        return ApiResponse.success(departments);
    }

    @GetMapping("/{id}")
    public ApiResponse<Department> getDepartmentById(@PathVariable Long id) {
        Department department = departmentMapper.selectById(id);
        return ApiResponse.success(department);
    }

    @PostMapping
    public ApiResponse<?> saveDepartment(@RequestBody Department department) {
        try {
            if (department.getId() == null) {
                department.setCreateTime(LocalDateTime.now());
                departmentMapper.insert(department);
            } else {
                departmentMapper.updateById(department);
            }
            return ApiResponse.success("保存成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ApiResponse<?> deleteDepartment(@PathVariable Long id) {
        try {
            departmentMapper.deleteById(id);
            return ApiResponse.success("删除成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
