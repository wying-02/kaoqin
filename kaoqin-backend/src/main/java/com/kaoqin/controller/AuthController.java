package com.kaoqin.controller;

import com.kaoqin.dto.ApiResponse;
import com.kaoqin.dto.LoginRequest;
import com.kaoqin.dto.LoginResponse;
import com.kaoqin.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@RequestBody LoginRequest request) {
        try {
            LoginResponse response = authService.login(request);
            return ApiResponse.success(response);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/current")
    public ApiResponse<LoginResponse> getCurrentUser(@RequestHeader("Authorization") String token) {
        return ApiResponse.success(null);
    }
}
