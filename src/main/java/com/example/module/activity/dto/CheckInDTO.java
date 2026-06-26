package com.example.module.activity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 签到请求 DTO —— 弟子扫码后提交的签到令。
 *
 * @author 修仙社团 · 历练殿
 */
@Data
public class CheckInDTO {

    /** 历练活动 ID */
    @NotNull(message = "历练ID不可为空")
    private Long activityId;

    /** 防伪盐（从二维码中解析） */
    @NotBlank(message = "签到令不可为空")
    private String salt;
}
