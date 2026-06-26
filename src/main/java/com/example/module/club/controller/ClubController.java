package com.example.module.club.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.R;
import com.example.common.dto.PageParams;
import com.example.module.club.dto.ClubUpdateDTO;
import com.example.module.club.entity.Club;
import com.example.module.club.service.ClubService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 宗门门户控制器 —— 修仙风格命名"万宗台"。
 * <p>
 * 宗主可在此管理自家山门，散修可在此浏览天下宗门。
 * </p>
 *
 * @author 修仙社团 · 宗门殿
 */
@Tag(name = "万宗台 · 宗门模块", description = "宗门浏览、详情查看、信息修改")
@RestController
@RequestMapping("/api/clubs")
public class ClubController {

    private static final Logger log = LoggerFactory.getLogger(ClubController.class);

    private final ClubService clubService;

    public ClubController(ClubService clubService) {
        this.clubService = clubService;
    }

    // ==================== 接口 1：宗门分页列表（公开） ====================

    /**
     * 万宗巡览 —— 分页查询宗门列表。
     * <p>
     * <b>免令牌（白名单）</b>，未登录也可浏览宗门大厅。
     * </p>
     *
     * <h3>请求示例</h3>
     * <pre>{@code
     *   GET /api/clubs?page=1&size=10&keyword=天机&tags=零基础,竞赛
     * }</pre>
     *
     * @param params  分页参数
     * @param keyword 搜索关键字（可选）
     * @param tags    标签筛选（可选，逗号分隔）
     * @return 宗门分页数据
     */
    @Operation(summary = "宗门分页列表", description = "支持关键字模糊搜索（官方名+宗门名）和标签筛选（逗号分隔）。免登录。")
    @GetMapping
    public R<Map<String, Object>> listClubs(
            @ModelAttribute PageParams params,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String tags) {

        log.info("【万宗台】宗门列表查询 → page={}, size={}, keyword={}, tags={}",
                params.getPage(), params.getSize(), keyword, tags);

        Page<Club> pageResult = clubService.pageClubs(params, keyword, tags);

        Map<String, Object> result = new HashMap<>();
        result.put("records", pageResult.getRecords());
        result.put("total", pageResult.getTotal());
        result.put("pages", pageResult.getPages());
        result.put("current", pageResult.getCurrent());
        result.put("size", pageResult.getSize());

        return R.ok("宗门名录已呈上", result);
    }

    // ==================== 接口 2：宗门详情（公开） ====================

    /**
     * 山门探微 —— 查看宗门详情。
     * <p>
     * <b>免令牌（白名单）</b>。
     * </p>
     *
     * @param id 宗门 ID
     * @return 宗门详情
     */
    @Operation(summary = "宗门详情", description = "根据宗门 ID 查看宗门完整信息。免登录。")
    @Parameter(name = "id", description = "宗门 ID", required = true, example = "1")
    @GetMapping("/{id}")
    public R<Club> getClubDetail(@PathVariable Long id) {
        log.info("【万宗台】查看宗门详情 → id={}", id);
        Club club = clubService.getClubDetail(id);
        return R.ok(club);
    }

    // ==================== 接口 3：修改宗门信息（仅宗主） ====================

    /**
     * 山门修缮 —— 宗主修改宗门信息。
     * <p>
     * <b>需要登录令牌</b>，且仅宗门的宗主本人可操作。
     * </p>
     *
     * <h3>请求示例</h3>
     * <pre>{@code
     *   PUT /api/clubs/1
     *   Authorization: Bearer <token>
     *   Content-Type: application/json
     *
     *   {
     *     "slogan": "格物致知，以代码悟道",
     *     "description": "天机阁成立于辛丑年……",
     *     "tags": "零基础,竞赛,每周无压力"
     *   }
     * }</pre>
     *
     * @param id  宗门 ID
     * @param dto 更新内容
     * @return 操作结果
     */
    @Operation(summary = "修改宗门信息", description = "仅宗门宗主可操作，需登录。可修改标语、介绍、标签。")
    @Parameter(name = "id", description = "宗门 ID", required = true, example = "1")
    @PutMapping("/{id}")
    public R<Void> updateClub(@PathVariable Long id, @Valid @RequestBody ClubUpdateDTO dto) {
        log.info("【万宗台】收到宗门更新请求 → id={}", id);
        clubService.updateClubDetail(id, dto);
        return R.ok("山门已修缮，宗门焕然一新");
    }
}
