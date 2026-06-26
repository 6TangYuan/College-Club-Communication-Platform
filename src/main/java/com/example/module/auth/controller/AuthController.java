package com.example.module.auth.controller;

import com.example.common.R;
import com.example.module.auth.dto.UserBindDTO;
import com.example.module.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 修士入世控制器 —— 修仙风格命名"山门渡口"。
 * <p>
 * 掌管修士的登录与身份绑定两大入口。
 * </p>
 *
 * @author 修仙社团 · 接引殿
 */
@Tag(name = "山门渡口 · 认证模块", description = "微信登录、学号实名绑定")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // ==================== 接口 1：微信登录 ====================

    /**
     * 天降灵缘 —— 微信授权登录。
     * <p>
     * 此接口无需登录令牌（在拦截器白名单中）。
     * 前端传入微信授权码，后端换取用户信息并返回 JWT。
     * </p>
     *
     * <h3>请求示例</h3>
     * <pre>{@code
     *   POST /api/auth/wx-login
     *   Content-Type: application/json
     *
     *   { "code": "081xAb000xYZ1z1FNW100xbYhO2xAb0B" }
     * }</pre>
     *
     * <h3>响应示例</h3>
     * <pre>{@code
     *   {
     *     "code": 200,
     *     "message": "success",
     *     "data": {
     *       "token": "eyJhbGciOiJIUzI1NiJ9...",
     *       "userId": 1,
     *       "nickname": "散修·未命名",
     *       "avatar": "https://...",
     *       "studentId": null,
     *       "realName": null
     *     }
     *   }
     * }</pre>
     *
     * @param body 请求体，包含微信授权码 {@code code}
     * @return 登录结果（含 JWT 令牌 + 用户信息）
     */
    @Operation(summary = "微信授权登录", description = "前端传入微信授权码 code，后端换取用户信息并返回 JWT 令牌。免登录即可访问。")
    @ApiResponse(responseCode = "200", description = "登录成功，返回 token + 用户信息")
    @ApiResponse(responseCode = "400", description = "缺少授权码 code")
    @PostMapping("/wx-login")
    public R<Map<String, Object>> wxLogin(@RequestBody Map<String, String> body) {
        String code = body.get("code");

        if (code == null || code.isBlank()) {
            log.warn("【山门渡口】微信登录缺少授权码");
            return R.error(400, "天道残缺：缺少微信授权码 code");
        }

        log.info("【山门渡口】收到微信登录请求 → code={}", code.substring(0, Math.min(8, code.length())) + "...");

        Map<String, Object> result = authService.wxLogin(code);
        return R.ok("仙途坦荡，登录成功", result);
    }

    // ==================== 接口 2：学号实名绑定 ====================

    /**
     * 道缘结契 —— 学号实名绑定。
     * <p>
     * <b>此接口需要登录令牌</b>（由 JWT 拦截器校验）。
     * 传入学号和真实姓名，完成修士的实名认证。
     * </p>
     *
     * <h3>请求示例</h3>
     * <pre>{@code
     *   POST /api/auth/bind
     *   Authorization: Bearer <token>
     *   Content-Type: application/json
     *
     *   { "studentId": "2024123456", "realName": "张三" }
     * }</pre>
     *
     * <h3>响应示例（成功）</h3>
     * <pre>{@code
     *   { "code": 200, "message": "道缘已结，绑定成功", "data": null }
     * }</pre>
     *
     * <h3>响应示例（学号被占用）</h3>
     * <pre>{@code
     *   { "code": 403, "message": "该学号 [2024123456] 已被其他修士绑定，道缘不可共享", "data": null }
     * }</pre>
     *
     * @param dto 绑定表单（经过 @Valid 校验）
     * @return 绑定结果
     */
    @Operation(summary = "学号实名绑定", description = "传入学号和真实姓名完成实名认证。需要先登录（Header 携带 Bearer token）。同一学号只能绑定一个微信账号。")
    @ApiResponse(responseCode = "200", description = "绑定成功")
    @ApiResponse(responseCode = "403", description = "该学号已被其他用户绑定")
    @PostMapping("/bind")
    public R<Void> bind(@Valid @RequestBody UserBindDTO dto) {
        log.info("【山门渡口】收到学号绑定请求 → studentId={}, realName={}",
                dto.getStudentId(), dto.getRealName());

        authService.bind(dto);
        return R.ok("道缘已结，绑定成功");
    }

    @Operation(summary = "退出登录", description = "将当前令牌加入黑名单，使其在有效期内也无法使用。需登录。")
    @PostMapping("/logout")
    public R<Void> logout(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            authService.logout(token);
        }
        return R.ok("仙途暂歇，令牌已销毁");
    }

}
