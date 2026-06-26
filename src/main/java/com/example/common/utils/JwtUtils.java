package com.example.common.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 工具类 —— 修仙风格命名"仙门玉符"。
 * <p>
 * 负责令牌的生成（结印）与解析（解印），采用 HMAC-SHA256 签名算法。
 * </p>
 *
 * <h3>令牌生命周期</h3>
 * <ol>
 *     <li>微信登录成功 → {@link #generateToken(Long)} 生成令牌 → 返回前端</li>
 *     <li>后续请求 → Header 携带 Authorization: Bearer <token></li>
 *     <li>拦截器 → {@link #parseUserId(String)} 解析令牌 → 写入 UserContext</li>
 * </ol>
 *
 * @author 修仙社团 · 符箓阁
 */
@Component
public class JwtUtils {

    private static final Logger log = LoggerFactory.getLogger(JwtUtils.class);

    /** 签发者（宗门标识） */
    private static final String ISSUER = "cultivation-club";

    /** 令牌过期时间（默认 7 天，单位：毫秒） */
    private static final long EXPIRE_MS = 7 * 24 * 60 * 60 * 1000L;

    /** 签名密钥（由 application.yml 注入，至少 256-bit） */
    private final SecretKey secretKey;

    /**
     * 构造注入密钥。
     *
     * @param secret 从配置文件中读取的密钥字符串
     */
    public JwtUtils(@Value("${jwt.secret:cultivation-club-secret-key-min-256-bits-long!!}") String secret) {
        // 确保密钥长度 ≥ 256 bits（32 bytes），不足则右补 0
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            byte[] padded = new byte[32];
            System.arraycopy(keyBytes, 0, padded, 0, keyBytes.length);
            keyBytes = padded;
        }
        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * 结印 —— 生成 JWT 令牌。
     *
     * @param userId 修士 ID
     * @return JWT 字符串
     */
    public String generateToken(Long userId) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + EXPIRE_MS);

        String token = Jwts.builder()
                .issuer(ISSUER)                     // 签发者
                .subject(String.valueOf(userId))    // 主题 = 修士 ID
                .issuedAt(now)                      // 签发时间
                .expiration(expiration)             // 过期时间
                .signWith(secretKey)                // HMAC-SHA256 签名
                .compact();

        log.debug("【仙门玉符·结印】为修士 [{}] 生成令牌，有效期至 {}", userId, expiration);
        return token;
    }

    /**
     * 解印 —— 从令牌中解析修士 ID。
     *
     * @param token JWT 字符串（不含 "Bearer " 前缀）
     * @return 修士 ID
     * @throws JwtException 令牌无效 / 过期时抛出
     */
    public Long parseUserId(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            Long userId = Long.valueOf(claims.getSubject());
            log.debug("【仙门玉符·解印】令牌有效，修士 ID = {}", userId);
            return userId;

        } catch (ExpiredJwtException e) {
            log.warn("【仙门玉符·碎裂】令牌已过期 → {}", e.getMessage());
            throw e;
        } catch (JwtException e) {
            log.warn("【仙门玉符·伪造】令牌无效 → {}", e.getMessage());
            throw e;
        }
    }


    /**
     * 计算令牌剩余有效时间（毫秒）。
     *
     * @param token JWT 字符串
     * @return 剩余毫秒数；已过期返回 0
     */
    public long getRemainingTime(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            long now = System.currentTimeMillis();
            long exp = claims.getExpiration().getTime();
            return Math.max(0, exp - now);
        } catch (JwtException e) {
            return 0;  // 令牌无效或已过期 → 剩余时间为 0
        }
    }
}
