package com.example.common.exception;

import com.example.common.R;

/**
 * 自定义业务异常 —— 修仙风格命名"心魔劫"。
 * <p>
 * 当业务逻辑不满足预期时抛出本异常，由 {@link GlobalExceptionHandler} 统一捕获
 * 并转换为 {@link R} 对象返回前端。
 * </p>
 *
 * <h3>典型用法</h3>
 * <pre>{@code
 *   // 仅传消息，默认 500
 *   throw new BusinessException("灵石不足，无法突破");
 *
 *   // 自定义 code + message
 *   throw new BusinessException(400, "功法品阶不匹配");
 *
 *   // 使用 R 常量
 *   throw new BusinessException(R.FORBIDDEN, "未结道缘，请先绑定学号");
 * }</pre>
 *
 * @author 修仙社团 · 戒律堂
 */
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** 业务状态码 */
    private final int code;

    /**
     * 构造：仅消息（默认状态码 500 系统异常）。
     *
     * @param message 异常描述
     */
    public BusinessException(String message) {
        super(message);
        this.code = R.ERROR;
    }

    /**
     * 构造：自定义状态码 + 消息。
     *
     * @param code    业务状态码
     * @param message 异常描述
     */
    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    /**
     * 构造：自定义状态码 + 消息 + 原始异常（用于异常链）。
     *
     * @param code    业务状态码
     * @param message 异常描述
     * @param cause   原始异常
     */
    public BusinessException(int code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    /**
     * 构造：仅消息 + 原始异常（默认状态码 500）。
     *
     * @param message 异常描述
     * @param cause   原始异常
     */
    public BusinessException(String message, Throwable cause) {
        super(message, cause);
        this.code = R.ERROR;
    }

    // ==================== Getter ====================

    public int getCode() {
        return code;
    }
}
