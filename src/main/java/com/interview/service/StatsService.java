package com.interview.service;

import com.interview.dto.BriefVO;
import com.interview.entity.DailyLog;

import java.util.List;

public interface StatsService {

    DailyLog getTodayLog();

    List<DailyLog> getHistory(int days);

    BriefVO getBrief();

    List<java.util.Map<String, Object>> getTagTrend();

    List<java.util.Map<String, Object>> getMockScores();
}
