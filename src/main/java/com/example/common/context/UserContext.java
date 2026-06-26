package com.example.common.context;

/**
 * 当前修士上下文 —— 修仙风格命名"灵犀一线"。
 * <p>
 * 基于 {@link ThreadLocal} 存储当前请求的修士 ID，
 * 使得 Service 层在任何位置都能取到当前登录用户，无需层层传参。
 * </p>
 *
 * <h3>生命周期</h3>
 * <ol>
 *     <li>{@link JwtInterceptor} 校验令牌通过 → 调用 {@link #set(Long)} 写入</li>
 *     <li>Service / Controller 任意位置 → 调用 {@link #get()} 读取</li>
 *     <li>请求结束 → {@link #clear()} 清除（防止内存泄漏和线程池数据串扰）</li>
 * </ol>
 *
 * <h3>使用示例</h3>
 * <pre>{@code
 *   // 在 Service 中获取当前修士
 *   Long currentUserId = UserContext.get();
 *   if (currentUserId == null) {
 *       throw new BusinessException(R.UNAUTHORIZED, "未入仙门");
 *   }
 * }</pre>
 *
 * @author 修仙社团 · 灵犀阁
 */
public class UserContext {

    private static final ThreadLocal<Long> USER_HOLDER = new ThreadLocal<>();

    private UserContext() {
        // 工具类，禁止实例化
    }

    /**
     * 灵犀入体 —— 将当前修士 ID 绑定到线程。
     *
     * @param userId 修士 ID
     */
    public static void set(Long userId) {
        USER_HOLDER.set(userId);
    }

    /**
     * 灵犀感应 —— 获取当前线程绑定的修士 ID。
     *
     * @return 修士 ID；若未登录则返回 {@code null}
     */
    public static Long get() {
        return USER_HOLDER.get();
    }

    /**
     * 灵犀归元 —— 清除线程绑定的修士 ID。
     * <p>
     * <b>必须</b>在请求结束后调用（通常由拦截器的 afterCompletion 触发），
     * 否则在线程池复用场景下会导致用户数据串扰。
     * </p>
     */
    public static void clear() {
        USER_HOLDER.remove();
    }
}
