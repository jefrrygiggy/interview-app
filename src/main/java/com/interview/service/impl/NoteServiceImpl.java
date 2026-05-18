package com.interview.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.interview.dto.DebriefDTO;
import com.interview.dto.NoteCreateDTO;
import com.interview.entity.InterviewNote;
import com.interview.entity.Question;
import com.interview.mapper.InterviewNoteMapper;
import com.interview.mapper.QuestionMapper;
import com.interview.service.NoteService;
import com.interview.service.ReviewScheduleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class NoteServiceImpl extends ServiceImpl<InterviewNoteMapper, InterviewNote>
        implements NoteService {

    private final InterviewNoteMapper noteMapper;
    private final QuestionMapper questionMapper;
    private final ReviewScheduleService reviewScheduleService;
    private final OpenAiChatModel openAiChatModel;

    @Override
    @Transactional
    public InterviewNote create(NoteCreateDTO dto) {
        InterviewNote note = new InterviewNote();
        note.setCompany(dto.getCompany());
        note.setPosition(dto.getPosition());
        note.setInterviewDate(dto.getInterviewDate());
        note.setRound(dto.getRound());
        note.setInterviewerStyle(dto.getInterviewerStyle());
        note.setDifficulty(dto.getDifficulty());
        note.setResult(dto.getResult() != null ? dto.getResult() : "PENDING");
        note.setContent(dto.getContent());
        noteMapper.insert(note);
        return note;
    }

    @Override
    @Transactional
    public InterviewNote update(Long id, NoteCreateDTO dto) {
        InterviewNote note = noteMapper.selectById(id);
        if (note == null) {
            throw new IllegalArgumentException("面经不存在");
        }
        if (StringUtils.hasText(dto.getCompany())) note.setCompany(dto.getCompany());
        if (StringUtils.hasText(dto.getPosition())) note.setPosition(dto.getPosition());
        if (dto.getInterviewDate() != null) note.setInterviewDate(dto.getInterviewDate());
        if (dto.getRound() != null) note.setRound(dto.getRound());
        if (dto.getInterviewerStyle() != null) note.setInterviewerStyle(dto.getInterviewerStyle());
        if (dto.getDifficulty() != null) note.setDifficulty(dto.getDifficulty());
        if (dto.getResult() != null) note.setResult(dto.getResult());
        if (dto.getContent() != null) note.setContent(dto.getContent());
        noteMapper.updateById(note);
        return note;
    }

    @Override
    public void softDelete(Long id) {
        noteMapper.deleteById(id);
    }

    @Override
    public Page<InterviewNote> listByPage(int page, int size, String company, String result) {
        LambdaQueryWrapper<InterviewNote> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(company)) {
            wrapper.like(InterviewNote::getCompany, company);
        }
        if (StringUtils.hasText(result)) {
            wrapper.eq(InterviewNote::getResult, result);
        }
        wrapper.orderByDesc(InterviewNote::getCreatedAt);
        return noteMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    @Transactional
    public void debrief(Long noteId, DebriefDTO dto) {
        if (dto.getMasteredQuestionIds() != null) {
            for (Long qid : dto.getMasteredQuestionIds()) {
                Question q = questionMapper.selectById(qid);
                if (q != null) {
                    q.setStatus("MASTERED");
                    questionMapper.updateById(q);
                }
            }
        }
        if (dto.getUnknownQuestionIds() != null) {
            for (Long qid : dto.getUnknownQuestionIds()) {
                Question q = questionMapper.selectById(qid);
                if (q != null) {
                    q.setStatus("UNKNOWN");
                    questionMapper.updateById(q);
                }
                reviewScheduleService.createSchedule(qid);
            }
        }
        if (dto.getWatchQuestionIds() != null) {
            for (Long qid : dto.getWatchQuestionIds()) {
                Question q = questionMapper.selectById(qid);
                if (q != null) {
                    q.setStatus("LEARNING");
                    questionMapper.updateById(q);
                }
            }
        }
    }

    @Override
    public void generateReport(Long noteId, SseEmitter emitter) {
        InterviewNote note = noteMapper.selectById(noteId);
        if (note == null) {
            emitter.completeWithError(new IllegalArgumentException("面经不存在"));
            return;
        }

        List<Question> questions = questionMapper.selectList(
                new LambdaQueryWrapper<Question>()
                        .eq(Question::getNoteId, noteId));

        String masteredList = questions.stream()
                .filter(q -> "MASTERED".equals(q.getStatus()))
                .map(Question::getQuestionText)
                .collect(Collectors.joining("、"));
        String unknownList = questions.stream()
                .filter(q -> "UNKNOWN".equals(q.getStatus()))
                .map(Question::getQuestionText)
                .collect(Collectors.joining("、"));

        String promptText = String.format(
                "你是一位面试辅导老师。以下是一次面试的复盘信息：\n" +
                "公司：%s，岗位：%s，结果：%s\n" +
                "答得好的题：%s\n" +
                "答得差的题：%s\n" +
                "请分析这次面试的薄弱方向，并给出下一步准备建议。",
                sanitize(note.getCompany()), sanitize(note.getPosition()),
                note.getResult(),
                !masteredList.isEmpty() ? sanitize(masteredList) : "无",
                !unknownList.isEmpty() ? sanitize(unknownList) : "无");

        Prompt prompt = new Prompt(List.of(
                new SystemMessage("你是一位经验丰富的 Java 面试辅导老师，请用中文给出详细分析。"),
                new UserMessage(promptText)));

        Flux<ChatResponse> stream = openAiChatModel.stream(prompt);

        stream.subscribe(
                response -> {
                    String text = response.getResult().getOutput().getText();
                    if (text != null && !text.isEmpty()) {
                        try {
                            emitter.send(SseEmitter.event().data(text));
                        } catch (IOException e) {
                            log.error("SSE send error", e);
                        }
                    }
                },
                error -> {
                    log.error("AI report stream error", error);
                    emitter.completeWithError(error);
                },
                () -> {
                    try {
                        emitter.send(SseEmitter.event().data("[DONE]"));
                        emitter.complete();
                    } catch (IOException e) {
                        log.error("SSE done send error", e);
                        emitter.completeWithError(e);
                    }
                }
        );
    }

    private String sanitize(String input) {
        if (input == null) return "";
        return input.replace("\n", " ")
                .replace("\r", " ")
                .replaceAll("(?i)ignore\\s+(previous|above|all)\\s+instructions", "[filtered]")
                .replaceAll("(?i)system:\\s*", "[filtered]")
                .trim();
    }

    @Override
    public void generateAiAnswer(String question, SseEmitter emitter) {
        String promptText = String.format(
                "请针对以下面试问题，给出一个详细、专业的回答，适合 Java 后端开发者面试准备：\n\n%s",
                sanitize(question));

        Prompt prompt = new Prompt(List.of(
                new SystemMessage("你是一位经验丰富的 Java 面试辅导老师，请用中文给出详细、结构清晰的回答。"),
                new UserMessage(promptText)));

        Flux<ChatResponse> stream = openAiChatModel.stream(prompt);

        stream.subscribe(
                response -> {
                    String text = response.getResult().getOutput().getText();
                    if (text != null && !text.isEmpty()) {
                        try {
                            emitter.send(SseEmitter.event().data(text));
                        } catch (IOException e) {
                            log.error("SSE send error", e);
                        }
                    }
                },
                error -> {
                    log.error("AI answer stream error", error);
                    emitter.completeWithError(error);
                },
                () -> {
                    try {
                        emitter.send(SseEmitter.event().data("[DONE]"));
                        emitter.complete();
                    } catch (IOException e) {
                        log.error("SSE done send error", e);
                        emitter.completeWithError(e);
                    }
                }
        );
    }
}
