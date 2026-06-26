package com.example.module.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 道缘结契 DTO —— 修士实名绑定学号请求体。
 * <p>
 * 前端提交此表单完成学号绑定，须通过登录拦截器校验（已持有令牌）。
 * </p>
 *
 * @author 修仙社团 · 结缘殿
 */
@Data
public class UserBindDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 学号 —— 道缘信物。
     * <p>
     * 校验规则：
     * <ul>
     *     <li>不能为空</li>
     *     <li>通常为 6~20 位数字（各大学有所不同）</li>
     * </ul>
     * </p>
     */
    @Schema(description = "学号", example = "2024123456")
    @NotBlank(message = "道缘残缺：学号不可为空")
    @Size(min = 6, max = 20, message = "学号须在 6~20 位之间")
    @Pattern(regexp = "^[A-Za-z0-9]+$", message = "学号只能包含字母或数字")
    private String studentId;

    /**
     * 真实姓名 —— 世俗本名。
     * <p>
     * 校验规则：
     * <ul>
     *     <li>不能为空</li>
     *     <li>2~10 个字符（支持中文、英文、·）</li>
     * </ul>
     * </p>
     */
    @Schema(description = "真实姓名", example = "张三")
    @NotBlank(message = "道缘残缺：姓名不可为空")
    @Size(min = 2, max = 10, message = "姓名须在 2~10 个字符之间")
    @Pattern(regexp = "^[\\u4e00-\\u9fa5a-zA-Z·]+$", message = "姓名只能包含中文、英文或 ·")
    private String realName;
}
