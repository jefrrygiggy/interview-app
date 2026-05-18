package com.interview.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.interview.dto.QuestionCreateDTO;
import com.interview.dto.QuestionUpdateDTO;
import com.interview.entity.Question;

public interface QuestionService extends IService<Question> {

    Question create(QuestionCreateDTO dto);

    Question update(Long id, QuestionUpdateDTO dto);

    void softDelete(Long id);

    Page<Question> listByPage(int page, int size, String status, String tag, String keyword);

    void updateStatus(Long id, String status);
}
