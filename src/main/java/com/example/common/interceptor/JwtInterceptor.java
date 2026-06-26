package com.example.common.interceptor;

import com.example.common.R;
import com.example.common.context.UserContext;
import com.example.common.exception.BusinessException;
import com.example.common.utils.JwtUtils;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

/**
 * JWT 拦截器 —— 修仙风格命名"护山大阵"。
 * <p>
 * 在请求到达 Controller 之前拦截，完成以下工序：
 * <ol>
 *     <li>从 Header 中提取 Authorization: Bearer <token></li>
 *     <li>调用 {@link JwtUtils#parseUserId(String)} 校验令牌</li>
 *     <li>校验通过 → 写入 {@link UserContext}</li>
 *     <li>校验失败 → 抛出 {@link BusinessException}（code=401）</li>
 *     <li>请求结束 → 清除 {@link UserContext}（防止内存泄漏）</li>
 * </ol>
 * </p>
 *
 * @author 修仙社团 · 阵法院
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(JwtInterceptor.class);

    /** HTTP Header 中携带令牌的键名 */
    private static final String AUTH_HEADER = "Authorization";

    /** Bearer 令牌前缀 */
    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtUtils jwtUtils;

    private final RedisTemplate<String, Object> redisTemplate;
    public JwtInterceptor(JwtUtils jwtUtils,RedisTemplate<String, Object> redisTemplate) {
        this.jwtUtils = jwtUtils;
        this.redisTemplate=redisTemplate;
    }

    /**
     * 山门盘查 —— 请求前置处理。
     *
     * @return {@code true} 放行；抛出异常则拦截
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) {

        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        // -------- 1. 提取 Authorization Header --------
        String authHeader = request.getHeader(AUTH_HEADER);

        if (!StringUtils.hasText(authHeader) || !authHeader.startsWith(BEARER_PREFIX)) {
            log.warn("【护山大阵】请求无令牌 → URI={}", request.getRequestURI());
            throw new BusinessException(R.UNAUTHORIZED, "未入仙门，请先登录");
        }

        // -------- 2. 截取纯 token（去掉 "Bearer " 前缀） --------
        String token = authHeader.substring(BEARER_PREFIX.length());
        log.info("【调试】接收到的原始token: [{}], 长度: {}", token, token.length());
        if (!StringUtils.hasText(token)) {
            log.warn("【护山大阵】令牌为空 → URI={}", request.getRequestURI());
            throw new BusinessException(R.UNAUTHORIZED, "令牌为空，请重新登录");
        }

        // -------- 2.5：黑名单校验（令牌是否已主动销毁） --------
        String blacklistKey = "token:blacklist:" + token;
        // 需要注入 RedisTemplate
        if (Boolean.TRUE.equals(redisTemplate.hasKey(blacklistKey))) {
            log.warn("【护山大阵】令牌已销毁（黑名单中） → URI={}", request.getRequestURI());
            throw new BusinessException(R.UNAUTHORIZED, "令牌已销毁，请重新入仙门");
        }
        // -------- 3. 校验并解析令牌 --------
        try {
            Long userId = jwtUtils.parseUserId(token);
            // 写入当前线程上下文
            UserContext.set(userId);
            log.debug("【护山大阵】令牌校验通过 → 修士 ID={}", userId);

        } catch (ExpiredJwtException e) {
            log.warn("【护山大阵】令牌已过期 → URI={}", request.getRequestURI());
            throw new BusinessException(R.UNAUTHORIZED, "令牌已碎，请重新入仙门");

        } catch (JwtException e) {
            log.warn("【护山大阵】令牌无效 → URI={}", request.getRequestURI());
            throw new BusinessException(R.UNAUTHORIZED, "令牌有诈，山门不容");
        }

        return true;
    }

    /**
     * 灵犀归元 —— 请求完成后清除 ThreadLocal。
     * <p>
     * 无论请求成功还是异常，均会执行此方法，确保不发生内存泄漏。
     * </p>
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        UserContext.clear();
        log.debug("【护山大阵】请求结束，已清除 UserContext");
    }
}
