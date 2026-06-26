package com.example.module.club.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 宗门成员实体 —— 对应数据库 {@code club_members} 表。
 * <p>
 * 记录修士与宗门的多对多关联，以及该成员在宗门中的身份。
 * </p>
 *
 * <h3>角色说明</h3>
 * <ul>
 *     <li>{@code ZONGZHU} —— 宗主（创始者，拥有最高管理权）</li>
 *     <li>{@code ZHANGLAO} —— 长老（可发布活动、审批入宗申请）</li>
 *     <li>{@code DIZI} —— 弟子（普通成员，可报名活动）</li>
 * </ul>
 *
 * @author 修仙社团 · 宗门殿
 */
@Data
@TableName("club_members")
public class ClubMember implements Serializable {

    private static final long serialVersionUID = 1L;

    // ==================== 角色常量 ====================

    /** 宗主 */
    public static final String ROLE_ZONGZHU = "ZONGZHU";

    /** 长老 */
    public static final String ROLE_ZHANGLAO = "ZHANGLAO";

    /** 弟子 */
    public static final String ROLE_DIZI = "DIZI";

    // ==================== 字段 ====================

    /** 关联 ID（主键自增） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 宗门 ID */
    private Long clubId;

    /** 修士 ID */
    private Long userId;

    /**
     * 宗门角色：
     * <ul>
     *     <li>{@link #ROLE_ZONGZHU}</li>
     *     <li>{@link #ROLE_ZHANGLAO}</li>
     *     <li>{@link #ROLE_DIZI}</li>
     * </ul>
     */
    private String role;

    /** 入宗时间 */
    private LocalDateTime joinedAt;

    /** 创建时间（自动填充） */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /** 更新时间（自动填充） */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
