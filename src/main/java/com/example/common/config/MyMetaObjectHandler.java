package com.example.common.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.apache.ibatis.reflection.MetaObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * MyBatis-Plus 自动填充处理器 —— 修仙风格命名"时光法则"。
 * <p>
 * 实体类字段标注 {@code @TableField(fill = FieldFill.INSERT)} 或
 * {@code @TableField(fill = FieldFill.UPDATE)} 后，本处理器会在
 * INSERT / UPDATE 时自动注入当前时间，无需手动 set。
 * </p>
 *
 * <h3>典型用法</h3>
 * <pre>{@code
 * // 实体类：
 * @TableField(fill = FieldFill.INSERT)
 * private LocalDateTime createdAt;   // 插入时自动填充
 *
 * @TableField(fill = FieldFill.UPDATE)
 * private LocalDateTime updatedAt;   // 更新时自动填充
 * }</pre>
 *
 * @author 修仙社团 · 时光殿
 */
@Component
public class MyMetaObjectHandler implements MetaObjectHandler {

    private static final Logger log = LoggerFactory.getLogger(MyMetaObjectHandler.class);

    /** 创建时间字段名（与数据库列名对应） */
    private static final String CREATED_AT = "createdAt";

    /** 更新时间字段名（与数据库列名对应） */
    private static final String UPDATED_AT = "updatedAt";

    /**
     * 道之初生 —— INSERT 时自动填充。
     * <p>
     * 当实体执行 {@code mapper.insert(entity)} 时触发，
     * 自动为 {@code createdAt} 和 {@code updatedAt} 填入当前时间。
     * 若实体已手动 set 值，则优先使用手动值（strictFill 模式）。
     * </p>
     */
    @Override
    public void insertFill(MetaObject metaObject) {
        // 若调用者未手动设置 createdAt，则自动填入当前时间
        if (metaObject.hasGetter(CREATED_AT) && this.getFieldValByName(CREATED_AT, metaObject) == null) {
            this.strictInsertFill(metaObject, CREATED_AT, LocalDateTime.class, LocalDateTime.now());
        }
        // 若调用者未手动设置 updatedAt，则自动填入当前时间
        if (metaObject.hasGetter(UPDATED_AT) && this.getFieldValByName(UPDATED_AT, metaObject) == null) {
            this.strictInsertFill(metaObject, UPDATED_AT, LocalDateTime.class, LocalDateTime.now());
        }

        log.debug("【时光法则·创世】自动填充 createdAt / updatedAt");
    }

    /**
     * 道之流转 —— UPDATE 时自动填充。
     * <p>
     * 当实体执行 {@code mapper.updateById(entity)} 时触发，
     * 自动为 {@code updatedAt} 填入当前时间。
     * </p>
     */
    @Override
    public void updateFill(MetaObject metaObject) {
        if (metaObject.hasGetter(UPDATED_AT) && this.getFieldValByName(UPDATED_AT, metaObject) == null) {
            this.strictUpdateFill(metaObject, UPDATED_AT, LocalDateTime.class, LocalDateTime.now());
        }

        log.debug("【时光法则·流转】自动填充 updatedAt");
    }
}
