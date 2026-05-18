package com.interview.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.interview.entity.DailyLog;
import com.interview.entity.FocusInterrupt;
import com.interview.entity.FocusSession;
import com.interview.mapper.DailyLogMapper;
import com.interview.mapper.FocusInterruptMapper;
import com.interview.mapper.FocusSessionMapper;
import com.interview.service.FocusService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FocusServiceImpl extends ServiceImpl<FocusSessionMapper, FocusSession>
        implements FocusService {

    private final FocusSessionMapper focusSessionMapper;
    private final FocusInterruptMapper focusInterruptMapper;
    private final DailyLogMapper dailyLogMapper;
    private final OpenAiChatModel openAiChatModel;

    @Override
    @Transactional
    public FocusSession start(String taskType, String taskDesc) {
        FocusSession session = new FocusSession();
        session.setTaskType(taskType);
        session.setTaskDesc(taskDesc);
        session.setStartTime(LocalDateTime.now());
        session.setStatus("ACTIVE");
        focusSessionMapper.insert(session);
        return session;
    }

    @Override
    @Transactional
    public void interrupt(Long sessionId, String fromTask, String toTask, String reason) {
        FocusInterrupt interrupt = new FocusInterrupt();
        interrupt.setSessionId(sessionId);
        interrupt.setFromTask(fromTask);
        interrupt.setToTask(toTask);
        interrupt.setReason(reason);
        focusInterruptMapper.insert(interrupt);
    }

    @Override
    @Transactional
    public void end(Long sessionId, int pomodoroCount) {
        FocusSession session = focusSessionMapper.selectById(sessionId);
        if (session == null) {
            return;
        }
        session.setEndTime(LocalDateTime.now());
        session.setPomodoroCount(pomodoroCount);
        session.setStatus("COMPLETED");
        if (session.getStartTime() != null) {
            long minutes = Duration.between(session.getStartTime(), session.getEndTime()).toMinutes();
            session.setDurationMinutes((int) minutes);
        }
        focusSessionMapper.updateById(session);

        // 更新 tb_daily_log
        LocalDate today = LocalDate.now();
        DailyLog dailyLog = dailyLogMapper.selectOne(
                new LambdaQueryWrapper<DailyLog>()
                        .eq(DailyLog::getLogDate, today));
        if (dailyLog == null) {
            dailyLog = new DailyLog();
            dailyLog.setLogDate(today);
            dailyLog.setFocusMinutes(session.getDurationMinutes() != null ? session.getDurationMinutes() : 0);
            dailyLog.setPomodoroCount(pomodoroCount);
        } else {
            dailyLog.setFocusMinutes((dailyLog.getFocusMinutes() != null ? dailyLog.getFocusMinutes() : 0)
                    + (session.getDurationMinutes() != null ? session.getDurationMinutes() : 0));
            dailyLog.setPomodoroCount((dailyLog.getPomodoroCount() != null ? dailyLog.getPomodoroCount() : 0)
                    + pomodoroCount);
        }

        // 统计今天中断次数
        Long interruptCount = focusInterruptMapper.selectCount(
                new LambdaQueryWrapper<FocusInterrupt>()
                        .eq(FocusInterrupt::getSessionId, sessionId));
        if (dailyLog.getId() == null) {
            dailyLog.setInterruptCount(interruptCount.intValue());
            dailyLogMapper.insert(dailyLog);
        } else {
            dailyLog.setInterruptCount((dailyLog.getInterruptCount() != null ? dailyLog.getInterruptCount() : 0)
                    + interruptCount.intValue());
            dailyLogMapper.updateById(dailyLog);
        }
    }

    @Override
    public String weeklyReport() {
        LocalDate weekAgo = LocalDate.now().minusDays(7);
        List<FocusInterrupt> interrupts = focusInterruptMapper.selectList(
                new LambdaQueryWrapper<FocusInterrupt>()
                        .ge(FocusInterrupt::getInterruptedAt, weekAgo.atStartOfDay()));

        if (interrupts.isEmpty()) {
            return "本周无中断记录，继续保持！";
        }

        StringBuilder sb = new StringBuilder();
        for (FocusInterrupt fi : interrupts) {
            sb.append(String.format("从 %s 切换到 %s，原因：%s\n",
                    fi.getFromTask(), fi.getToTask(), fi.getReason()));
        }

        try {
            Prompt prompt = new Prompt(List.of(
                    new SystemMessage("你是一位专注力教练，请分析中断数据，用中文给出改进建议（100字以内）。"),
                    new UserMessage("本周专注中断记录：\n" + sb)));
            return openAiChatModel.call(prompt).getResult().getOutput().getText();
        } catch (Exception e) {
            log.warn("AI 生成专注报告失败", e);
            return "本周出现了一些中断，建议每次专注前清空手机桌面，减少干扰源。";
        }
    }
}
