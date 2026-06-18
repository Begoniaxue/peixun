package com.edu.schedule.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.edu.schedule.common.JwtUtil;
import com.edu.schedule.common.Result;
import com.edu.schedule.dto.LoginDTO;
import com.edu.schedule.entity.SysUser;
import com.edu.schedule.mapper.SysUserMapper;
import com.edu.schedule.service.AuthService;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证服务实现类
 * 处理用户登录验证和JWT令牌生成
 */
@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 登录验证
     * 根据用户名查询用户，使用BCrypt校验密码，生成JWT返回token和用户信息
     *
     * @param loginDTO 登录请求参数
     * @return 包含token和用户信息的Map
     */
    @Override
    public Result<Map<String, Object>> login(LoginDTO loginDTO) {
        // 根据用户名查询用户
        SysUser user = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, loginDTO.getUsername())
        );
        if (user == null) {
            return Result.fail("用户名或密码错误");
        }
        // BCrypt校验密码
        if (!BCrypt.checkpw(loginDTO.getPassword(), user.getPassword())) {
            return Result.fail("用户名或密码错误");
        }
        // 检查用户状态
        if (user.getStatus() != 1) {
            return Result.fail("该账号已被禁用");
        }
        // 生成JWT令牌
        String token = jwtUtil.generateToken(user.getId(), user.getRole());
        // 封装返回数据
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("userId", user.getId());
        data.put("username", user.getUsername());
        data.put("realName", user.getRealName());
        data.put("role", user.getRole());
        return Result.ok(data);
    }

    /**
     * 获取当前用户信息
     *
     * @param userId 用户ID
     * @return 用户信息
     */
    @Override
    public Result<SysUser> getCurrentUser(Long userId) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            return Result.fail("用户不存在");
        }
        // 清除密码信息
        user.setPassword(null);
        return Result.ok(user);
    }
}
