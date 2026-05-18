package com.interview.controller;

import com.interview.common.Result;
import com.interview.dto.BriefVO;
import com.interview.entity.DailyLog;
import com.interview.service.StatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {

    private final StatsService statsService;

    @GetMapping("/daily")
    public Result<DailyLog> daily() {
        DailyLog log = statsService.getTodayLog();
        return Result.success(log);
    }

    @GetMapping("/history")
    public Result<List<DailyLog>> history() {
        List<DailyLog> logs = statsService.getHistory(30);
        return Result.success(logs);
    }

    @GetMapping("/brief")
    public Result<BriefVO> brief() {
        BriefVO vo = statsService.getBrief();
        return Result.success(vo);
    }

    @GetMapping("/trend")
    public Result<List<java.util.Map<String, Object>>> trend() {
        return Result.success(statsService.getTagTrend());
    }

    @GetMapping("/mock-scores")
    public Result<List<java.util.Map<String, Object>>> mockScores() {
        return Result.success(statsService.getMockScores());
    }
}
