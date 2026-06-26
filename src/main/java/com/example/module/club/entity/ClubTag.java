package com.example.module.club.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("club_tag")
public class ClubTag {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long clubId;
    private String tagName;
}
