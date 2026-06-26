package com.example.module.auth.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.common.R;
import com.example.common.context.UserContext;
import com.example.common.exception.BusinessException;
import com.example.common.utils.JwtUtils;
import com.example.module.auth.dto.UserBindDTO;
import com.example.module.user.entity.User;
import com.example.module.user.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 修士入世服务 —— 修仙风格命名"接引殿"。
 * <p>
 * 掌管修士的微信登录与学号绑定两大核心业务。
 * </p>
 *
 * @author 修仙社团 · 接引殿
 */
@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserMapper userMapper;
    private final JwtUtils jwtUtils;
    private final RedisTemplate<String, Object> redisTemplate;

    public AuthService(UserMapper userMapper, JwtUtils jwtUtils,RedisTemplate<String, Object> redisTemplate) {
        this.userMapper = userMapper;
        this.jwtUtils = jwtUtils;
        this.redisTemplate = redisTemplate;
    }


    /**
     * 令牌销毁 —— 将 token 加入 Redis 黑名单。
     * <p>
     * 黑名单 key = "token:blacklist:<token>"
     * 过期时间 = token 剩余有效时间（用 JWT 解析出的过期时间 - 当前时间）
     * </p>
     */
    public void logout(String token) {
        // 计算 token 剩余有效时间
        long remainingMs = jwtUtils.getRemainingTime(token);
        if (remainingMs > 0) {
            redisTemplate.opsForValue().set(
                    "token:blacklist:" + token,
                    "1",
                    Duration.ofMillis(remainingMs)
            );
            log.info("【接引殿】令牌已纳入黑名单 → 剩余 {}ms 后自动清除", remainingMs);
        }
    }

    // ==================== 1. 微信登录 ====================

    /**
     * 微信登录（H5/Web 端） —— 天降灵缘。
     * <p>
     * 流程：
     * <ol>
     *     <li>前端拿到微信授权码 {@code code}</li>
     *     <li>后端调用微信官方接口换取 openId 及用户信息</li>
     *     <li>根据 openId 查找或创建本地修士记录</li>
     *     <li>生成 JWT 令牌并返回</li>
     * </ol>
     * </p>
     *
     * <h3>关于微信 API 调用</h3>
     * <p>
     * 此处预留了 HTTP 请求的占位位置，当前使用 Mock 逻辑模拟微信返回。
     * 正式接入时，取消注释 {@code callWechatApi(code)} 方法内的 HTTP 调用即可。
     * </p>
     *
     * @param code 微信授权码（前端通过微信 JS-SDK 获取）
     * @return 含 JWT 令牌 + 用户基本信息的 Map
     */
    @Transactional
    public Map<String, Object> wxLogin(String code) {
        // -------- Step 1：调用微信 API 换取 openId（当前 Mock） --------
        Map<String, String> wxUser = callWechatApi(code);
        String openId = wxUser.get("openId");
        String nickname = wxUser.get("nickname");
        String avatar = wxUser.get("avatar");

        log.info("【接引殿】微信登录 → openId={}, nickname={}", openId, nickname);

        // -------- Step 2：根据 openId 查找或创建本地修士 --------
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getOpenId, openId)
        );

        if (user == null) {
            // 首次登录 → 创建新修士（此时尚未绑定学号，为"散修"状态）
            user = new User();
            user.setOpenId(openId);
            user.setNickname(nickname);
            user.setAvatar(avatar);
            user.setCreatedAt(LocalDateTime.now());
            user.setUpdatedAt(LocalDateTime.now());
            userMapper.insert(user);
            log.info("【接引殿】新修士入世 → userId={}", user.getId());
        } else {
            // 老修士归来 → 更新昵称和头像（微信可能变更）
            user.setNickname(nickname);
            user.setAvatar(avatar);
            user.setUpdatedAt(LocalDateTime.now());
            userMapper.updateById(user);
            log.info("【接引殿】修士重归 → userId={}", user.getId());
        }

        // -------- Step 3：生成 JWT 令牌 --------
        String token = jwtUtils.generateToken(user.getId());

        // -------- Step 4：组装返回数据 --------
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", user.getId());
        result.put("nickname", user.getNickname());
        result.put("avatar", user.getAvatar());
        result.put("studentId", user.getStudentId());    // null 表示尚未绑定
        result.put("realName", user.getRealName());      // null 表示尚未绑定
        return result;
    }

    // ==================== 2. 学号实名绑定 ====================

    /**
     * 道缘结契 —— 学号实名绑定。
     * <p>
     * <b>核心逻辑（防重复绑定）</b>：
     * <ol>
     *     <li>从 {@link UserContext} 中取出当前登录的修士 ID</li>
     *     <li>查询数据库：该学号是否已被<b>其他修士</b>绑定</li>
     *     <li>若已被他人占用 → 抛出 403 业务异常："该学号已被占用"</li>
     *     <li>若未被占用（或仅被当前用户自己绑定） → 更新当前修士的学号和姓名</li>
     * </ol>
     * </p>
     *
     * @param dto 绑定表单（含学号、姓名）
     */
    @Transactional
    public void bind(UserBindDTO dto) {
        // -------- Step 1：获取当前登录修士 --------
        Long currentUserId = UserContext.get();
        if (currentUserId == null) {
            throw new BusinessException(R.UNAUTHORIZED, "未入仙门，请先登录");
        }

        log.info("【接引殿】修士 [{}] 申请绑定学号 → studentId={}, realName={}",
                currentUserId, dto.getStudentId(), dto.getRealName());

        // -------- Step 2：查询当前修士信息 --------
        User currentUser = userMapper.selectById(currentUserId);
        if (currentUser == null) {
            throw new BusinessException(R.ERROR, "修士不存在，天道记录有缺");
        }

        // -------- Step 3：校验学号是否已被其他修士绑定 --------
        // 关键 SQL：SELECT * FROM user WHERE student_id = ? AND id != ? AND deleted = 0
        User occupiedUser = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getStudentId, dto.getStudentId())
                        .ne(User::getId, currentUserId)   // 排除自己（允许重复绑定同一学号给自己的情况）
        );

        if (occupiedUser != null) {
            log.warn("【接引殿】学号 [{}] 已被修士 [{}] 占用，当前修士 [{}] 绑定失败",
                    dto.getStudentId(), occupiedUser.getId(), currentUserId);
            throw new BusinessException(
                    R.FORBIDDEN,
                    "该学号 [" + dto.getStudentId() + "] 已被其他修士绑定，道缘不可共享"
            );
        }

        // -------- Step 4：执行绑定 --------
        currentUser.setStudentId(dto.getStudentId());
        currentUser.setRealName(dto.getRealName());
        currentUser.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(currentUser);

        log.info("【接引殿】修士 [{}] 道缘结契成功 → studentId={}", currentUserId, dto.getStudentId());
    }

    // ==================== 私有方法：微信 API 调用（Mock） ====================

    /**
     * 调用微信官方 API，用授权码换取用户信息。
     * <p>
     * 当前为 Mock 实现，正式上线时替换为真实 HTTP 请求。
     * 微信接口文档：https://developers.weixin.qq.com/doc/offiaccount/OA_Web_Apps/Wechat_webpage_authorization.html
     * </p>
     *
     * <pre>{@code
     * // 正式接入示例（使用 RestTemplate）：
     * String url = "https://api.weixin.qq.com/sns/oauth2/access_token"
     *     + "?appid=" + appId
     *     + "&secret=" + appSecret
     *     + "&code=" + code
     *     + "&grant_type=authorization_code";
     * WxAccessTokenResponse resp = restTemplate.getForObject(url, WxAccessTokenResponse.class);
     * // 再用 access_token + openid 拉取用户信息……
     * }</pre>
     *
     * @param code 微信授权码
     * @return 模拟的微信用户信息
     */
    private Map<String, String> callWechatApi(String code) {
        log.info("【接引殿·Mock】模拟调用微信 API → code={}", code);

        Map<String, String> mockUser = new HashMap<>();
        // 用 code 的 hashCode 生成一个伪 openId，保证同一 code 返回同一用户
        mockUser.put("openId", "wx_mock_openid_" + Math.abs(code.hashCode() % 10000));
        mockUser.put("nickname", "散修·未命名");
        mockUser.put("avatar", "https://avatar.example.com/default.png");

        /*
         * TODO: 正式接入微信登录时，替换为：
         *
         *   // 1. 换取 access_token
         *   RestTemplate rest = new RestTemplate();
         *   String accessTokenUrl = String.format(
         *       "https://api.weixin.qq.com/sns/oauth2/access_token?appid=%s&secret=%s&code=%s&grant_type=authorization_code",
         *       appId, appSecret, code);
         *   Map<String, Object> tokenResp = rest.getForObject(accessTokenUrl, Map.class);
         *
         *   // 2. 拉取用户信息
         *   String userInfoUrl = String.format(
         *       "https://api.weixin.qq.com/sns/userinfo?access_token=%s&openid=%s",
         *       tokenResp.get("access_token"), tokenResp.get("openid"));
         *   Map<String, Object> userInfo = rest.getForObject(userInfoUrl, Map.class);
         *
         *   // 3. 组装返回
         *   Map<String, String> result = new HashMap<>();
         *   result.put("openId", (String) userInfo.get("openid"));
         *   result.put("nickname", (String) userInfo.get("nickname"));
         *   result.put("avatar", (String) userInfo.get("headimgurl"));
         *   return result;
         */

        return mockUser;
    }
}
