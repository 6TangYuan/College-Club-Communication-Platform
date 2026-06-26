package com.example.module.club.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 宗门实体 —— 对应数据库 {@code clubs} 表。
 * <p>
 * 每个宗门代表一个大学社团。宗门由宗主创建，可有多位长老协管，
 * 弟子可在宗门报名参与历练活动。
 * </p>
 *
 * @author 修仙社团 · 宗门殿
 */
@Data
@TableName("club")
public class Club implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 宗门 ID（主键自增） */
    @TableId(type = IdType.AUTO)
    private Long id;


    /** 官方社团名（学校备案全称），如"计算机科学与技术协会" */
    @TableField("official_name")
    private String officialName;

    /** 宗门名（修仙风格别名），如"天机阁"、"剑修院" */
    @TableField("sect_name")
    private String clubName;

    /** 宗门徽章 Logo URL */
    @TableField("logo_url")
    private String logo;

    /** 宗门标语（slogan），如"格物致知，以代码悟道" */
    private String slogan;

    /** 多媒体介绍（富文本 HTML / Markdown），可嵌入图片、视频 */
    @TableField("introduction")
    private String description;

    /**
     * 宗门标签，以逗号分隔（如 "零基础,每周无压力,竞赛"）。
     * <p>
     * 前端以标签云展示，后端以 FIND_IN_SET / LIKE 筛选。
     * </p>
     */
    @TableField(exist = false)
    private String tags;

    /** 宗主 ID（关联 user 表） */
    @TableField("leader_user_id")
    private Long ownerId;

    /** 气运值（人气积分，默认 0） */
    @TableField("qiyun_points")
    private Integer fortune;

    /**
     * 宗门状态：
     * <ul>
     *     <li>1 —— 开山纳新（运营中）</li>
     *     <li>0 —— 封山修养（已停用）</li>
     * </ul>
     */
    private Integer status;

    /** 开宗时间（创建时间，自动填充） */
    @TableField(value="created_at",fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /** 宗门变迁时间（更新时间，自动填充） */
    @TableField(value="updated_at",fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    /** 逻辑删除标记：0-存世 / 1-陨落 */
//    @TableLogic
//    private Integer deleted;
}
