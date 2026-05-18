package com.interview.service;

import com.interview.dto.MockStartDTO;

import java.util.List;
import java.util.Map;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

public interface MockService {

    Map<String, Object> start(MockStartDTO dto);

    void answer(Long sessionId, Long questionId, String answer, SseEmitter emitter);

    String finish(Long sessionId);

    String getReport(Long sessionId);

    List<Long> getSessionQuestionIds(Long sessionId);
}
