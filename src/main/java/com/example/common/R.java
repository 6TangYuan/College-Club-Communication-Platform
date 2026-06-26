package com.example.common;

import java.io.Serializable;

/**
 * 统一响应封装 —— 修仙风格命名，寓意"道韵回响"。
 * <p>
 * 所有 Controller 返回值统一使用本类包裹，前端可按 {@code code} 判断成败：
 * <ul>
 *     <li>{@link #SUCCESS 200} —— 仙途坦荡（成功）</li>
 *     <li>{@link #UNAUTHORIZED 401} —— 未入仙门（未登录）</li>
 *     <li>{@link #FORBIDDEN 403} —— 未结道缘（未实名绑定学号）</li>
 *     <li>{@link #ERROR 500} —— 天道反噬（系统异常）</li>
 * </ul>
 *
 * @param <T> 响应数据范型
 * @author 修仙社团 · 道法部
 */
public class R<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    // ==================== 状态码常量（道韵令） ====================

    /** 仙途坦荡 —— 请求成功 */
    public static final int SUCCESS = 200;

    /** 未入仙门 —— 未登录 / token 失效 */
    public static final int UNAUTHORIZED = 401;

    /** 未结道缘 —— 实名/学号未绑定 */
    public static final int FORBIDDEN = 403;

    /** 天道反噬 —— 服务端异常 */
    public static final int ERROR = 500;

    // ==================== 字段 ====================

    /** 状态码 */
    private int code;

    /** 提示消息 */
    private String message;

    /** 响应数据（范型） */
    private T data;

    // ==================== 构造器（私有，强制通过静态方法创建） ====================

    private R() {
    }

    private R(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    // ==================== 静态工厂：成功 ====================

    /**
     * 成功（无数据）。
     * <pre>{@code
     *   return R.ok("炼气成功");
     * }</pre>
     */
    public static <T> R<T> ok() {
        return new R<>(SUCCESS, "success", null);
    }

    /**
     * 成功（自定义消息）。
     * <pre>{@code
     *   return R.ok("结丹成功");
     * }</pre>
     */
    public static <T> R<T> ok(String message) {
        return new R<>(SUCCESS, message, null);
    }

    /**
     * 成功（携带数据）。
     * <pre>{@code
     *   return R.ok(user);                       // message 默认 "success"
     *   return R.ok("元婴凝聚", cultivationData); // 自定义 message
     * }</pre>
     */
    public static <T> R<T> ok(String message, T data) {
        return new R<>(SUCCESS, message, data);
    }

    /**
     * 成功（携带数据，默认消息）。
     */
    public static <T> R<T> ok(T data) {
        return new R<>(SUCCESS, "success", data);
    }

    // ==================== 静态工厂：失败 ====================

    /**
     * 失败（自定义状态码 + 消息）。
     * <pre>{@code
     *   return R.error(401, "令牌已碎，请重新入仙门");
     *   return R.error(403, "道缘未结，请先绑定学号");
     *   return R.error(500, "天道反噬，元婴溃散");
     * }</pre>
     */
    public static <T> R<T> error(int code, String message) {
        return new R<>(code, message, null);
    }

    /**
     * 失败（仅消息，默认 500 系统异常）。
     */
    public static <T> R<T> error(String message) {
        return new R<>(ERROR, message, null);
    }

    // ==================== 链式调用（道韵流式） ====================

    /**
     * 链式设置状态码。
     * <pre>{@code
     *   R.ok().code(200).message("筑基圆满").data(cultivationLog);
     * }</pre>
     */
    public R<T> code(int code) {
        this.code = code;
        return this;
    }

    /**
     * 链式设置消息。
     */
    public R<T> message(String message) {
        this.message = message;
        return this;
    }

    /**
     * 链式设置数据。
     */
    public R<T> data(T data) {
        this.data = data;
        return this;
    }

    // ==================== 快捷工厂：特定场景 ====================

    /**
     * 未登录（401）快捷方法。
     */
    public static <T> R<T> unauthorized() {
        return new R<>(UNAUTHORIZED, "未入仙门，请先登录", null);
    }

    /**
     * 未登录（401）自定义消息。
     */
    public static <T> R<T> unauthorized(String message) {
        return new R<>(UNAUTHORIZED, message, null);
    }

    /**
     * 未实名（403）快捷方法。
     */
    public static <T> R<T> forbidden() {
        return new R<>(FORBIDDEN, "未结道缘，请先绑定学号", null);
    }

    /**
     * 未实名（403）自定义消息。
     */
    public static <T> R<T> forbidden(String message) {
        return new R<>(FORBIDDEN, message, null);
    }

    // ==================== Getter / Setter ====================

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    // ==================== Object 方法 ====================

    @Override
    public String toString() {
        return "R{" +
                "code=" + code +
                ", message='" + message + '\'' +
                ", data=" + data +
                '}';
    }
}
