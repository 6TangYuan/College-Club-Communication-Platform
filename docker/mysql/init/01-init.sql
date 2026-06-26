-- ========================================================
--  修仙社团 · 乾坤初开（数据库初始化脚本）
--  Docker Compose 首次启动时自动执行
-- ========================================================

CREATE DATABASE IF NOT EXISTS cultivation_club
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE cultivation_club;

-- ==================== 1. 修士表 ====================
CREATE TABLE IF NOT EXISTS user (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '修士ID',
    open_id      VARCHAR(128)  NOT NULL COMMENT '微信OpenID',
    nickname     VARCHAR(64)   DEFAULT '' COMMENT '微信昵称',
    avatar       VARCHAR(512)  DEFAULT '' COMMENT '头像URL',
    student_id   VARCHAR(32)   DEFAULT NULL COMMENT '学号（绑定后填入）',
    real_name    VARCHAR(32)   DEFAULT NULL COMMENT '真实姓名',
    spirit_stone INT           DEFAULT 0 COMMENT '灵石积分',
    fortune      INT           DEFAULT 0 COMMENT '气运值',
    created_at   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '入道时间',
    updated_at   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '精进时间',
    deleted      TINYINT       DEFAULT 0 COMMENT '逻辑删除: 0-存世 1-陨落',
    UNIQUE KEY uk_open_id (open_id),
    UNIQUE KEY uk_student_id (student_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='修士名录';

-- ==================== 2. 宗门表 ====================
CREATE TABLE IF NOT EXISTS club (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '宗门ID',
    official_name VARCHAR(128)  NOT NULL COMMENT '官方社团名',
    sect_name     VARCHAR(64)   NOT NULL COMMENT '宗门名（修仙别名）',
    logo_url      VARCHAR(512)  DEFAULT '' COMMENT '宗门徽章',
    slogan        VARCHAR(256)  DEFAULT '' COMMENT '宗门标语',
    introduction  TEXT          COMMENT '宗门介绍（富文本）',
    tags          VARCHAR(512)  DEFAULT '' COMMENT '标签（逗号分隔）',
    leader_user_id BIGINT       NOT NULL COMMENT '宗主ID',
    qiyun_points  INT           DEFAULT 0 COMMENT '气运值',
    status        TINYINT       DEFAULT 0 COMMENT '状态: 0-运营中 1-封山修养',
    created_at    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '开宗时间',
    updated_at    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '变迁时间',
    KEY idx_leader (leader_user_id),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='宗门';

-- ==================== 3. 宗门成员表 ====================
CREATE TABLE IF NOT EXISTS club_member (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '成员关系ID',
    club_id    BIGINT NOT NULL COMMENT '宗门ID',
    user_id    BIGINT NOT NULL COMMENT '修士ID',
    role       VARCHAR(16) DEFAULT 'disciple' COMMENT '角色: elder-长老 disciple-弟子',
    joined_at  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
    UNIQUE KEY uk_club_user (club_id, user_id),
    KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='宗门成员';

-- ==================== 4. 历练活动表 ====================
CREATE TABLE IF NOT EXISTS activity (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '历练ID',
    club_id       BIGINT        NOT NULL COMMENT '主办宗门ID',
    title         VARCHAR(128)  NOT NULL COMMENT '历练标题',
    description   TEXT          COMMENT '历练描述',
    start_time    DATETIME      NOT NULL COMMENT '开始时间',
    end_time      DATETIME      NOT NULL COMMENT '结束时间',
    location      VARCHAR(256)  DEFAULT '' COMMENT '历练地点',
    qr_code_salt  VARCHAR(64)   NOT NULL COMMENT '防伪盐（UUID）',
    points_reward INT           DEFAULT 0 COMMENT '灵石奖励',
    qiyun_reward  INT           DEFAULT 0 COMMENT '气运奖励',
    status        TINYINT       DEFAULT 0 COMMENT '状态: 0-蓄势待发 1-进行中 2-已结束 3-已取消',
    created_at    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY idx_club (club_id),
    KEY idx_status (status),
    KEY idx_start (start_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='历练活动';

-- ==================== 5. 签到记录表 ====================
CREATE TABLE IF NOT EXISTS check_in (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '签到ID',
    activity_id BIGINT NOT NULL COMMENT '历练ID',
    user_id     BIGINT NOT NULL COMMENT '签到修士ID',
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '签到时间',
    UNIQUE KEY uk_activity_user (activity_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='签到记录';
