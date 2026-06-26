package com.example.module.activity.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.R;
import com.example.common.dto.PageParams;
import com.example.module.activity.dto.ActivityPublishDTO;
import com.example.module.activity.dto.CheckInDTO;
import com.example.module.activity.entity.Activity;
import com.example.module.activity.service.ActivityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 历练活动控制器 —— 修仙风格命名"历练台"。
 * <p>
 * 宗门管理者在此发布历练，散修在此浏览天下历练。
 * </p>
 *
 * @author 修仙社团 · 历练殿
 */
@Tag(name = "历练台 · 活动模块", description = "历练发布、浏览、详情查看")
@RestController
@RequestMapping("/api/activities")
public class ActivityController {

    private static final Logger log = LoggerFactory.getLogger(ActivityController.class);

    private final ActivityService activityService;

    public ActivityController(ActivityService activityService) {
        this.activityService = activityService;
    }

    // ==================== 接口 1：发布历练（宗主/长老） ====================

    /**
     * 布道天下 —— 宗主或长老发布新的历练活动。
     * <p>
     * <b>需要登录令牌</b>，且发布者必须是目标宗门的管理者（宗主或长老）。
     * </p>
     *
     * <h3>请求示例</h3>
     * <pre>{@code
     *   POST /api/activities
     *   Authorization: Bearer <token>
     *   Content-Type: application/json
     *
     *   {
     *     "clubId": 1,
     *     "title": "天机阁·代码筑基集训",
     *     "description": "本次集训面向初入修途的弟子……",
     *     "startTime": "2026-07-01T14:00:00",
     *     "endTime": "2026-07-01T17:00:00",
     *     "location": "紫霄峰·A201 教室",
     *     "spiritStone": 50,
     *     "fortuneReward": 100
     *   }
     * }</pre>
     *
     * @param dto 历练发布表单（@Valid 校验）
     * @return 操作结果
     */
    @Operation(summary = "发布历练活动", description = "宗主或长老发布新的历练活动。需登录，且发布者必须是目标宗门的管理者。自动生成防伪二维码盐值。")
    @ApiResponse(responseCode = "200", description = "发布成功")
    @ApiResponse(responseCode = "403", description = "无权操作——非宗门管理者")
    @ApiResponse(responseCode = "400", description = "时间不合法（结束时间早于开始时间）")
    @PostMapping
    public R<Void> publishActivity(@Valid @RequestBody ActivityPublishDTO dto) {
        log.info("【历练台】收到发布历练请求 → clubId={}, title={}", dto.getClubId(), dto.getTitle());
        activityService.publishActivity(dto);
        return R.ok("布道令下，历练已发布");
    }

    // ==================== 接口 2：近期历练列表（公开） ====================

    /**
     * 灵机一览 —— 查询近期历练活动列表。
     * <p>
     * <b>免令牌（白名单）</b>，未登录也可浏览。
     * </p>
     *
     * <h3>请求示例</h3>
     * <pre>{@code
     *   GET /api/activities?clubId=1&page=1&size=10
     * }</pre>
     *
     * @param clubId 宗门 ID（可选，不传则查全部）
     * @param params 分页参数
     * @return 历练分页列表
     */
    @Operation(summary = "历练活动列表", description = "查询近期即将开始或进行中的历练活动。可按宗门筛选。免登录。")
    @GetMapping
    public R<Map<String, Object>> listActivities(
            @Parameter(description = "宗门 ID（可选，不传则查全部宗门）")
            @RequestParam(required = false) Long clubId,
            @ModelAttribute PageParams params) {

        log.info("【历练台】历练列表查询 → clubId={}, page={}, size={}",
                clubId, params.getPage(), params.getSize());

        Page<Activity> pageResult = activityService.listIncomingActivities(clubId, params);

        Map<String, Object> result = new HashMap<>();
        result.put("records", pageResult.getRecords());
        result.put("total", pageResult.getTotal());
        result.put("pages", pageResult.getPages());
        result.put("current", pageResult.getCurrent());
        result.put("size", pageResult.getSize());

        return R.ok("历练名录已呈上", result);
    }

    // ==================== 接口 3：历练详情（公开） ====================

    /**
     * 探微知著 —— 查看历练详情。
     * <p>
     * <b>免令牌（白名单）</b>。
     * </p>
     *
     * @param id 历练 ID
     * @return 历练详情（含防伪盐仅管理员可见，此处简化处理）
     */
    @Operation(summary = "历练详情", description = "根据活动 ID 查看历练完整信息。免登录。")
    @Parameter(name = "id", description = "历练活动 ID", required = true, example = "1")
    @GetMapping("/{id}")
    public R<Activity> getActivityDetail(@PathVariable Long id) {
        log.info("【历练台】查看历练详情 → id={}", id);
        Activity activity = activityService.getActivityDetail(id);
        return R.ok(activity);
    }

    // ==================== 接口 4：扫码签到（需登录） ====================

    /**
     * 道缘留痕 —— 弟子扫码签到。
     * <p>
     * <b>需要登录令牌</b>。前端扫码后解析出 activityId 和 salt，调用此接口。
     * </p>
     *
     * <h3>请求示例</h3>
     * <pre>{@code
     *   POST /api/activities/15/check-in
     *   Authorization: Bearer <token>
     *   Content-Type: application/json
     *
     *   { "activityId": 15, "salt": "a1b2c3d4e5f6..." }
     * }</pre>
     *
     * @param id  历练 ID（路径参数）
     * @param dto 签到令（含 activityId + 防伪盐）
     * @return 签到结果
     */
    @Operation(summary = "扫码签到", description = "弟子扫描二维码后签到。需登录。校验防伪盐、活动状态，防重复签到。")
    @ApiResponse(responseCode = "200", description = "签到成功")
    @ApiResponse(responseCode = "400", description = "签到失败——历练未在进行中 / 二维码有诈 / 重复签到")
    @PostMapping("/{id}/check-in")
    public R<Void> checkIn(@PathVariable Long id, @Valid @RequestBody CheckInDTO dto) {
        log.info("【历练台】收到签到请求 → activityId={}, salt={}...", id,
                dto.getSalt().substring(0, Math.min(8, dto.getSalt().length())));

        activityService.checkIn(id, dto.getSalt());
        return R.ok("道缘已留，签到成功！");
    }
}
