package com.example.module.activity.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 签到记录实体 —— 对应数据库 {@code check_in} 表。
 * <p>
 * 弟子扫码签到后在此留下修行足迹。一人一练只能签到一次。
 * </p>
 *
 * @author 修仙社团 · 历练殿
 */
@Data
@TableName("check_in")
public class CheckIn implements Serializable {

    private static final long serialVersionUID = 1L;


    /** 签到 ID（主键自增） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 历练活动 ID */
    @TableField("activity_id")
    private Long activityId;

    /** 签到修士 ID */
    @TableField("user_id")
    private Long userId;

    /** 签到时间（自动填充） */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
