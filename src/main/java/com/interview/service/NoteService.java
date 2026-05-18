package com.interview.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.interview.dto.DebriefDTO;
import com.interview.dto.NoteCreateDTO;
import com.interview.entity.InterviewNote;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

public interface NoteService extends IService<InterviewNote> {

    InterviewNote create(NoteCreateDTO dto);

    InterviewNote update(Long id, NoteCreateDTO dto);

    void softDelete(Long id);

    Page<InterviewNote> listByPage(int page, int size, String company, String result);

    void debrief(Long noteId, DebriefDTO dto);

    void generateReport(Long noteId, SseEmitter emitter);

    void generateAiAnswer(String question, SseEmitter emitter);
}
