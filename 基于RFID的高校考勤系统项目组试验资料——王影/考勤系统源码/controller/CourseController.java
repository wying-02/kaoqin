package com.kaoqin.controller;

import com.kaoqin.dto.ApiResponse;
import com.kaoqin.entity.Course;
import com.kaoqin.entity.SysUser;
import com.kaoqin.service.CourseService;
import com.kaoqin.service.CourseStudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    @Autowired
    private CourseService courseService;

    @Autowired
    private CourseStudentService courseStudentService;

    @GetMapping("/page")
    public ApiResponse<java.util.Map<String, Object>> getCoursePage(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String semester,
            @RequestParam(required = false) String keyword) {
        List<Course> courses = courseService.getCourses(pageNum, pageSize, semester, keyword);
        List<Course> allCourses = courseService.getCourses(1, Integer.MAX_VALUE, semester, keyword);
        
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("records", courses);
        result.put("total", allCourses.size());
        
        return ApiResponse.success(result);
    }

    @GetMapping("/{id}")
    public ApiResponse<Course> getCourseById(@PathVariable Long id) {
        Course course = courseService.getCourseById(id);
        return ApiResponse.success(course);
    }

    @GetMapping("/teacher/{teacherId}")
    public ApiResponse<List<Course>> getCoursesByTeacher(@PathVariable Long teacherId) {
        List<Course> courses = courseService.getCoursesByTeacherId(teacherId);
        return ApiResponse.success(courses);
    }

    @GetMapping("/semester/{semester}")
    public ApiResponse<List<Course>> getCoursesBySemester(@PathVariable String semester) {
        List<Course> courses = courseService.getCoursesBySemester(semester);
        return ApiResponse.success(courses);
    }

    @PostMapping
    public ApiResponse<?> saveCourse(@RequestBody Course course) {
        try {
            courseService.saveCourse(course);
            return ApiResponse.success("保存成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ApiResponse<?> deleteCourse(@PathVariable Long id) {
        try {
            courseService.deleteCourse(id);
            return ApiResponse.success("删除成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/{id}/students")
    public ApiResponse<List<SysUser>> getStudentsByCourse(@PathVariable Long id) {
        List<SysUser> students = courseStudentService.getStudentsByCourseId(id);
        return ApiResponse.success(students);
    }

    @PostMapping("/{id}/students/{studentId}")
    public ApiResponse<?> addStudentToCourse(@PathVariable Long id, @PathVariable Long studentId) {
        try {
            courseStudentService.addStudentToCourse(id, studentId);
            return ApiResponse.success("添加成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}/students/{studentId}")
    public ApiResponse<?> removeStudentFromCourse(@PathVariable Long id, @PathVariable Long studentId) {
        try {
            courseStudentService.removeStudentFromCourse(id, studentId);
            return ApiResponse.success("移除成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/students")
    public ApiResponse<?> batchAddStudents(@PathVariable Long id, @RequestBody List<Long> studentIds) {
        try {
            courseStudentService.batchAddStudents(id, studentIds);
            return ApiResponse.success("批量添加成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
