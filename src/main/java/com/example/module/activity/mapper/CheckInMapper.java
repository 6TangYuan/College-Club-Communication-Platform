package com.example.module.activity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.module.activity.entity.CheckIn;
import org.apache.ibatis.annotations.Mapper;

/**
 * 签到名册 Mapper —— 签到录。
 *
 * @author 修仙社团 · 历练殿
 */
@Mapper
public interface CheckInMapper extends BaseMapper<CheckIn> {
}
