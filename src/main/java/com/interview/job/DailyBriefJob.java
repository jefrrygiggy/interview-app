package com.interview.job;

import com.interview.service.StatsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DailyBriefJob {

    private final StatsService statsService;

    @Scheduled(cron = "0 0 8 * * ?")
    public void generateBrief() {
        log.info("开始生成每日简报...");
        try {
            statsService.getBrief();
            log.info("每日简报生成完成");
        } catch (Exception e) {
            log.error("每日简报生成失败", e);
        }
    }
}
