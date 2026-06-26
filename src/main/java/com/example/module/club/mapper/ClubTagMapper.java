package com.example.module.club.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.module.club.entity.ClubTag;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ClubTagMapper extends BaseMapper<ClubTag> {
    // 批量插入
    @Insert("<script>" +
            "INSERT INTO club_tag (club_id, tag_name) VALUES " +
            "<foreach collection='tags' item='tag' separator=','>" +
            "(#{clubId}, #{tag})" +
            "</foreach>" +
            "</script>")
    void batchInsert(@Param("clubId") Long clubId, @Param("tags") List<String> tags);
}
