package com.example.module.activity.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 历练活动实体 —— 对应数据库 {@code activities} 表。
 * <p>
 * 由宗主或长老在宗门内发布，弟子可报名参与。
 * 每场历练含一个唯一的"防伪盐"（qrCodeSalt），用于线下打卡核验。
 * </p>
 *
 * @author 修仙社团 · 历练殿
 */
@Data
@TableName("activity")
public class Activity implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 历练 ID（主键自增） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 主办宗门 ID */
    @TableField("club_id")
    private Long clubId;

    /** 历练标题，如"天机阁·代码筑基集训" */
    private String title;

    /** 历练描述（富文本） */
    private String description;

    /** 历练开始时间 */
    private LocalDateTime startTime;

    /** 历练结束时间 */
    private LocalDateTime endTime;

    /** 历练地点，如"紫霄峰·A201 教室" */
    private String location;

    /**
     * 防伪盐（QR 码防伪标识）。
     * <p>
     * 发布时自动生成 UUID，写入二维码中。
     * 弟子线下扫码打卡时，后台比对 qrCodeSalt 防伪。
     * </p>
     */
    private String qrCodeSalt;

    /** 灵石奖励（积分），默认 0 */
    @TableField("points_reward")
    private Integer spiritStone;

    /** 气运奖励（经验值），默认 0 */
    @TableField("qiyun_reward")
    private Integer fortuneReward;

    /**
     * 历练状态：
     * <ul>
     *     <li>0 —— 蓄势待发（即将开始）</li>
     *     <li>1 —— 历练进行中</li>
     *     <li>2 —— 道缘圆满（已结束）</li>
     *     <li>3 —— 天劫取消（已取消）</li>
     * </ul>
     */
    private Integer status;

    /** 创建时间（自动填充） */
    @TableField(value="created_at",fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

//    /** 更新时间（自动填充） */
//    @TableField(fill = FieldFill.INSERT_UPDATE)
//    private LocalDateTime updatedAt;

//    /** 逻辑删除标记：0-存世 / 1-陨落 */
//    @TableLogic
//    private Integer deleted;
}
