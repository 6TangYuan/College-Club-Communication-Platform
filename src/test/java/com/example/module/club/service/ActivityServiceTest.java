package com.example.module.club.service;

import com.example.common.context.UserContext;
import com.example.common.exception.BusinessException;
import com.example.module.activity.entity.Activity;
import com.example.module.activity.entity.CheckIn;
import com.example.module.activity.mapper.ActivityMapper;
import com.example.module.activity.mapper.CheckInMapper;
import com.example.module.activity.service.ActivityService;
import com.example.module.user.mapper.UserMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;
import com.example.module.club.service.ClubService;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
class ActivityServiceTest {

    @Mock
    ActivityMapper activityMapper;
    @Mock
    CheckInMapper checkInMapper;
    @Mock
    ClubService clubService;
    @Mock
    UserMapper userMapper;
    @InjectMocks
    ActivityService activityService;

    // 每个测试前设 UserContext
    // 每个测试后清 UserContext

    @Test
    @DisplayName("签到成功——正常流程")
    void shouldCheckInSuccessfully() {
        UserContext.set(1L);
        Activity activity = new Activity();
        activity.setStatus(1);              // 进行中
        activity.setQrCodeSalt("abc123");
        activity.setSpiritStone(50);
        activity.setFortuneReward(100);
        when(activityMapper.selectById(15L)).thenReturn(activity);
        when(checkInMapper.insert(any())).thenReturn(1);

        // when
        activityService.checkIn(15L, "abc123");

        // then
        verify(checkInMapper).insert(any(CheckIn.class));
        verify(userMapper).addSpiritStone(1L, 50);
        verify(userMapper).addFortune(1L, 100);

    }

    @Test
    @DisplayName("防伪盐不匹配——抛出异常")
    void shouldFailWhenSaltMismatch() {
        Activity activity = new Activity();
        activity.setQrCodeSalt("correct_salt");
        when(activityMapper.selectById(15L)).thenReturn(activity);
        assertThrows(BusinessException.class,
                () -> activityService.checkIn(15L, "wrong_salt"));

    }

    @Test
    @DisplayName("活动未在进行中——抛出异常")
    void shouldFailWhenActivityNotInProgress() {
        UserContext.set(1L);
        Activity activity = new Activity();
        activity.setStatus(0);  // 蓄势待发，不是进行中
        activity.setQrCodeSalt("abc123");
        when(activityMapper.selectById(15L)).thenReturn(activity);

        assertThrows(BusinessException.class,
                () -> activityService.checkIn(15L, "abc123"));
    }

    @Test
    @DisplayName("重复签到——抛出异常")
    void shouldFailWhenDuplicateCheckIn() {
        UserContext.set(1L);
        Activity activity = new Activity();
        activity.setStatus(1);  // 蓄势待发，不是进行中
        activity.setQrCodeSalt("abc123");
        when(activityMapper.selectById(15L)).thenReturn(activity);
        when(checkInMapper.insert(any()))
                .thenThrow(new DuplicateKeyException("uk_activity_user"));

        assertThrows(BusinessException.class,
                () -> activityService.checkIn(15L, "abc123"));

    }

    @Test
    @DisplayName("未登录——抛出异常")
    void shouldFailWhenNotLoggedIn() {
        UserContext.clear();  // 未设置用户
        assertThrows(BusinessException.class,
                () -> activityService.checkIn(15L, "abc123"));

    }
    @AfterEach
    void tearDown() {
        UserContext.clear();
    }

}
