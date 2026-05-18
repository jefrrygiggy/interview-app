package com.interview.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.interview.common.Result;
import com.interview.dto.QuestionVO;
import com.interview.dto.ReviewScheduleVO;
import com.interview.entity.Question;
import com.interview.entity.ReviewSchedule;
import com.interview.mapper.ReviewScheduleMapper;
import com.interview.service.ReviewScheduleService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/review")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewScheduleService reviewScheduleService;
    private final ReviewScheduleMapper reviewScheduleMapper;

    @GetMapping("/today")
    public Result<List<QuestionVO>> today() {
        List<Question> questions = reviewScheduleService.findTodayDue();
        List<QuestionVO> vos = questions.stream().map(this::toQuestionVO).collect(Collectors.toList());
        return Result.success(vos);
    }

    @PostMapping("/{questionId}/done")
    public Result<?> done(@PathVariable Long questionId) {
        reviewScheduleService.markDone(questionId);
        return Result.success();
    }

    @PostMapping("/{questionId}/skip")
    public Result<?> skip(@PathVariable Long questionId) {
        reviewScheduleService.skip(questionId);
        return Result.success();
    }

    @GetMapping("/schedule")
    public Result<List<ReviewScheduleVO>> schedule() {
        List<ReviewSchedule> list = reviewScheduleMapper.selectList(
                new LambdaQueryWrapper<ReviewSchedule>()
                        .orderByAsc(ReviewSchedule::getNextReviewDate));
        List<ReviewScheduleVO> vos = list.stream().map(this::toScheduleVO).collect(Collectors.toList());
        return Result.success(vos);
    }

    private QuestionVO toQuestionVO(Question q) {
        QuestionVO vo = new QuestionVO();
        BeanUtils.copyProperties(q, vo);
        return vo;
    }

    private ReviewScheduleVO toScheduleVO(ReviewSchedule s) {
        ReviewScheduleVO vo = new ReviewScheduleVO();
        BeanUtils.copyProperties(s, vo);
        return vo;
    }
}
