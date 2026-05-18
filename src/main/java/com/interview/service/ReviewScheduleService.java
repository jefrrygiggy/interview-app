package com.interview.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.interview.entity.Question;
import com.interview.entity.ReviewSchedule;

import java.util.List;

public interface ReviewScheduleService extends IService<ReviewSchedule> {

    int[] REVIEW_INTERVALS = {1, 2, 4, 7, 15};

    void createSchedule(Long questionId);

    void markDone(Long questionId);

    void skip(Long questionId);

    void resetProgress(Long questionId);

    List<Question> findTodayDue();
}
