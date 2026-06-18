package com.edu.schedule.controller;

import com.edu.schedule.common.Result;
import com.edu.schedule.dto.LoginDTO;
import com.edu.schedule.entity.SysUser;
import com.edu.schedule.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "认证管理")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "登录")
    public Result<Map<String, Object>> login(@RequestBody @Valid LoginDTO loginDTO) {
        return authService.login(loginDTO);
    }

    @GetMapping("/info")
    @Operation(summary = "获取当前用户信息")
    public Result<SysUser> info(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return authService.getCurrentUser(userId);
    }
}
