package com.interview.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.interview.dto.QuestionCreateDTO;
import com.interview.dto.QuestionUpdateDTO;
import com.interview.entity.Question;
import com.interview.mapper.QuestionMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.interview.service.QuestionService;
import com.interview.service.ReviewScheduleService;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class QuestionServiceImpl extends ServiceImpl<QuestionMapper, Question>
        implements QuestionService {

    private final QuestionMapper questionMapper;
    private final ReviewScheduleService reviewScheduleService;
    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    @Transactional
    public Question create(QuestionCreateDTO dto) {
        Question question = new Question();
        question.setQuestionText(dto.getQuestionText());
        question.setMyAnswer(dto.getMyAnswer());
        question.setNoteId(dto.getNoteId());
        if (dto.getTags() != null && !dto.getTags().isEmpty()) {
            question.setTags(dto.getTags());
        }
        question.setStatus("UNKNOWN");
        question.setSource("MANUAL");
        questionMapper.insert(question);

        reviewScheduleService.createSchedule(question.getId());
        return question;
    }

    @Override
    @Transactional
    public Question update(Long id, QuestionUpdateDTO dto) {
        Question question = questionMapper.selectById(id);
        if (question == null) {
            throw new IllegalArgumentException("题目不存在");
        }
        if (StringUtils.hasText(dto.getQuestionText())) {
            question.setQuestionText(dto.getQuestionText());
        }
        if (dto.getMyAnswer() != null) {
            question.setMyAnswer(dto.getMyAnswer());
        }
        if (dto.getTags() != null) {
            question.setTags(dto.getTags());
        }
        questionMapper.updateById(question);
        return question;
    }

    @Override
    public void softDelete(Long id) {
        questionMapper.deleteById(id);
    }

    @Override
    public Page<Question> listByPage(int page, int size, String status, String tag, String keyword) {
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(status)) {
            wrapper.eq(Question::getStatus, status);
        }
        if (StringUtils.hasText(tag)) {
            wrapper.like(Question::getTags, tag);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Question::getQuestionText, keyword);
        }
        wrapper.orderByDesc(Question::getCreatedAt);
        return questionMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    @Transactional
    public void updateStatus(Long id, String status) {
        Question question = questionMapper.selectById(id);
        if (question == null) {
            throw new IllegalArgumentException("题目不存在");
        }
        question.setStatus(status);
        questionMapper.updateById(question);
    }
}
