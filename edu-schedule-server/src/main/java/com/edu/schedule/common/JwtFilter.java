package com.edu.schedule.common;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * JWT拦截器
 * 从请求头中提取并验证JWT令牌，将用户信息放入请求属性中供后续使用
 */
@Component
public class JwtFilter implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    /** JSON序列化工具 */
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 请求预处理
     * 从Authorization请求头中提取Bearer令牌，解析并验证后放入请求属性
     *
     * @param request  HTTP请求
     * @param response HTTP响应
     * @param handler  处理器
     * @return true-放行, false-拦截
     * @throws Exception 异常
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 从请求头获取Authorization字段
        String authHeader = request.getHeader("Authorization");

        // 校验Authorization头是否存在且以"Bearer "开头
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            try {
                // 提取令牌（去掉"Bearer "前缀）
                String token = authHeader.substring(7);
                // 解析令牌，获取用户ID和角色
                Long userId = jwtUtil.getUserId(token);
                String role = jwtUtil.getRole(token);
                // 将用户信息放入请求属性，供Controller使用
                request.setAttribute("userId", userId);
                request.setAttribute("role", role);
                return true;
            } catch (Exception e) {
                // 令牌无效或已过期
            }
        }

        // 未通过验证，返回401未授权
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        Result<String> result = Result.fail(401, "未登录或令牌已过期");
        response.getWriter().write(objectMapper.writeValueAsString(result));
        return false;
    }
}
