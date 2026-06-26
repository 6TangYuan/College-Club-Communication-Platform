package com.example.module.club.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.R;
import com.example.common.context.UserContext;
import com.example.common.dto.PageParams;
import com.example.common.exception.BusinessException;
import com.example.module.club.dto.ClubUpdateDTO;
import com.example.module.club.entity.Club;
import com.example.module.club.entity.ClubMember;
import com.example.module.club.entity.ClubTag;
import com.example.module.club.mapper.ClubMapper;
import com.example.module.club.mapper.ClubMemberMapper;
import com.example.module.club.mapper.ClubTagMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 宗门业务服务 —— 修仙风格命名"万宗殿"。
 * <p>
 * 掌管宗门的查询、分页、筛选、修改等核心业务。
 * </p>
 *
 * @author 修仙社团 · 宗门殿
 */
@Service
public class ClubService {

    private static final Logger log = LoggerFactory.getLogger(ClubService.class);

    private final ClubMapper clubMapper;
    private final ClubMemberMapper clubMemberMapper;
    private final ClubTagMapper clubTagMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    public ClubService(ClubMapper clubMapper, ClubMemberMapper clubMemberMapper,RedisTemplate<String, Object> redisTemplate,ClubTagMapper clubTagMapper) {
        this.clubMapper = clubMapper;
        this.clubMemberMapper = clubMemberMapper;
        this.redisTemplate = redisTemplate;
        this.clubTagMapper=clubTagMapper;
    }

    // ==================== 1. 宗门分页列表（公开） ====================

    /**
     * 万宗巡览 —— 分页查询宗门列表。
     * <p>
     * 支持：
     * <ul>
     *     <li><b>关键字搜索</b>：模糊匹配官方名（officialName）和宗门名（clubName）</li>
     *     <li><b>标签筛选</b>：传入多个标签（逗号分隔），筛选同时包含所有标签的宗门</li>
     *     <li><b>仅展示运营中的宗门</b>（status = 0）</li>
     * </ul>
     * </p>
     *
     * @param params  分页参数（page、size、sortField、asc）
     * @param keyword 搜索关键字（可空）
     * @param tags    标签筛选（逗号分隔，可空。如 "零基础,竞赛" → 同时命中两个标签）
     * @return MyBatis-Plus 分页结果
     */
    private static final String CACHE_KEY_PREFIX = "club:list:";
    private static final long CACHE_TTL_SECONDS = 300; // 5 分钟
    public Page<Club> pageClubs(PageParams params, String keyword, String tags) {
        boolean noFilter = !StringUtils.hasText(keyword) && !StringUtils.hasText(tags);
        if (noFilter) {
            String cacheKey = CACHE_KEY_PREFIX + params.getPage() + ":" + params.getSize();
            @SuppressWarnings("unchecked")
            Page<Club> cached = (Page<Club>) redisTemplate.opsForValue().get(cacheKey);
            if (cached != null) {
                log.debug("【灵脉】宗门列表命中缓存 → page={}, size={}", params.getPage(), params.getSize());
                return cached;
            }
        }
        // -------- 构建分页对象 --------
        Page<Club> page = new Page<>(params.getPage(), params.getSize());

        // -------- 构建查询条件 --------
        LambdaQueryWrapper<Club> wrapper = new LambdaQueryWrapper<>();

        // 仅查询运营中的宗门
        wrapper.eq(Club::getStatus, 1);

        // 关键字搜索：同时模糊匹配 officialName 和 clubName
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w
                    .like(Club::getOfficialName, keyword)
                    .or()
                    .like(Club::getClubName, keyword)
            );
        }

        // 标签筛选：传入的每个标签都必须命中（AND 逻辑）
        if (StringUtils.hasText(tags)) {
            List<String> tagList = parseTags(tags);
            // 对每个标签追加 LIKE 条件（tags 字段存储为逗号分隔字符串）
            String inClause = tagList.stream()
                    .map(t -> "'" + t.trim() + "'")
                    .collect(Collectors.joining(","));
            wrapper.inSql(Club::getId,
                    "SELECT club_id FROM club_tag WHERE tag_name IN (" + inClause + ") " +
                            "GROUP BY club_id HAVING COUNT(*) = " + tagList.size());

        }

        // 默认按气运值降序
        wrapper.orderByDesc(Club::getFortune);

        // 自定义排序
        if (StringUtils.hasText(params.getSortField())) {
            // 移除已有的排序条件，按用户指定的排序
            // 简化处理：直接追加排序
            wrapper.orderBy(true, params.getAsc(), Club::getFortune);
        }


        Page<Club> result = clubMapper.selectPage(page, wrapper);
        // ========== 无筛选条件时，结果写入 Redis ==========
        if (noFilter) {
            String cacheKey = CACHE_KEY_PREFIX + params.getPage() + ":" + params.getSize();
            redisTemplate.opsForValue().set(cacheKey, page, Duration.ofSeconds(CACHE_TTL_SECONDS));
            log.debug("【灵脉】宗门列表已写入缓存 → key={}", cacheKey);
        }

        log.debug("【万宗殿】宗门查询 → keyword={}, tags={}, 结果={}条", keyword, tags, result.getTotal());
        return result;
    }

    // ==================== 2. 宗门详情（公开） ====================

    /**
     * 山门探微 —— 获取单个宗门详情。
     *
     * @param clubId 宗门 ID
     * @return 宗门实体，不存在时抛异常
     */
    public Club getClubDetail(Long clubId) {
        Club club = clubMapper.selectById(clubId);
        if (club == null ) {
            throw new BusinessException(404, "此宗门已消散于天地之间");
        }
        return club;
    }

    // ==================== 3. 修改宗门信息（仅宗主） ====================

    /**
     * 山门修缮 —— 宗主修改宗门信息。
     * <p>
     * <b>权限校验</b>：
     * <ol>
     *     <li>从 {@link UserContext} 获取当前登录修士 ID</li>
     *     <li>校验该修士是否为本宗门的宗主（ownerId）</li>
     *     <li>非宗主则抛出 403 异常</li>
     * </ol>
     * </p>
     *
     * @param clubId 宗门 ID
     * @param dto    更新内容（slogan、description、tags）
     */
    @Transactional
    public void updateClubDetail(Long clubId, ClubUpdateDTO dto) {
        // -------- Step 1：获取当前登录修士 --------
        Long currentUserId = UserContext.get();
        if (currentUserId == null) {
            throw new BusinessException(R.UNAUTHORIZED, "未入仙门，请先登录");
        }

        // -------- Step 2：校验宗门是否存在 --------
        Club club = clubMapper.selectById(clubId);
        if (club == null ) {
            throw new BusinessException(404, "此宗门已消散于天地之间");
        }

        // -------- Step 3：校验当前用户是否为本宗宗主 --------
        if (!club.getOwnerId().equals(currentUserId)) {
            log.warn("【万宗殿】修士 [{}] 试图修改宗门 [{}] 信息，但并非宗主（宗主 ID={})",
                    currentUserId, clubId, club.getOwnerId());
            throw new BusinessException(
                    R.FORBIDDEN,
                    "唯有本宗宗主方可修缮山门——你并非此宗门之主"
            );
        }

        // -------- Step 4：执行更新 --------
        if (dto.getSlogan() != null) {
            clubTagMapper.delete(new LambdaQueryWrapper<ClubTag>()
                    .eq(ClubTag::getClubId, clubId));
            // 插新
            List<String> tagList = parseTags(dto.getTags());
            if (!tagList.isEmpty()) {
                clubTagMapper.batchInsert(clubId, tagList);
            }
        }
        if (dto.getDescription() != null) {
            club.setDescription(dto.getDescription());
        }

        club.setUpdatedAt(LocalDateTime.now());

        // 宗门信息变更 → 清除所有列表缓存（因为排序/内容可能变化）
        Set<String> keys = redisTemplate.keys(CACHE_KEY_PREFIX + "*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
            log.debug("【灵脉】宗门 [{}] 信息更新，已清除 {} 条列表缓存", clubId, keys.size());
        }

        clubMapper.updateById(club);
        log.info("【万宗殿】宗门 [{}] 信息已由宗主 [{}] 更新", clubId, currentUserId);
    }

    // ==================== 权限工具方法 ====================

    /**
     * 校验当前登录修士是否为指定宗门的宗主或长老。
     * <p>
     * 供 ActivityService 等外部服务调用。
     * </p>
     *
     * @param userId 修士 ID
     * @param clubId 宗门 ID
     * @return true 表示有管理权限
     */
    public boolean isClubAdmin(Long userId, Long clubId) {
        // 先查宗门 owner
        Club club = clubMapper.selectById(clubId);
        if (club != null && club.getOwnerId().equals(userId)) {
            return true;
        }
        // 再查成员表（长老）
        return clubMemberMapper.exists(
                new LambdaQueryWrapper<ClubMember>()
                        .eq(ClubMember::getClubId, clubId)
                        .eq(ClubMember::getUserId, userId)
                        .eq(ClubMember::getRole, ClubMember.ROLE_ZHANGLAO)
        );
    }

    // ==================== 私有工具方法 ====================

    /**
     * 将逗号分隔的标签字符串解析为列表。
     * <p>
     * 自动 trim 每个标签，并过滤空字符串。
     * </p>
     */
    private List<String> parseTags(String tags) {
        return Arrays.stream(tags.split(","))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .collect(Collectors.toList());
    }
}
