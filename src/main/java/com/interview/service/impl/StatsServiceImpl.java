package com.interview.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.interview.dto.BriefVO;
import com.interview.entity.ChatMessage;
import com.interview.entity.ChatSession;
import com.interview.entity.DailyLog;
import com.interview.entity.InterviewNote;
import com.interview.entity.Question;
import com.interview.entity.ReviewSchedule;
import com.interview.mapper.ChatMessageMapper;
import com.interview.mapper.ChatSessionMapper;
import com.interview.mapper.DailyLogMapper;
import com.interview.mapper.InterviewNoteMapper;
import com.interview.mapper.QuestionMapper;
import com.interview.mapper.ReviewScheduleMapper;
import com.interview.service.StatsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class StatsServiceImpl implements StatsService {

    private final DailyLogMapper dailyLogMapper;
    private final ReviewScheduleMapper reviewScheduleMapper;
    private final InterviewNoteMapper interviewNoteMapper;
    private final QuestionMapper questionMapper;
    private final ChatSessionMapper chatSessionMapper;
    private final ChatMessageMapper chatMessageMapper;
    private final OpenAiChatModel openAiChatModel;
    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public DailyLog getTodayLog() {
        return dailyLogMapper.selectOne(
                new LambdaQueryWrapper<DailyLog>()
                        .eq(DailyLog::getLogDate, LocalDate.now()));
    }

    @Override
    public List<DailyLog> getHistory(int days) {
        LocalDate since = LocalDate.now().minusDays(days - 1);
        return dailyLogMapper.selectList(
                new LambdaQueryWrapper<DailyLog>()
                        .ge(DailyLog::getLogDate, since)
                        .orderByDesc(DailyLog::getLogDate));
    }

    @Override
    public BriefVO getBrief() {
        LocalDate today = LocalDate.now();

        // 1. 今日到期复习题数
        Long todayReviewCount = reviewScheduleMapper.selectCount(
                new LambdaQueryWrapper<ReviewSchedule>()
                        .eq(ReviewSchedule::getNextReviewDate, today)
                        .eq(ReviewSchedule::getStatus, "PENDING"));

        // 2. 最近一条面经距今天数
        List<InterviewNote> notes = interviewNoteMapper.selectList(
                new LambdaQueryWrapper<InterviewNote>()
                        .isNotNull(InterviewNote::getInterviewDate)
                        .orderByDesc(InterviewNote::getInterviewDate)
                        .last("LIMIT 1"));
        Long daysUntilInterview = null;
        if (!notes.isEmpty() && notes.get(0).getInterviewDate() != null) {
            daysUntilInterview = notes.get(0).getInterviewDate().toEpochDay() - today.toEpochDay();
            daysUntilInterview = Math.abs(daysUntilInterview);
        }

        // 3. 昨日新增 UNKNOWN 题目数
        Long yesterdayNewUnknown = questionMapper.selectCount(
                new LambdaQueryWrapper<Question>()
                        .eq(Question::getStatus, "UNKNOWN")
                        .ge(Question::getCreatedAt, today.minusDays(1).atStartOfDay())
                        .lt(Question::getCreatedAt, today.atStartOfDay()));

        // 4. 最近 7 天学习数据
        LocalDate sevenDaysAgo = today.minusDays(7);
        List<DailyLog> recentLogs = dailyLogMapper.selectList(
                new LambdaQueryWrapper<DailyLog>()
                        .ge(DailyLog::getLogDate, sevenDaysAgo)
                        .le(DailyLog::getLogDate, today));
        long totalFocus = recentLogs.stream().mapToLong(l -> l.getFocusMinutes() != null ? l.getFocusMinutes() : 0).sum();
        long totalReview = recentLogs.stream().mapToLong(l -> l.getReviewCount() != null ? l.getReviewCount() : 0).sum();

        // 4.1 最近7天复习完成率
        Long totalDue = reviewScheduleMapper.selectCount(
                new LambdaQueryWrapper<ReviewSchedule>()
                        .ge(ReviewSchedule::getCreatedAt, sevenDaysAgo.atStartOfDay())
                        .le(ReviewSchedule::getCreatedAt, today.atStartOfDay().plusDays(1)));
        long reviewRate = totalDue != null && totalDue > 0
                ? Math.round(totalReview * 100.0 / totalDue) : 100;

        // 4.2 最近7天模拟面试平均分
        List<ChatSession> mockSessions = chatSessionMapper.selectList(
                new LambdaQueryWrapper<ChatSession>()
                        .eq(ChatSession::getSessionType, "MOCK_INTERVIEW")
                        .ge(ChatSession::getCreatedAt, sevenDaysAgo.atStartOfDay()));
        double avgMockScore = 0;
        int mockSessionCount = 0;
        for (ChatSession ms : mockSessions) {
            List<ChatMessage> msgs = chatMessageMapper.selectList(
                    new LambdaQueryWrapper<ChatMessage>()
                            .eq(ChatMessage::getSessionId, ms.getId())
                            .eq(ChatMessage::getRole, "assistant"));
            double sessionTotal = 0;
            int sessionCount = 0;
            for (ChatMessage msg : msgs) {
                try {
                    int idx = msg.getContent().indexOf("评分：");
                    if (idx >= 0) {
                        int endIdx = msg.getContent().indexOf("分", idx);
                        if (endIdx > idx) {
                            sessionTotal += Double.parseDouble(msg.getContent().substring(idx + 3, endIdx).trim());
                            sessionCount++;
                        }
                    }
                } catch (Exception ignored) {}
            }
            if (sessionCount > 0) {
                avgMockScore += sessionTotal / sessionCount;
                mockSessionCount++;
            }
        }
        if (mockSessionCount > 0) {
            avgMockScore = Math.round(avgMockScore / mockSessionCount * 10.0) / 10.0;
        }

        // 5. 组装 Prompt 调 AI
        String aiSuggestion = "";
        try {
            String promptText = String.format(
                    "根据以下数据生成一段简短的今日学习路径建议（100字以内）：\n" +
                    "今日到期复习题数：%d\n" +
                    "距上次面试天数：%s\n" +
                    "昨日新增不会的题：%d\n" +
                    "最近7天专注总时长：%d分钟\n" +
                    "最近7天复习总题数：%d\n" +
                    "最近7天复习完成率：%d%%\n" +
                    "最近7天模拟面试平均分：%.1f/10\n",
                    todayReviewCount,
                    daysUntilInterview != null ? daysUntilInterview + "天" : "无记录",
                    yesterdayNewUnknown,
                    totalFocus,
                    totalReview,
                    reviewRate,
                    avgMockScore);
            Prompt prompt = new Prompt(List.of(
                    new SystemMessage("你是一位 Java 面试备考教练，请用简洁有力的中文给出建议。"),
                    new UserMessage(promptText)));
            aiSuggestion = openAiChatModel.call(prompt)
                    .getResult().getOutput().getText();
        } catch (Exception e) {
            log.warn("AI 生成简报建议失败，使用默认文案", e);
            aiSuggestion = "今日请先完成到期复习题，再根据时间安排模拟面试或新题学习。";
        }

        // 6. 写入/更新 tb_daily_log
        DailyLog dailyLog = dailyLogMapper.selectOne(
                new LambdaQueryWrapper<DailyLog>()
                        .eq(DailyLog::getLogDate, today));
        if (dailyLog == null) {
            dailyLog = new DailyLog();
            dailyLog.setLogDate(today);
            dailyLog.setAiComment(aiSuggestion);
            dailyLogMapper.insert(dailyLog);
        } else {
            dailyLog.setAiComment(aiSuggestion);
            dailyLogMapper.updateById(dailyLog);
        }

        BriefVO vo = new BriefVO();
        vo.setTodayReviewCount(todayReviewCount);
        vo.setDaysUntilInterview(daysUntilInterview);
        vo.setYesterdayNewUnknown(yesterdayNewUnknown);
        vo.setAiSuggestedPath(aiSuggestion);
        return vo;
    }

    @Override
    public List<java.util.Map<String, Object>> getTagTrend() {
        List<Question> allQuestions = questionMapper.selectList(
                new LambdaQueryWrapper<Question>()
                        .isNotNull(Question::getTags));
        java.util.Map<String, long[]> tagStats = new java.util.HashMap<>();
        for (Question q : allQuestions) {
            List<String> tagList = q.getTags();
            if (tagList == null || tagList.isEmpty()) continue;
            for (String tag : tagList) {
                tag = tag.trim();
                if (tag.isEmpty()) continue;
                long[] stats = tagStats.computeIfAbsent(tag, k -> new long[2]);
                stats[0]++; // total
                if ("MASTERED".equals(q.getStatus())) {
                    stats[1]++; // mastered
                }
            }
        }
        List<java.util.Map<String, Object>> result = new java.util.ArrayList<>();
        for (java.util.Map.Entry<String, long[]> entry : tagStats.entrySet()) {
            java.util.Map<String, Object> item = new java.util.HashMap<>();
            item.put("tag", entry.getKey());
            item.put("total", entry.getValue()[0]);
            item.put("mastered", entry.getValue()[1]);
            item.put("rate", entry.getValue()[0] > 0
                    ? Math.round(entry.getValue()[1] * 100.0 / entry.getValue()[0]) : 0);
            result.add(item);
        }
        return result;
    }

    @Override
    public List<java.util.Map<String, Object>> getMockScores() {
        List<ChatSession> sessions = chatSessionMapper.selectList(
                new LambdaQueryWrapper<ChatSession>()
                        .eq(ChatSession::getSessionType, "MOCK_INTERVIEW")
                        .orderByDesc(ChatSession::getCreatedAt)
                        .last("LIMIT 20"));
        List<java.util.Map<String, Object>> result = new java.util.ArrayList<>();
        for (ChatSession session : sessions) {
            List<ChatMessage> messages = chatMessageMapper.selectList(
                    new LambdaQueryWrapper<ChatMessage>()
                            .eq(ChatMessage::getSessionId, session.getId())
                            .eq(ChatMessage::getRole, "assistant")
                            .orderByAsc(ChatMessage::getCreatedAt));
            double totalScore = 0;
            int count = 0;
            for (ChatMessage msg : messages) {
                String content = msg.getContent();
                try {
                    int idx = content.indexOf("评分：");
                    if (idx >= 0) {
                        int endIdx = content.indexOf("分", idx);
                        if (endIdx > idx) {
                            String scoreStr = content.substring(idx + 3, endIdx).trim();
                            totalScore += Double.parseDouble(scoreStr);
                            count++;
                        }
                    }
                } catch (Exception ignored) {}
            }
            if (count > 0) {
                java.util.Map<String, Object> item = new java.util.HashMap<>();
                item.put("sessionId", session.getId());
                item.put("date", session.getCreatedAt() != null ? session.getCreatedAt().toLocalDate().toString() : "");
                item.put("avgScore", Math.round(totalScore * 10.0 / count) / 10.0);
                item.put("questionCount", count);
                result.add(item);
            }
        }
        return result;
    }
}
