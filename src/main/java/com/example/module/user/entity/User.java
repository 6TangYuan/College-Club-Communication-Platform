package com.example.module.user.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 修士实体 —— 对应数据库 {@code user} 表。
 * <p>
 * 每一行代表一位注册修士（微信用户），
 * 登录后若未绑定学号则为"散修"，绑定后正式"入世"。
 * </p>
 *
 * @author 修仙社团 · 名册殿
 */
@Data
@TableName("user")
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 修士 ID（主键自增） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 微信 OpenID（唯一标识） */
    private String openId;

    /** 微信昵称 */
    private String nickname;

    /** 微信头像 URL */
    private String avatar;

    /** 学号（绑定后填入，全局唯一） */
    private String studentId;

    /** 真实姓名（绑定后填入） */
    private String realName;

    /** 道缘结成时间（创建时间，自动填充） */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /** 道行精进时间（更新时间，自动填充） */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    /** 灵石（积分） */
    private Integer spiritStone;

    /** 气运值（经验） */
    private Integer fortune;

    /** 逻辑删除标记：0-存世 / 1-陨落 */
    @TableLogic
    private Integer deleted;
}
