package com.edu.schedule.service;

import com.edu.schedule.common.Result;
import com.edu.schedule.dto.LoginDTO;
import com.edu.schedule.entity.SysUser;

import java.util.Map;

/**
 * 认证服务接口
 * 提供登录验证和获取当前用户信息功能
 */
public interface AuthService {

    /**
     * 登录验证
     * 根据用户名查询用户，BCrypt校验密码，生成JWT返回token和用户信息
     *
     * @param loginDTO 登录请求参数
     * @return 包含token和用户信息的Map
     */
    Result<Map<String, Object>> login(LoginDTO loginDTO);

    /**
     * 获取当前用户信息
     *
     * @param userId 用户ID
     * @return 用户信息
     */
    Result<SysUser> getCurrentUser(Long userId);
}
