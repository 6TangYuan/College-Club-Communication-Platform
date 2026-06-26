package com.example.common.task;

import com.example.module.activity.mapper.ActivityMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;




@Component
public class ActivityStatusTask {

    private static final Logger log = LoggerFactory.getLogger(ActivityStatusTask.class);
    private final ActivityMapper activityMapper;
    public  ActivityStatusTask(ActivityMapper activityMapper)
    {
        this.activityMapper=activityMapper;
    }
    @Scheduled(cron = "0 */1 * * * *")   // 每分钟
    public void updateActivityStatus() {
        int started = activityMapper.batchStart();
        int finished = activityMapper.batchFinish();
        if (started > 0 || finished > 0) {
            log.info("【时光流转】{} 场历练开始，{} 场历练结束", started, finished);
        }
    }
}
