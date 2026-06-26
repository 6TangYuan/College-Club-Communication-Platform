package com.example.module.activity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 历练发布 DTO —— 布道令。
 * <p>
 * 宗主或长老用于发布新的历练活动。
 * </p>
 *
 * @author 修仙社团 · 历练殿
 */
@Data
public class ActivityPublishDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主办宗门 ID */
    @Schema(description = "主办宗门 ID", example = "1")
    @NotNull(message = "宗门不可为空")
    private Long clubId;

    /** 历练标题 */
    @Schema(description = "历练标题", example = "天机阁·代码筑基集训")
    @NotBlank(message = "历练标题不可为空")
    @Size(min = 2, max = 100, message = "标题须在 2~100 字之间")
    private String title;

    /** 历练描述 */
    @Schema(description = "历练描述（可空）", example = "面向初入修途的弟子……")
    @Size(max = 5000, message = "描述不可超过五千字")
    private String description;

    /** 历练开始时间（必须是将来的时间） */
    @Schema(description = "开始时间", example = "2026-07-01T14:00:00")
    @NotNull(message = "开始时间不可为空")
    @Future(message = "开始时间必须是将来之时")
    private LocalDateTime startTime;

    /** 历练结束时间（必须晚于开始时间） */
    @Schema(description = "结束时间（必须晚于开始时间）", example = "2026-07-01T17:00:00")
    @NotNull(message = "结束时间不可为空")
    private LocalDateTime endTime;

    /** 历练地点 */
    @Schema(description = "历练地点", example = "紫霄峰·A201 教室")
    @NotBlank(message = "历练地点不可为空")
    @Size(max = 200, message = "地点不可超过二百字")
    private String location;

    /** 灵石奖励（默认为 0） */
    @Schema(description = "灵石奖励", example = "50")
    @Min(value = 0, message = "灵石不可为负数")
    private Integer spiritStone = 0;

    /** 气运奖励（默认为 0） */
    @Schema(description = "气运奖励", example = "100")
    @Min(value = 0, message = "气运不可为负数")
    private Integer fortuneReward = 0;
}
