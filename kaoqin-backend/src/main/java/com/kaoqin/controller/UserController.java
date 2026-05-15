package com.kaoqin.controller;

import com.kaoqin.dto.ApiResponse;
import com.kaoqin.entity.SysUser;
import com.kaoqin.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/page")
    public ApiResponse<java.util.Map<String, Object>> getUserPage(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String keyword) {
        List<SysUser> users = userService.getUsers(pageNum, pageSize, role, keyword);
        List<SysUser> allUsers = userService.getUsers(1, Integer.MAX_VALUE, role, keyword);
        
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("records", users);
        result.put("total", allUsers.size());
        
        return ApiResponse.success(result);
    }

    @GetMapping("/{id}")
    public ApiResponse<SysUser> getUserById(@PathVariable Long id) {
        SysUser user = userService.getUserById(id);
        return ApiResponse.success(user);
    }

    @GetMapping("/role/{role}")
    public ApiResponse<?> getUsersByRole(@PathVariable String role) {
        return ApiResponse.success(userService.getUsersByRole(role));
    }

    @PostMapping
    public ApiResponse<?> saveUser(@RequestBody SysUser user) {
        try {
            userService.saveUser(user);
            return ApiResponse.success("保存成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/password")
    public ApiResponse<?> updatePassword(
            @RequestParam Long id,
            @RequestParam String oldPassword,
            @RequestParam String newPassword) {
        try {
            userService.updatePassword(id, oldPassword, newPassword);
            return ApiResponse.success("密码修改成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/reset-password/{id}")
    public ApiResponse<?> resetPassword(@PathVariable Long id) {
        try {
            userService.resetPassword(id);
            return ApiResponse.success("密码重置成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ApiResponse<?> deleteUser(@PathVariable Long id) {
        try {
            userService.deleteUser(id);
            return ApiResponse.success("删除成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/rfid/{rfidCard}")
    public ApiResponse<SysUser> getUserByRfidCard(@PathVariable String rfidCard) {
        SysUser user = userService.getUserByRfidCard(rfidCard);
        return ApiResponse.success(user);
    }

    @GetMapping("/student/{studentNo}")
    public ApiResponse<SysUser> getUserByStudentNo(@PathVariable String studentNo) {
        SysUser user = userService.getUserByStudentNo(studentNo);
        return ApiResponse.success(user);
    }

    @Autowired
    private com.kaoqin.security.JwtTokenProvider jwtTokenProvider;

    @PostMapping("/login")
    public ApiResponse<java.util.Map<String, Object>> login(@RequestBody SysUser user) {
        SysUser loginUser;
        
        // 如果传递了角色参数，则进行角色验证
        if (user.getRole() != null && !user.getRole().isEmpty()) {
            loginUser = userService.loginWithRole(user.getUsername(), user.getPassword(), user.getRole());
        } else {
            // 不指定角色，尝试登录
            loginUser = userService.login(user.getUsername(), user.getPassword());
        }
        
        if (loginUser == null) {
            return ApiResponse.error("用户名或密码错误");
        }

        String token = jwtTokenProvider.generateToken(loginUser.getUsername(), loginUser.getRole());
        loginUser.setPassword(null);

        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("token", token);
        result.put("user", loginUser);

        return ApiResponse.success("登录成功", result);
    }
}
