package com.example.module.activity.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.R;
import com.example.common.context.UserContext;
import com.example.common.dto.PageParams;
import com.example.common.exception.BusinessException;
import com.example.module.activity.dto.ActivityPublishDTO;
import com.example.module.activity.entity.Activity;
import com.example.module.activity.entity.CheckIn;
import com.example.module.activity.mapper.ActivityMapper;
import com.example.module.activity.mapper.CheckInMapper;
import com.example.module.club.service.ClubService;
import com.example.module.user.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * 历练活动业务服务 —— 修仙风格命名"历练殿"。
 * <p>
 * 掌管历练活动的发布、查询、状态管理等核心业务。
 * </p>
 *
 * @author 修仙社团 · 历练殿
 */
@Service
public class ActivityService {

    private static final Logger log = LoggerFactory.getLogger(ActivityService.class);

    private final CheckInMapper checkInMapper;
    private final UserMapper userMapper;
    private final ActivityMapper activityMapper;
    private final ClubService clubService;

    public ActivityService(ActivityMapper activityMapper, ClubService clubService,CheckInMapper checkInMapper,UserMapper userMapper) {
        this.activityMapper = activityMapper;
        this.clubService = clubService;
        this.checkInMapper=checkInMapper;
        this.userMapper=userMapper;
    }

    // ==================== 1. 发布历练活动（宗主/长老） ====================

    /**
     * 布道天下 —— 宗主或长老发布新的历练活动。
     * <p>
     * <b>核心流程</b>：
     * <ol>
     *     <li>获取当前登录修士 ID（UserContext）</li>
     *     <li>校验该修士是否为目标宗门的管理者（宗主或长老）</li>
     *     <li>校验结束时间必须晚于开始时间</li>
     *     <li>自动生成防伪盐（qrCodeSalt = UUID）</li>
     *     <li>写入数据库，初始状态 = 0（即将开始）</li>
     * </ol>
     * </p>
     *
     * @param dto 历练发布表单
     */
    @Transactional
    public void publishActivity(ActivityPublishDTO dto) {
        // -------- Step 1：获取当前登录修士 --------
        Long currentUserId = UserContext.get();
        if (currentUserId == null) {
            throw new BusinessException(R.UNAUTHORIZED, "未入仙门，请先登录");
        }

        // -------- Step 2：校验管理权限（宗主或长老） --------
        if (!clubService.isClubAdmin(currentUserId, dto.getClubId())) {
            log.warn("【历练殿】修士 [{}] 试图在宗门 [{}] 发布活动，但无管理权限",
                    currentUserId, dto.getClubId());
            throw new BusinessException(
                    R.FORBIDDEN,
                    "唯有宗门之主或长老方可发布历练——你尚无此权限"
            );
        }

        // -------- Step 3：校验时间合法性 --------
        if (!dto.getEndTime().isAfter(dto.getStartTime())) {
            throw new BusinessException(400, "时光倒流不可——结束时间必须晚于开始时间");
        }

        // -------- Step 4：构建并写入历练实体 --------
        Activity activity = new Activity();
        activity.setClubId(dto.getClubId());
        activity.setTitle(dto.getTitle());
        activity.setDescription(dto.getDescription());
        activity.setStartTime(dto.getStartTime());
        activity.setEndTime(dto.getEndTime());
        activity.setLocation(dto.getLocation());
        activity.setSpiritStone(dto.getSpiritStone());
        activity.setFortuneReward(dto.getFortuneReward());
        activity.setStatus(0);  // 蓄势待发

        // 自动生成防伪盐（UUID 去除横线）
        String qrCodeSalt = UUID.randomUUID().toString().replace("-", "");
        activity.setQrCodeSalt(qrCodeSalt);

        activity.setCreatedAt(LocalDateTime.now());
//        activity.setUpdatedAt(LocalDateTime.now());

        activityMapper.insert(activity);

        log.info("【历练殿】修士 [{}] 在宗门 [{}] 发布了历练 [{}] → qrSalt={}",
                currentUserId, dto.getClubId(), activity.getId(), qrCodeSalt);
    }

    // ==================== 2. 近期历练列表 ====================

    /**
     * 灵机一动 —— 查询某宗门近期即将开始的历练活动列表。
     * <p>
     * 默认查询：
     * <ul>
     *     <li>状态为 0（即将开始）或 1（进行中）</li>
     *     <li>按开始时间升序排列</li>
     * </ul>
     * </p>
     *
     * @param clubId 宗门 ID（为 null 时查全部宗门）
     * @param params 分页参数
     * @return 历练分页列表
     */
    public Page<Activity> listIncomingActivities(Long clubId, PageParams params) {
        Page<Activity> page = new Page<>(params.getPage(), params.getSize());

        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();

        // 指定宗门
        if (clubId != null) {
            wrapper.eq(Activity::getClubId, clubId);
        }

        // 仅查询即将开始或进行中的活动（排除已结束和已取消的）
        wrapper.in(Activity::getStatus, 0, 1);

        // 开始时间降序（最近的活动在前）
        wrapper.orderByAsc(Activity::getStartTime);

        Page<Activity> result = activityMapper.selectPage(page, wrapper);
        log.debug("【历练殿】近期历练查询 → clubId={}, 共{}条", clubId, result.getTotal());
        return result;
    }

    // ==================== 3. 历练详情 ====================

    /**
     * 探微知著 —— 获取历练详情。
     *
     * @param activityId 历练 ID
     * @return 历练实体
     */
    public Activity getActivityDetail(Long activityId) {
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null ) {
            throw new BusinessException(404, "此历练已消散于时光长河");
        }
        return activity;
    }
    @Transactional
    public void checkIn(Long activityId, String salt) {
        // Step 1: 获取当前修士
        Long userId = UserContext.get();

        // Step 2: 校验活动是否存在 + 状态是否为"进行中"(status=1)
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) throw new BusinessException(404, "历练不存在");
        if (activity.getStatus() != 1) throw new BusinessException(400, "历练未在进行中，无法签到");

        // Step 3: 校验防伪盐（防止伪造二维码）
        if (!activity.getQrCodeSalt().equals(salt)) {
            throw new BusinessException(400, "签到令不符——二维码有诈！");
        }

        // Step 4: 写入签到记录（唯一索引防重）
        CheckIn checkIn = new CheckIn();
        checkIn.setActivityId(activityId);
        checkIn.setUserId(userId);
        try {
            checkInMapper.insert(checkIn);
        } catch (DuplicateKeyException e) {
            throw new BusinessException(400, "你已在此历练中签到，不可重复");
        }

        // Step 5: 发放灵石奖励（原子更新）
        if (activity.getSpiritStone() != null && activity.getSpiritStone() > 0) {
            userMapper.addSpiritStone(userId, activity.getSpiritStone());
        }
        if (activity.getFortuneReward() != null && activity.getFortuneReward() > 0) {
            userMapper.addFortune(userId, activity.getFortuneReward());
        }
    }

}
