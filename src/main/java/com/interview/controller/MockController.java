package com.interview.controller;

import com.interview.common.Result;
import com.interview.dto.MockAnswerDTO;
import com.interview.dto.MockFinishDTO;
import com.interview.dto.MockStartDTO;
import com.interview.service.MockService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;

@RestController
@RequestMapping("/api/mock")
@RequiredArgsConstructor
public class MockController {

    private final MockService mockService;

    @PostMapping("/start")
    public Result<Map<String, Object>> start(@Valid @RequestBody MockStartDTO dto) {
        return Result.success(mockService.start(dto));
    }

    @PostMapping(value = "/answer", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter answer(@Valid @RequestBody MockAnswerDTO dto) {
        SseEmitter emitter = new SseEmitter(180_000L);
        mockService.answer(dto.getSessionId(), dto.getQuestionId(), dto.getAnswer(), emitter);
        return emitter;
    }

    @PostMapping("/finish")
    public Result<String> finish(@Valid @RequestBody MockFinishDTO dto) {
        return Result.success(mockService.finish(dto.getSessionId()));
    }

    @GetMapping("/report/{sessionId}")
    public Result<String> report(@PathVariable Long sessionId) {
        return Result.success(mockService.getReport(sessionId));
    }
}
