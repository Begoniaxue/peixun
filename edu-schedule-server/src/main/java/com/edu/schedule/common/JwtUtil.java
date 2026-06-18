package com.edu.schedule.common;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.security.Key;
import java.util.Date;

/**
 * JWT工具类
 * 提供JWT令牌的生成和解析功能
 */
@Component
public class JwtUtil {

    /** JWT密钥，从配置文件读取 */
    @Value("${jwt.secret}")
    private String secret;

    /** JWT过期时间（毫秒），从配置文件读取 */
    @Value("${jwt.expiration}")
    private long expiration;

    /** 签名密钥对象 */
    private Key key;

    /**
     * 初始化方法，在Bean创建后根据配置的密钥字符串生成签名密钥
     */
    @PostConstruct
    public void init() {
        this.key = Keys.hmacShaKeyFor(secret.getBytes());
    }

    /**
     * 生成JWT令牌
     * 将用户ID和角色信息写入令牌载荷中
     *
     * @param userId 用户ID
     * @param role   用户角色
     * @return JWT令牌字符串
     */
    public String generateToken(Long userId, String role) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);

        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("userId", userId)
                .claim("role", role)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(key)
                .compact();
    }

    /**
     * 解析JWT令牌
     * 从令牌中提取所有声明信息
     *
     * @param token JWT令牌字符串
     * @return Claims声明对象
     */
    public Claims parseToken(String token) {
        return Jwts.parser()
                .setSigningKey(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 从令牌中获取用户ID
     *
     * @param token JWT令牌字符串
     * @return 用户ID
     */
    public Long getUserId(String token) {
        Claims claims = parseToken(token);
        return claims.get("userId", Long.class);
    }

    /**
     * 从令牌中获取用户角色
     *
     * @param token JWT令牌字符串
     * @return 用户角色
     */
    public String getRole(String token) {
        Claims claims = parseToken(token);
        return claims.get("role", String.class);
    }
}
