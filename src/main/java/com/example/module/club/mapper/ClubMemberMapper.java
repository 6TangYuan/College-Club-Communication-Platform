package com.example.module.club.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.module.club.entity.ClubMember;
import org.apache.ibatis.annotations.Mapper;

/**
 * 宗门成员 Mapper —— 同门录。
 *
 * @author 修仙社团 · 宗门殿
 */
@Mapper
public interface ClubMemberMapper extends BaseMapper<ClubMember> {
}
