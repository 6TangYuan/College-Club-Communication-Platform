package com.example.common.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 分页请求参数 —— 修仙风格命名"乾坤一页"。
 * <p>
 * 前端传入 page（当前页）和 size（每页条数），
 * 后端使用 MyBatis-Plus {@code Page<T>} 执行分页查询。
 * </p>
 *
 * @author 修仙社团 · 藏经阁
 */
@Data
public class PageParams implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 当前页码（从 1 开始），默认 1 */
    private Integer page = 1;

    /** 每页条数，默认 10 */
    private Integer size = 10;

    /** 排序字段（可选），如 "created_at"、"fortune" */
    private String sortField;

    /** 是否升序（true-升序 / false-降序），默认降序 */
    private Boolean asc = false;
}
