package com.example.module.club.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 宗门更新 DTO —— 山门修缮令。
 * <p>
 * 宗主用于修改宗门信息（标语、介绍、标签）。
 * </p>
 *
 * @author 修仙社团 · 宗门殿
 */
@Data
public class ClubUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 宗门标语（最长 200 字） */
    @Schema(description = "宗门标语", example = "格物致知，以代码悟道")
    @Size(max = 200, message = "标语不可超过二百字")
    private String slogan;

    /** 多媒体介绍（富文本，最长 10000 字） */
    @Schema(description = "宗门介绍（富文本）", example = "天机阁成立于辛丑年……")
    @Size(max = 10000, message = "宗门介绍不可超过一万字")
    private String description;

    /** 宗门标签（逗号分隔，如 "零基础,竞赛,每周无压力"） */
    @Schema(description = "宗门标签（逗号分隔）", example = "零基础,竞赛,每周无压力")
    @Size(max = 500, message = "标签总长不可超过五百字")
    private String tags;
}
