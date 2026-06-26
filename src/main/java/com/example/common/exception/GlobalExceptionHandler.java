package com.example.common.exception;

import com.example.common.R;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * 全局异常处理器 —— 修仙风格命名"天劫护盾阵"。
 * <p>
 * 拦截 Controller 层抛出的所有异常，统一转换为 {@link R} 返回，
 * 前端只需根据 {@code R.code} 做分支处理。
 * </p>
 *
 * <h3>拦截链路</h3>
 * <ol>
 *     <li>{@link BusinessException} —— 心魔劫（已知业务异常）</li>
 *     <li>{@link MethodArgumentNotValidException} —— 护山大阵校验（参数校验失败）</li>
 *     <li>{@link Exception} —— 天道反噬兜底（未知异常）</li>
 * </ol>
 *
 * @author 修仙社团 · 阵法院
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // ==================== 1. 自定义业务异常 ====================

    /**
     * 心魔劫 —— 已知业务逻辑异常。
     * <p>
     * 直接使用 {@link BusinessException} 中携带的 code 和 message 构造响应。
     * </p>
     */
    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.OK)
    public R<Void> handleBusinessException(BusinessException e) {
        log.warn("【心魔劫】业务异常 → code={}, message={}", e.getCode(), e.getMessage());
        return R.error(e.getCode(), e.getMessage());
    }

    // ==================== 2. 参数校验异常 ====================

    /**
     * 护山大阵 —— 方法参数校验失败（@Valid / @Validated）。
     * <p>
     * 提取所有字段校验失败信息，拼接为易读字符串。
     * </p>
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.OK)
    public R<Void> handleMethodArgumentNotValid(MethodArgumentNotValidException e) {
        String errorMsg = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("；"));

        log.warn("【护山大阵】参数校验失败 → {}", errorMsg);
        return R.error(400, errorMsg);
    }

    // ==================== 3. 请求体缺失/格式错误 ====================

    /**
     * 灵气枯竭 —— 请求体为空或 JSON 格式错误。
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.OK)
    public R<Void> handleHttpMessageNotReadable(HttpMessageNotReadableException e) {
        log.warn("【灵气枯竭】请求体解析失败 → {}", e.getMessage());
        return R.error(400, "灵气不足，请求体为空或格式有误");
    }

    // ==================== 4. 必填参数缺失 ====================

    /**
     * 灵根残缺 —— 缺少必填的请求参数。
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseStatus(HttpStatus.OK)
    public R<Void> handleMissingParam(MissingServletRequestParameterException e) {
        log.warn("【灵根残缺】缺少必填参数 → {}", e.getParameterName());
        return R.error(400, "灵根残缺：缺少必填参数 [" + e.getParameterName() + "]");
    }

    // ==================== 5. 兜底：未预料的异常 ====================

    /**
     * 天道反噬 —— 未捕获的未知异常，统一兜底为 500。
     * <p>
     * <b>注意：</b>此处必须打印完整堆栈，便于事后追溯因果。
     * </p>
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.OK)
    public R<Void> handleException(Exception e) {
        log.error("【天道反噬】未捕获异常 → type={}, message={}", e.getClass().getSimpleName(), e.getMessage(), e);
        return R.error(R.ERROR, "天道反噬，元婴震荡——服务器内部异常，请稍后再试");
    }
}
