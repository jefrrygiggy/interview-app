package com.interview.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.interview.entity.FocusSession;

import java.util.Map;

public interface FocusService extends IService<FocusSession> {

    FocusSession start(String taskType, String taskDesc);

    void interrupt(Long sessionId, String fromTask, String toTask, String reason);

    void end(Long sessionId, int pomodoroCount);

    String weeklyReport();
}
