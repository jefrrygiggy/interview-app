package com.interview.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.interview.entity.Question;
import com.interview.entity.ReviewSchedule;
import com.interview.mapper.QuestionMapper;
import com.interview.mapper.ReviewScheduleMapper;
import com.interview.service.ReviewScheduleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReviewScheduleServiceImpl extends ServiceImpl<ReviewScheduleMapper, ReviewSchedule>
        implements ReviewScheduleService {

    private final ReviewScheduleMapper reviewScheduleMapper;
    private final QuestionMapper questionMapper;

    @Override
    @Transactional
    public void createSchedule(Long questionId) {
        ReviewSchedule schedule = new ReviewSchedule();
        schedule.setQuestionId(questionId);
        schedule.setReviewCount(0);
        schedule.setNextReviewDate(LocalDate.now().plusDays(1));
        schedule.setStatus("PENDING");
        reviewScheduleMapper.insert(schedule);
    }

    @Override
    @Transactional
    public void markDone(Long questionId) {
        ReviewSchedule schedule = reviewScheduleMapper.selectOne(
                new LambdaQueryWrapper<ReviewSchedule>()
                        .eq(ReviewSchedule::getQuestionId, questionId)
                        .eq(ReviewSchedule::getStatus, "PENDING"));
        if (schedule == null) {
            return;
        }

        int newCount = schedule.getReviewCount() + 1;
        schedule.setReviewCount(newCount);
        schedule.setLastReviewDate(LocalDate.now());

        if (newCount >= 5) {
            schedule.setStatus("DONE");
            Question question = questionMapper.selectById(questionId);
            if (question != null) {
                question.setStatus("MASTERED");
                questionMapper.updateById(question);
            }
        } else {
            schedule.setNextReviewDate(LocalDate.now().plusDays(REVIEW_INTERVALS[newCount - 1]));
        }
        reviewScheduleMapper.updateById(schedule);
    }

    @Override
    @Transactional
    public void skip(Long questionId) {
        ReviewSchedule schedule = reviewScheduleMapper.selectOne(
                new LambdaQueryWrapper<ReviewSchedule>()
                        .eq(ReviewSchedule::getQuestionId, questionId)
                        .eq(ReviewSchedule::getStatus, "PENDING"));
        if (schedule == null) {
            return;
        }
        schedule.setNextReviewDate(LocalDate.now().plusDays(1));
        reviewScheduleMapper.updateById(schedule);
    }

    @Override
    @Transactional
    public void resetProgress(Long questionId) {
        ReviewSchedule schedule = reviewScheduleMapper.selectOne(
                new LambdaQueryWrapper<ReviewSchedule>()
                        .eq(ReviewSchedule::getQuestionId, questionId));
        if (schedule == null) {
            return;
        }
        schedule.setReviewCount(0);
        schedule.setNextReviewDate(LocalDate.now().plusDays(1));
        schedule.setStatus("PENDING");
        reviewScheduleMapper.updateById(schedule);
    }

    @Override
    public List<Question> findTodayDue() {
        LambdaQueryWrapper<ReviewSchedule> wrapper = new LambdaQueryWrapper<ReviewSchedule>()
                .eq(ReviewSchedule::getNextReviewDate, LocalDate.now())
                .eq(ReviewSchedule::getStatus, "PENDING");
        List<ReviewSchedule> schedules = reviewScheduleMapper.selectList(wrapper);
        List<Long> questionIds = schedules.stream()
                .map(ReviewSchedule::getQuestionId)
                .collect(Collectors.toList());
        if (questionIds.isEmpty()) {
            return List.of();
        }
        return questionMapper.selectBatchIds(questionIds);
    }
}
