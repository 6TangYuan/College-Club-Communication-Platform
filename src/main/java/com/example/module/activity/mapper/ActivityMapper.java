package com.example.module.activity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.module.activity.entity.Activity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

/**
 * 历练名册 Mapper —— 历练录。
 *
 * @author 修仙社团 · 历练殿
 */
@Mapper
public interface ActivityMapper extends BaseMapper<Activity> {
    @Update("UPDATE activity SET status = 1 WHERE status = 0 AND start_time <= NOW()")
    int batchStart();

    @Update("UPDATE activity SET status = 2 WHERE status = 1 AND end_time <= NOW()")
    int batchFinish();
}
